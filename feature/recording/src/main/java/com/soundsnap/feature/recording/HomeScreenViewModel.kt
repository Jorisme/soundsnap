package com.soundsnap.feature.recording

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.data.stt.SpeechRecognitionDataSource
import com.soundsnap.data.stt.TranscriptUpdate
import com.soundsnap.domain.analysis.ContextAnalyzer
import com.soundsnap.domain.audio.AudioPlayer
import com.soundsnap.domain.audio.PlaybackStatus
import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.Suggestion
import com.soundsnap.domain.repository.AudioRepository
import com.soundsnap.domain.repository.FavoriteRepository
import com.soundsnap.domain.repository.RecordingRepository
import com.soundsnap.domain.repository.SettingsRepository
import com.soundsnap.domain.repository.SuggestionRepository
import com.soundsnap.domain.usecase.AddFavoriteUseCase
import com.soundsnap.domain.usecase.DiscardRecordingSessionUseCase
import com.soundsnap.domain.usecase.GenerateSuggestionsUseCase
import com.soundsnap.domain.usecase.RemoveFavoriteUseCase
import com.soundsnap.domain.usecase.StartRecordingSessionUseCase
import com.soundsnap.domain.usecase.StopRecordingSessionUseCase
import com.soundsnap.feature.recording.di.DebugTranscriptEvents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Recording HomeScreen ViewModel. Orchestrates:
 *   FR-001 STT pipeline (via [SpeechRecognitionDataSource])
 *   FR-002 on-device context analysis (via [ContextAnalyzer])
 *   FR-004 / FR-005 suggestion ranking + card state (via [GenerateSuggestionsUseCase])
 *   FR-009 session persistence (via Start/Stop/Discard use cases + transcript segments)
 */
@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val startRecordingSession: StartRecordingSessionUseCase,
    private val stopRecordingSession: StopRecordingSessionUseCase,
    private val discardRecordingSession: DiscardRecordingSessionUseCase,
    private val generateSuggestions: GenerateSuggestionsUseCase,
    private val recordingRepository: RecordingRepository,
    private val suggestionRepository: SuggestionRepository,
    private val audioRepository: AudioRepository,
    private val speechRecognition: SpeechRecognitionDataSource,
    private val contextAnalyzer: ContextAnalyzer,
    private val addFavoriteUseCase: AddFavoriteUseCase,
    private val removeFavoriteUseCase: RemoveFavoriteUseCase,
    private val favoriteRepository: FavoriteRepository,
    private val audioPlayer: AudioPlayer,
    private val settingsRepository: SettingsRepository,
    @param:DebugTranscriptEvents private val debugTranscriptEvents: Flow<String>,
    /**
     * FR-009 Sprint 5 item 5.3b — auto-stop timing. Default is the
     * blueprint-specified 27/30/10 minutes. Tests pass shorter values
     * so virtual-time advancement stays fast.
     */
    private val autoStopConfig: AutoStopConfig = AutoStopConfig(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(recognitionAvailable = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Subscribe to the debug broadcast bus. In release builds nothing
        // ever emits (MainActivity guards on BuildConfig.DEBUG), so this
        // collector idles harmlessly. Tests inject `emptyFlow<String>()`
        // so this coroutine completes immediately and `runTest` can reach
        // idle — see Sprint 4 blocker #1 / DebugTranscriptModule.
        viewModelScope.launch {
            debugTranscriptEvents.collect { text ->
                debugInjectTranscript(text)
            }
        }
        // FR-006: mirror AudioPlayer state/progress into HomeUiState so
        // SuggestionCard can render waveform progress without polling.
        viewModelScope.launch {
            audioPlayer.state.collect { state ->
                val isActive = state.status == PlaybackStatus.PLAYING
                    || state.status == PlaybackStatus.LOADING
                _uiState.value = _uiState.value.copy(
                    playingClipId = if (isActive) state.clipId else null,
                    playbackProgress = if (isActive) _uiState.value.playbackProgress else 0f,
                )
            }
        }
        viewModelScope.launch {
            audioPlayer.progress.collect { p ->
                _uiState.value = _uiState.value.copy(playbackProgress = p)
            }
        }
        // FR-011 Sprint 5 item 5.4 — mirror the user's volume setting into
        // the live AudioPlayer. Emits on every settings change; the player
        // applies the clamped value immediately + remembers it for the
        // next play().
        viewModelScope.launch {
            settingsRepository.volume.collect { v -> audioPlayer.setVolume(v) }
        }
    }

    /** Ticks emit every time we finish a final transcript update. */
    private val rankingTicks: MutableSharedFlow<RankingTick> =
        MutableSharedFlow(extraBufferCapacity = 64)

    /** Visible to tests that want to force an immediate ranking without the 2 s sample gate. */
    val rankingSignal: SharedFlow<RankingTick> = rankingTicks

    private var recognitionJob: Job? = null
    private var rankingJob: Job? = null

    /**
     * FR-009 Sprint 5 item 5.3b — schedules the warning toast + prompt
     * dialog + auto-stop grace period. Cancelled on stop / discard /
     * user-extend (which restarts it with an added offset).
     */
    private var autoStopJob: Job? = null

    /** Accumulated transcript segments for the active session. */
    private val segmentAccumulator: MutableList<TranscriptSegment> = mutableListOf()

    /** Clip ids already shown in this session — used to dedupe across ranking rounds. */
    private val shownClipIds: MutableSet<Long> = mutableSetOf()

    /**
     * Entry-point for the record button. The UI is responsible for runtime
     * permission — it must call [onPermissionResult] with the result before
     * invoking this. When called without permission we surface an error
     * rather than crashing.
     */
    fun onRecordTap(
        language: String = "nl-NL",
        micSensitivity: MicSensitivity = MicSensitivity.MEDIUM,
    ) {
        if (_uiState.value.isRecording) {
            onStopTap()
            return
        }
        val available = speechRecognition.isAvailable()
        if (!available) {
            _uiState.value = _uiState.value.copy(
                recognitionAvailable = false,
                error = "Speech recognition unavailable on this device",
            )
            return
        }
        viewModelScope.launch {
            val startResult = startRecordingSession(language, micSensitivity).first()
            startResult.fold(
                onSuccess = { id ->
                    segmentAccumulator.clear()
                    shownClipIds.clear()
                    _uiState.value = _uiState.value.copy(
                        isRecording = true,
                        sessionId = id,
                        liveTranscript = "",
                        currentPartial = "",
                        detectedKeywords = emptyList(),
                        sentiment = null,
                        sentimentConfidence = 0f,
                        topics = emptyList(),
                        suggestions = emptyList(),
                        isRanking = false,
                        error = null,
                        permissionDenied = false,
                    )
                    collectTranscripts(language)
                    startRankingConsumer(language)
                    startAutoStopTimer(offsetMs = 0L)
                },
                onFailure = { t ->
                    _uiState.value = _uiState.value.copy(
                        error = t.message ?: "Failed to start session",
                    )
                },
            )
        }
    }

    private fun collectTranscripts(language: String) {
        recognitionJob?.cancel()
        recognitionJob = viewModelScope.launch {
            speechRecognition.transcriptStream(language).collect { update ->
                handleTranscriptUpdate(update, language)
            }
        }
    }

    /**
     * Sprint-3 FR-004 ranking pump. The transcript pipeline emits a
     * [RankingTick] whenever a final update arrives; we throttle to at
     * most one ranking per [RANKING_DEBOUNCE_MS] so bursts of finals
     * don't thrash the ranker.
     *
     * Implemented as `conflate() + delay()` rather than `Flow.sample()`
     * because `sample`'s fixed-period ticker spins forever under
     * `TestCoroutineScheduler.advanceUntilIdle()` (Sprint 4 blocker #1).
     * This variant has only per-emission delays, so `advanceUntilIdle`
     * terminates. Semantics are subtly better too: the first tick ranks
     * immediately instead of waiting one full window.
     */
    private fun startRankingConsumer(language: String) {
        rankingJob?.cancel()
        rankingJob = viewModelScope.launch {
            rankingTicks.conflate().collect { tick ->
                performRanking(tick)
                delay(RANKING_DEBOUNCE_MS)
            }
        }
    }

    private suspend fun performRanking(tick: RankingTick) {
        val sessionId = _uiState.value.sessionId ?: return
        _uiState.value = _uiState.value.copy(isRanking = true)
        // FR-011 Sprint 5 item 5.4 — read the user's category filter set
        // at ranking time. Empty set == "no filter" (all categories).
        val allowed = runCatching { settingsRepository.categoryFilters.first() }
            .getOrDefault(emptySet())
        val result = generateSuggestions(
            context = tick.analysis,
            sessionId = sessionId,
            excludeClipIds = shownClipIds.toSet(),
            limit = 5,
            allowedCategories = allowed,
        ).first()
        result.fold(
            onSuccess = { list ->
                val cards = list.mapNotNull { toCardUi(it) }
                cards.forEach { shownClipIds.add(it.clipId) }
                val prior = _uiState.value.suggestions
                // De-dupe by clipId when merging with prior cards. Latest round wins.
                val merged = cards + prior.filter { p -> cards.none { it.clipId == p.clipId } }
                _uiState.value = _uiState.value.copy(
                    suggestions = merged.take(5),
                    isRanking = false,
                )
            },
            onFailure = {
                _uiState.value = _uiState.value.copy(
                    isRanking = false,
                )
            },
        )
    }

    private suspend fun toCardUi(suggestion: Suggestion): SuggestionCardUi? {
        val clip = runCatching { audioRepository.getById(suggestion.audioClipId) }
            .getOrNull() ?: return null
        val bookmarked = runCatching { favoriteRepository.isFavorited(clip.id) }
            .getOrDefault(false)
        return SuggestionCardUi(
            suggestionId = suggestion.id,
            clipId = clip.id,
            title = clip.title,
            category = clip.category,
            durationMs = clip.durationMs,
            matchScore = suggestion.matchScore,
            filePath = clip.filePath,
            wasPlayed = suggestion.wasPlayed,
            isBookmarked = bookmarked,
        )
    }

    private suspend fun handleTranscriptUpdate(update: TranscriptUpdate, language: String) {
        val state = _uiState.value
        if (update.isFinal) {
            val appended = buildString {
                append(state.liveTranscript)
                if (state.liveTranscript.isNotBlank() && !state.liveTranscript.endsWith(" ")) append(' ')
                append(update.partialText)
            }.trim()
            val analysis = runCatching { contextAnalyzer.analyze(appended, language) }
                .getOrDefault(com.soundsnap.domain.model.ContextAnalysis.EMPTY)
            segmentAccumulator += TranscriptSegment(
                startMs = update.segmentStartMs,
                endMs = update.timestampMs,
                text = update.partialText,
            )
            _uiState.value = state.copy(
                liveTranscript = appended,
                currentPartial = "",
                detectedKeywords = analysis.keywords.take(5),
                sentiment = analysis.sentiment.polarity,
                sentimentConfidence = analysis.sentiment.confidence,
                topics = analysis.topics,
            )
            rankingTicks.tryEmit(RankingTick(appended, analysis))
        } else {
            _uiState.value = state.copy(currentPartial = update.partialText)
        }
    }

    fun onStopTap() {
        val sessionId = _uiState.value.sessionId ?: run {
            resetToIdle()
            return
        }
        val finalTranscript = _uiState.value.liveTranscript.takeIf { it.isNotBlank() }
        val segmentsSnapshot = segmentAccumulator.toList()
        recognitionJob?.cancel()
        rankingJob?.cancel()
        recognitionJob = null
        rankingJob = null
        cancelAutoStopTimer()
        speechRecognition.stop()
        viewModelScope.launch {
            val result = stopRecordingSession(sessionId, finalTranscript).first()
            result.onFailure { t ->
                _uiState.value = _uiState.value.copy(error = t.message ?: "Failed to stop")
            }
            if (segmentsSnapshot.isNotEmpty()) {
                runCatching {
                    recordingRepository.updateTranscriptSegments(
                        id = sessionId,
                        segmentsJson = serializeSegments(segmentsSnapshot),
                    )
                }
            }
            resetToIdle()
        }
    }

    fun onDiscardTap() {
        val sessionId = _uiState.value.sessionId
        recognitionJob?.cancel()
        rankingJob?.cancel()
        recognitionJob = null
        rankingJob = null
        cancelAutoStopTimer()
        speechRecognition.stop()
        if (sessionId == null) {
            resetToIdle()
            return
        }
        viewModelScope.launch {
            val result = discardRecordingSession(sessionId).first()
            result.onFailure { t ->
                _uiState.value = _uiState.value.copy(error = t.message ?: "Failed to discard")
            }
            resetToIdle()
        }
    }

    /**
     * FR-006 play/stop handler for the suggestion card's play button.
     *
     *   - If this clip is already playing, tap stops it (toggle behaviour).
     *   - Otherwise [AudioPlayer] starts the clip (any previously-playing
     *     clip is stopped first — no queueing per FR-006 acceptance).
     *   - Persists the play intent via [SuggestionRepository.markPlayed]
     *     for analytics and flips `wasPlayed` on the card.
     */
    fun onPlaySuggestion(card: SuggestionCardUi) {
        val alreadyPlaying = _uiState.value.playingClipId == card.clipId
        if (alreadyPlaying) {
            audioPlayer.stop()
            return
        }
        audioPlayer.play(card.clipId, card.filePath)
        viewModelScope.launch {
            runCatching { suggestionRepository.markPlayed(card.suggestionId) }
            _uiState.value = _uiState.value.copy(
                suggestions = _uiState.value.suggestions.map {
                    if (it.suggestionId == card.suggestionId) it.copy(wasPlayed = true) else it
                },
            )
        }
    }

    /**
     * FR-007 bookmark toggle. Optimistically flips the card's [isBookmarked]
     * flag, then persists via [AddFavoriteUseCase] / [RemoveFavoriteUseCase].
     * If persistence fails the UI is reverted and an error is surfaced.
     */
    fun onBookmarkSuggestion(card: SuggestionCardUi) {
        val previouslyBookmarked = card.isBookmarked
        // Optimistic UI update: flip immediately so the tap feels instant.
        _uiState.value = _uiState.value.copy(
            suggestions = _uiState.value.suggestions.map {
                if (it.clipId == card.clipId) it.copy(isBookmarked = !previouslyBookmarked) else it
            },
        )
        viewModelScope.launch {
            val persistResult = runCatching {
                if (previouslyBookmarked) {
                    removeFavoriteUseCase(card.clipId)
                } else {
                    addFavoriteUseCase(card.clipId)
                }
            }
            persistResult.onFailure { t ->
                // Revert optimistic flip on failure.
                _uiState.value = _uiState.value.copy(
                    suggestions = _uiState.value.suggestions.map {
                        if (it.clipId == card.clipId) it.copy(isBookmarked = previouslyBookmarked) else it
                    },
                    error = t.message ?: "Failed to update bookmark",
                )
            }
        }
    }

    /** Called by the Compose permission launcher. */
    fun onPermissionResult(granted: Boolean) {
        _uiState.value = _uiState.value.copy(
            permissionDenied = !granted,
            error = if (granted) null else "Microphone access required",
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Debug-only helper invoked from `MainActivity` when a broadcast
     * injects a canned transcript. Mirrors the shape of a real STT
     * final so the rest of the pipeline (analyzer + ranker + VM state)
     * runs end-to-end without speaking into the emulator mic.
     *
     * Callers are expected to have already started a session via
     * [onRecordTap] (real recording) OR [debugForceSession] (tests /
     * scripted flows) so [_uiState.value.sessionId] is non-null.
     */
    fun debugInjectTranscript(text: String, language: String = "nl-NL") {
        viewModelScope.launch {
            if (_uiState.value.sessionId == null) {
                val startResult = startRecordingSession(language, MicSensitivity.MEDIUM).first()
                startResult.onSuccess { id ->
                    _uiState.value = _uiState.value.copy(
                        isRecording = true,
                        sessionId = id,
                    )
                    startRankingConsumer(language)
                }
            }
            handleTranscriptUpdate(
                update = TranscriptUpdate(
                    partialText = text,
                    isFinal = true,
                    confidence = 0.99f,
                    segmentStartMs = 0L,
                    timestampMs = text.length.toLong() * 40L,
                ),
                language = language,
            )
            // Bypass the sample gate for the debug path so the screenshot
            // reflects fresh suggestions without a 2 s wait.
            val analysis = contextAnalyzer.analyze(_uiState.value.liveTranscript, language)
            performRanking(RankingTick(_uiState.value.liveTranscript, analysis))
        }
    }

    // ---- FR-009 Sprint 5 item 5.3b — auto-stop timer ----

    /**
     * Scheduled after `onRecordTap` succeeds AND after the user taps
     * "Extend" on the prompt. Fires three beats:
     *   1. [AutoStopConfig.warningAfterMs] — flip `autoStopWarningPending`
     *      so the UI renders a one-shot toast.
     *   2. [AutoStopConfig.promptAfterMs] - step 1 — flip
     *      `autoStopPromptVisible` so the UI renders the "Continue?" dialog.
     *   3. [AutoStopConfig.graceAfterPromptMs] — if the user has not
     *      tapped "Extend" or "Stop" by now, auto-stop the recording
     *      (matches FR-009's "auto-stop recording after 30 minutes").
     *
     * [offsetMs] lets the "Extend" flow schedule the next full cycle
     * starting from `graceAfterPromptMs` already elapsed; callers
     * typically pass 0 for a fresh timer and `extensionMs` when
     * extending.
     */
    private fun startAutoStopTimer(offsetMs: Long) {
        cancelAutoStopTimer()
        if (!autoStopConfig.enabled) return
        autoStopJob = viewModelScope.launch {
            val effective = if (autoStopConfig.applySettings) {
                val minutes = runCatching { settingsRepository.autoStopMinutes.first() }
                    .getOrDefault(DEFAULT_AUTO_STOP_MINUTES)
                val promptMs = minutes.toLong() * 60L * 1_000L
                val warningMs = (promptMs - AUTO_STOP_WARNING_LEAD_MS).coerceAtLeast(1L)
                autoStopConfig.copy(
                    promptAfterMs = promptMs,
                    warningAfterMs = warningMs,
                )
            } else autoStopConfig

            delay(effective.warningAfterMs + offsetMs)
            if (!_uiState.value.isRecording) return@launch
            _uiState.value = _uiState.value.copy(autoStopWarningPending = true)

            delay(effective.promptAfterMs - effective.warningAfterMs)
            if (!_uiState.value.isRecording) return@launch
            _uiState.value = _uiState.value.copy(autoStopPromptVisible = true)

            delay(effective.graceAfterPromptMs)
            if (_uiState.value.autoStopPromptVisible) {
                // Still visible → user didn't respond. Auto-stop + clear.
                _uiState.value = _uiState.value.copy(autoStopPromptVisible = false)
                onStopTap()
            }
        }
    }

    private fun cancelAutoStopTimer() {
        autoStopJob?.cancel()
        autoStopJob = null
    }

    /** UI calls this after rendering the one-shot warning toast. */
    fun onAutoStopWarningShown() {
        if (_uiState.value.autoStopWarningPending) {
            _uiState.value = _uiState.value.copy(autoStopWarningPending = false)
        }
    }

    /** "Extend" tap — add [AutoStopConfig.extensionMs] and reset the cycle. */
    fun onAutoStopExtend() {
        if (!_uiState.value.autoStopPromptVisible) return
        _uiState.value = _uiState.value.copy(
            autoStopPromptVisible = false,
            autoStopWarningPending = false,
        )
        startAutoStopTimer(offsetMs = autoStopConfig.extensionMs)
    }

    /** "Stop now" tap on the prompt. */
    fun onAutoStopPromptStop() {
        if (!_uiState.value.autoStopPromptVisible) return
        _uiState.value = _uiState.value.copy(autoStopPromptVisible = false)
        onStopTap()
    }

    private fun resetToIdle() {
        _uiState.value = _uiState.value.copy(
            isRecording = false,
            sessionId = null,
            currentPartial = "",
            isRanking = false,
            autoStopWarningPending = false,
            autoStopPromptVisible = false,
        )
        segmentAccumulator.clear()
    }

    override fun onCleared() {
        recognitionJob?.cancel()
        rankingJob?.cancel()
        autoStopJob?.cancel()
        speechRecognition.stop()
        audioPlayer.release()
        super.onCleared()
    }

    data class TranscriptSegment(
        val startMs: Long,
        val endMs: Long,
        val text: String,
    )

    data class RankingTick(
        val transcript: String,
        val analysis: com.soundsnap.domain.model.ContextAnalysis,
    )

    companion object {
        const val RANKING_DEBOUNCE_MS: Long = 2_000L

        /**
         * FR-009 / FR-011 — default auto-stop minutes used if settings
         * can't be read (e.g., DataStore error). Blueprint default.
         */
        internal const val DEFAULT_AUTO_STOP_MINUTES: Int = 30

        /**
         * Lead time between the "auto-stop in 3 min" toast and the
         * "Continue?" prompt. Fixed at 3 min per blueprint §FR-009.
         */
        internal const val AUTO_STOP_WARNING_LEAD_MS: Long = 3L * 60L * 1_000L

        /**
         * Hand-rolled JSON serializer — avoids `org.json` (an Android
         * framework class that throws "not mocked" in pure-JVM unit tests)
         * and sidesteps adding a kotlinx-serialization dependency just
         * for this one call site.
         */
        fun serializeSegments(segments: List<TranscriptSegment>): String = buildString {
            append('[')
            segments.forEachIndexed { i, s ->
                if (i > 0) append(',')
                append('{')
                append("\"startMs\":").append(s.startMs).append(',')
                append("\"endMs\":").append(s.endMs).append(',')
                append("\"text\":\"").append(escapeJsonString(s.text)).append('"')
                append('}')
            }
            append(']')
        }

        private fun escapeJsonString(s: String): String = buildString(s.length) {
            for (c in s) {
                when (c) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    '\b' -> append("\\b")
                    '\u000C' -> append("\\f")
                    else -> if (c.code < 0x20) {
                        append("\\u").append("%04x".format(c.code))
                    } else {
                        append(c)
                    }
                }
            }
        }
    }
}

// `CoroutineScope` is imported only so the `launch` extension keeps its
// package context clear to future readers.
@Suppress("unused")
private typealias _CoroutineScopeMarker = CoroutineScope

/**
 * FR-009 Sprint 5 item 5.3b — auto-stop timing knobs. Blueprint default
 * is the 27/30/10 min flow; tests pass shorter values so virtual-time
 * advancement stays fast.
 */
data class AutoStopConfig(
    /**
     * When false, [HomeScreenViewModel] never schedules the auto-stop
     * timer. Useful for non-auto-stop tests that want `advanceUntilIdle`
     * to not race a 30-min virtual-time jump. Production leaves this
     * true; dedicated auto-stop tests override for speed.
     */
    val enabled: Boolean = true,
    /**
     * FR-011 Sprint 5 item 5.4 — when true, the HomeScreenViewModel
     * reads `SettingsRepository.autoStopMinutes` at session-start and
     * overrides [promptAfterMs] + [warningAfterMs] from that value.
     * Tests that care about exact short timings pass `false`.
     */
    val applySettings: Boolean = true,
    /** Elapsed time at which the "auto-stop in 3 min" warning fires. */
    val warningAfterMs: Long = 27L * 60L * 1_000L,
    /** Elapsed time at which the "Continue recording?" prompt fires. */
    val promptAfterMs: Long = 30L * 60L * 1_000L,
    /**
     * Grace period after the prompt opens before we force-stop the session.
     * Prevents a phone-in-pocket user from recording indefinitely.
     */
    val graceAfterPromptMs: Long = 60L * 1_000L,
    /** Duration added when the user taps "Extend". */
    val extensionMs: Long = 10L * 60L * 1_000L,
) {
    init {
        require(warningAfterMs in 1L..promptAfterMs) { "warningAfterMs must be in (0, promptAfterMs]" }
        require(graceAfterPromptMs > 0L) { "graceAfterPromptMs must be positive" }
        require(extensionMs > 0L) { "extensionMs must be positive" }
    }
}
