package com.soundsnap.feature.recording

import app.cash.turbine.test
import com.soundsnap.data.stt.TranscriptUpdate
import com.soundsnap.data.nlp.HeuristicContextAnalyzer
import com.soundsnap.domain.analysis.ContextAnalyzer
import com.soundsnap.domain.audio.PlaybackState
import com.soundsnap.domain.audio.PlaybackStatus
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.feature.recording.audio.FakeAudioPlayer
import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.MatchMethod
import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.Polarity
import com.soundsnap.domain.model.Suggestion
import com.soundsnap.domain.repository.AudioRepository
import com.soundsnap.domain.repository.FavoriteRepository
import com.soundsnap.domain.repository.RecordingRepository
import com.soundsnap.domain.repository.SuggestionRepository
import com.soundsnap.domain.usecase.AddFavoriteUseCase
import com.soundsnap.domain.usecase.DiscardRecordingSessionUseCase
import com.soundsnap.domain.usecase.GenerateSuggestionsUseCase
import com.soundsnap.domain.usecase.RemoveFavoriteUseCase
import com.soundsnap.domain.usecase.StartRecordingSessionUseCase
import com.soundsnap.domain.usecase.StopRecordingSessionUseCase
import androidx.lifecycle.viewModelScope
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.time.Duration.Companion.seconds
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeScreenViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repo: RecordingRepository
    private lateinit var analyzer: ContextAnalyzer
    private lateinit var suggestionRepo: SuggestionRepository
    private lateinit var audioRepo: AudioRepository
    private lateinit var favoriteRepo: FavoriteRepository
    private lateinit var settingsRepo: com.soundsnap.domain.repository.SettingsRepository

    /**
     * Tracks the VM + fake STT created by [vm] so [tearDown] can cancel
     * `viewModelScope` (via [androidx.lifecycle.ViewModel.clear]) and close
     * the channel-backed speech flow. Without this, `runTest` hangs waiting
     * on long-running collectors — see Sprint 4 blocker #1.
     */
    private var currentVm: HomeScreenViewModel? = null
    private var currentStt: FakeSpeechRecognitionDataSource? = null
    private var currentPlayer: FakeAudioPlayer? = null

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repo = mockk(relaxUnitFun = true)
        suggestionRepo = mockk(relaxUnitFun = true)
        audioRepo = mockk(relaxUnitFun = true)
        favoriteRepo = mockk(relaxUnitFun = true)
        settingsRepo = mockk(relaxUnitFun = true)
        analyzer = HeuristicContextAnalyzer()

        // Default: no suggestions, not bookmarked. Tests can override.
        coEvery {
            suggestionRepo.generateSuggestions(any(), any(), any(), any())
        } returns emptyList()
        coEvery { favoriteRepo.isFavorited(any()) } returns false

        // Settings defaults used by the VM's init-time collectors.
        io.mockk.every { settingsRepo.volume } returns kotlinx.coroutines.flow.flowOf(0.8f)
        io.mockk.every { settingsRepo.autoStopMinutes } returns kotlinx.coroutines.flow.flowOf(30)
    }

    @After
    fun tearDown() {
        // Belt-and-suspenders: [runTestWithCleanup] already cancels inside
        // the test body. This is the catch-all for tests that forgot to
        // opt in.
        currentStt?.close()
        currentStt = null
        currentVm?.viewModelScope?.coroutineContext?.cancelChildren()
        currentVm = null
        dispatcher.scheduler.advanceUntilIdle()
        Dispatchers.resetMain()
    }

    /**
     * Wraps [runTest] and forces the VM's `viewModelScope` children to
     * cancel inside the test body, so `runTest` can reach scheduler
     * idle — see Sprint 4 blocker #1. The hot flows that `HomeScreenViewModel`
     * collects (`Channel.receiveAsFlow()` from the STT fake, and the internal
     * `MutableSharedFlow` used for ranking ticks) never complete on their
     * own; `@After` runs too late because `runTest` blocks waiting for the
     * scheduler to drain first.
     */
    private fun runTestWithCleanup(
        testBody: suspend TestScope.() -> Unit,
    ): TestResult = runTest(timeout = 10.seconds) {
        try {
            testBody()
        } finally {
            // Explicitly cancel every coroutine the VM spawned. `onDiscardTap`
            // handles the recognition + ranking jobs; `cancelChildren` takes
            // care of the init-block debug collector. The stt channel close
            // releases the `Channel.receiveAsFlow()` collector. Two idle
            // drains flush both waves of cancellations.
            runCatching { currentVm?.onDiscardTap() }
            currentStt?.close()
            dispatcher.scheduler.advanceUntilIdle()
            currentVm?.viewModelScope?.coroutineContext?.cancelChildren()
            dispatcher.scheduler.advanceUntilIdle()
        }
    }

    private fun vm(
        stt: FakeSpeechRecognitionDataSource,
        player: FakeAudioPlayer = FakeAudioPlayer(),
        autoStopConfig: AutoStopConfig = AutoStopConfig(enabled = false),
    ): HomeScreenViewModel {
        currentStt = stt
        currentPlayer = player
        return HomeScreenViewModel(
            startRecordingSession = StartRecordingSessionUseCase(repo),
            stopRecordingSession = StopRecordingSessionUseCase(repo),
            discardRecordingSession = DiscardRecordingSessionUseCase(repo),
            generateSuggestions = GenerateSuggestionsUseCase(suggestionRepo),
            recordingRepository = repo,
            suggestionRepository = suggestionRepo,
            audioRepository = audioRepo,
            speechRecognition = stt,
            contextAnalyzer = analyzer,
            addFavoriteUseCase = AddFavoriteUseCase(favoriteRepo),
            removeFavoriteUseCase = RemoveFavoriteUseCase(favoriteRepo),
            favoriteRepository = favoriteRepo,
            audioPlayer = player,
            settingsRepository = settingsRepo,
            autoStopConfig = autoStopConfig,
            debugTranscriptEvents = emptyFlow(),
        ).also { currentVm = it }
    }

    @Test
    fun initialState_isIdle() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        val sut = vm(stt)
        sut.uiState.test {
            val state = awaitItem()
            assertFalse(state.isRecording)
            assertNull(state.sessionId)
            assertEquals("", state.liveTranscript)
            assertTrue(state.suggestions.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun onRecordTap_startsSession_andCollectsTranscripts() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 1L
        val sut = vm(stt)

        sut.onRecordTap(language = "en-US", micSensitivity = MicSensitivity.MEDIUM)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(sut.uiState.value.isRecording)
        assertEquals(1L, sut.uiState.value.sessionId)

        // three partial updates then one final update
        stt.emit(TranscriptUpdate("we", false, null, 0, 10))
        dispatcher.scheduler.advanceUntilIdle()
        stt.emit(TranscriptUpdate("we had", false, null, 0, 20))
        dispatcher.scheduler.advanceUntilIdle()
        stt.emit(TranscriptUpdate("we had pizza", false, null, 0, 30))
        dispatcher.scheduler.advanceUntilIdle()
        stt.emit(TranscriptUpdate("we had pizza and beer", true, 0.95f, 0, 100))
        dispatcher.scheduler.advanceUntilIdle()

        val state = sut.uiState.value
        assertTrue(state.liveTranscript.contains("pizza"))
        assertTrue(
            "expected keywords to include pizza, got ${state.detectedKeywords}",
            state.detectedKeywords.any { it == "pizza" },
        )
        coVerify { repo.create(any()) }
    }

    @Test
    fun onStopTap_finalizesSession_andResetsToIdle() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 2L
        coEvery { repo.getById(2L) } returns com.soundsnap.domain.model.RecordingSession(
            id = 2L,
            startTime = 0L,
            language = "en-US",
        )
        val sut = vm(stt)

        sut.onRecordTap()
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(sut.uiState.value.isRecording)

        sut.onStopTap()
        dispatcher.scheduler.advanceUntilIdle()

        val state = sut.uiState.value
        assertFalse(state.isRecording)
        assertNull(state.sessionId)
        assertTrue(stt.stopCalled)
        coVerify { repo.finalize(eq(2L), any(), any()) }
    }

    @Test
    fun onDiscardTap_deletesSession_andResetsToIdle() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 3L
        val sut = vm(stt)

        sut.onRecordTap()
        dispatcher.scheduler.advanceUntilIdle()
        sut.onDiscardTap()
        dispatcher.scheduler.advanceUntilIdle()

        val state = sut.uiState.value
        assertFalse(state.isRecording)
        assertNull(state.sessionId)
        coVerify { repo.deleteById(3L) }
    }

    @Test
    fun onPermissionResult_denied_setsError() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        val sut = vm(stt)

        sut.onPermissionResult(false)
        dispatcher.scheduler.advanceUntilIdle()

        val state = sut.uiState.value
        assertTrue(state.permissionDenied)
        assertNotNull(state.error)
        assertTrue(state.error!!.contains("Microphone", ignoreCase = true))
    }

    @Test
    fun onRecordTap_recognitionUnavailable_surfacesError() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource(available = false)
        val sut = vm(stt)

        sut.onRecordTap()
        dispatcher.scheduler.advanceUntilIdle()

        val state = sut.uiState.value
        assertFalse(state.isRecording)
        assertFalse(state.recognitionAvailable)
        assertNotNull(state.error)
    }

    @Test
    fun finalTranscript_positiveEnglish_yieldsPositiveSentiment() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 10L
        val sut = vm(stt)

        sut.onRecordTap(language = "en-US")
        dispatcher.scheduler.advanceUntilIdle()
        stt.emit(TranscriptUpdate("this is awesome amazing fantastic", true, 0.9f, 0, 50))
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(Polarity.POSITIVE, sut.uiState.value.sentiment)
    }

    @Test
    fun debugInjectTranscript_populatesSuggestions() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 20L
        val clip = sampleClip(id = 101L, title = "Applause", tags = listOf("party", "cheer"))
        val suggestion = Suggestion(
            id = 5L,
            sessionId = 20L,
            audioClipId = clip.id,
            rank = 1,
            suggestedAt = 0L,
            matchScore = 0.82f,
            matchMethod = MatchMethod.HYBRID,
        )
        coEvery {
            suggestionRepo.generateSuggestions(any(), eq(20L), any(), any())
        } returns listOf(suggestion)
        coEvery { audioRepo.getById(clip.id) } returns clip
        val sut = vm(stt)

        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()
        sut.debugInjectTranscript("pizza bier feestje", language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()

        val state = sut.uiState.value
        assertTrue(
            "expected >= 1 suggestion card, got ${state.suggestions.size}",
            state.suggestions.isNotEmpty(),
        )
        assertEquals(clip.title, state.suggestions.first().title)
    }

    @Test
    fun sequentialRankings_dedupeByClipId() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 30L
        val clipA = sampleClip(id = 201L, title = "Clap", tags = listOf("party"))
        val clipB = sampleClip(id = 202L, title = "Cheer", tags = listOf("party"))
        coEvery { audioRepo.getById(clipA.id) } returns clipA
        coEvery { audioRepo.getById(clipB.id) } returns clipB

        val exclude = slot<Set<Long>>()
        coEvery {
            suggestionRepo.generateSuggestions(any(), eq(30L), capture(exclude), any())
        } answers {
            val excluded = exclude.captured
            if (clipA.id !in excluded) {
                listOf(
                    Suggestion(
                        id = 10L,
                        sessionId = 30L,
                        audioClipId = clipA.id,
                        rank = 1,
                        suggestedAt = 0L,
                        matchScore = 0.8f,
                        matchMethod = MatchMethod.HYBRID,
                    ),
                )
            } else {
                listOf(
                    Suggestion(
                        id = 11L,
                        sessionId = 30L,
                        audioClipId = clipB.id,
                        rank = 1,
                        suggestedAt = 0L,
                        matchScore = 0.7f,
                        matchMethod = MatchMethod.HYBRID,
                    ),
                )
            }
        }

        val sut = vm(stt)
        sut.onRecordTap(language = "en-US")
        dispatcher.scheduler.advanceUntilIdle()

        sut.debugInjectTranscript("first round talking about a party", language = "en-US")
        dispatcher.scheduler.advanceUntilIdle()

        val afterFirst = sut.uiState.value.suggestions.map { it.clipId }
        assertTrue("first round should contain clipA", clipA.id in afterFirst)

        sut.debugInjectTranscript("second round more chatter about celebration", language = "en-US")
        dispatcher.scheduler.advanceUntilIdle()

        val allSeen = sut.uiState.value.suggestions.map { it.clipId }
        val occurrencesA = allSeen.count { it == clipA.id }
        val occurrencesB = allSeen.count { it == clipB.id }
        assertTrue("clipA must not appear twice across rounds, got $allSeen", occurrencesA <= 1)
        assertTrue("clipB should be introduced on second round, got $allSeen", occurrencesB >= 1)
    }

    @Test
    fun onStopTap_persistsTranscriptSegments() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 40L
        coEvery { repo.updateTranscriptSegments(eq(40L), any()) } just Runs
        val sut = vm(stt)

        sut.onRecordTap(language = "en-US")
        dispatcher.scheduler.advanceUntilIdle()

        stt.emit(TranscriptUpdate("hello there", true, 0.9f, 0, 100))
        dispatcher.scheduler.advanceUntilIdle()
        stt.emit(TranscriptUpdate("we went for pizza", true, 0.9f, 200, 500))
        dispatcher.scheduler.advanceUntilIdle()

        sut.onStopTap()
        dispatcher.scheduler.advanceUntilIdle()

        val json = slot<String>()
        coVerify { repo.updateTranscriptSegments(eq(40L), capture(json)) }
        val serialized = json.captured
        assertTrue(
            "segments json must contain two texts, got $serialized",
            serialized.contains("hello") && serialized.contains("pizza"),
        )
    }

    @Test
    fun onBookmarkSuggestion_whenNotBookmarked_addsFavorite_andFlipsCardState() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 50L
        val clip = sampleClip(id = 301L, title = "Rimshot", tags = listOf("sfx"))
        val suggestion = Suggestion(
            id = 7L,
            sessionId = 50L,
            audioClipId = clip.id,
            rank = 1,
            suggestedAt = 0L,
            matchScore = 0.7f,
            matchMethod = MatchMethod.HYBRID,
        )
        coEvery {
            suggestionRepo.generateSuggestions(any(), eq(50L), any(), any())
        } returns listOf(suggestion)
        coEvery { audioRepo.getById(clip.id) } returns clip
        coEvery { favoriteRepo.isFavorited(clip.id) } returns false
        coEvery { favoriteRepo.addFavorite(clip.id) } returns 99L

        val sut = vm(stt)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()
        sut.debugInjectTranscript("pizza bier feestje", language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()

        val card = sut.uiState.value.suggestions.first { it.clipId == clip.id }
        assertFalse("initial card should not be bookmarked", card.isBookmarked)

        sut.onBookmarkSuggestion(card)
        dispatcher.scheduler.advanceUntilIdle()

        val after = sut.uiState.value.suggestions.first { it.clipId == clip.id }
        assertTrue("card should be bookmarked after tap", after.isBookmarked)
        coVerify { favoriteRepo.addFavorite(clip.id) }
    }

    @Test
    fun onBookmarkSuggestion_whenAlreadyBookmarked_removesFavorite_andFlipsCardState() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 60L
        val clip = sampleClip(id = 401L, title = "Applause", tags = listOf("party"))
        val suggestion = Suggestion(
            id = 8L,
            sessionId = 60L,
            audioClipId = clip.id,
            rank = 1,
            suggestedAt = 0L,
            matchScore = 0.8f,
            matchMethod = MatchMethod.HYBRID,
        )
        coEvery {
            suggestionRepo.generateSuggestions(any(), eq(60L), any(), any())
        } returns listOf(suggestion)
        coEvery { audioRepo.getById(clip.id) } returns clip
        coEvery { favoriteRepo.isFavorited(clip.id) } returns true

        val sut = vm(stt)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()
        sut.debugInjectTranscript("party party party", language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()

        val card = sut.uiState.value.suggestions.first { it.clipId == clip.id }
        assertTrue("card seeded from repo should already be bookmarked", card.isBookmarked)

        sut.onBookmarkSuggestion(card)
        dispatcher.scheduler.advanceUntilIdle()

        val after = sut.uiState.value.suggestions.first { it.clipId == clip.id }
        assertFalse("card should be un-bookmarked after tap", after.isBookmarked)
        coVerify { favoriteRepo.removeFavorite(clip.id) }
    }

    // ----- FR-006 one-tap audio playback -----

    @Test
    fun onPlaySuggestion_callsAudioPlayer_withClipIdAndFilePath() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        val player = FakeAudioPlayer()
        coEvery { repo.create(any()) } returns 70L
        val clip = sampleClip(id = 501L, title = "Gasp", tags = listOf("sfx"))
            .copy(filePath = "seed/gasp.ogg")
        val suggestion = Suggestion(
            id = 21L,
            sessionId = 70L,
            audioClipId = clip.id,
            rank = 1,
            suggestedAt = 0L,
            matchScore = 0.9f,
            matchMethod = MatchMethod.HYBRID,
        )
        coEvery {
            suggestionRepo.generateSuggestions(any(), any(), any(), any())
        } returns listOf(suggestion)
        coEvery { audioRepo.getById(clip.id) } returns clip

        val sut = vm(stt, player)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()
        sut.debugInjectTranscript("gasp moment", language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()

        val card = sut.uiState.value.suggestions.first { it.clipId == clip.id }
        sut.onPlaySuggestion(card)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, player.playInvocations.size)
        assertEquals(clip.id, player.playInvocations.first().clipId)
        assertEquals("seed/gasp.ogg", player.playInvocations.first().filePath)
        assertTrue(
            "card should be flagged wasPlayed after play intent",
            sut.uiState.value.suggestions.first { it.clipId == clip.id }.wasPlayed,
        )
    }

    @Test
    fun onPlaySuggestion_whenSameClipIsPlaying_stopsInsteadOfReplaying() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        val player = FakeAudioPlayer()
        coEvery { repo.create(any()) } returns 71L
        val clip = sampleClip(id = 502L, title = "Drum fill", tags = listOf("music"))
            .copy(filePath = "seed/drum_fill.ogg")
        val suggestion = Suggestion(
            id = 22L,
            sessionId = 71L,
            audioClipId = clip.id,
            rank = 1,
            suggestedAt = 0L,
            matchScore = 0.8f,
            matchMethod = MatchMethod.HYBRID,
        )
        coEvery {
            suggestionRepo.generateSuggestions(any(), any(), any(), any())
        } returns listOf(suggestion)
        coEvery { audioRepo.getById(clip.id) } returns clip

        val sut = vm(stt, player)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()
        sut.debugInjectTranscript("drum fill", language = "nl-NL")
        dispatcher.scheduler.advanceUntilIdle()

        val card = sut.uiState.value.suggestions.first { it.clipId == clip.id }
        sut.onPlaySuggestion(card)  // start
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(clip.id, sut.uiState.value.playingClipId)

        sut.onPlaySuggestion(card)  // tap again → stop
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(
            "second tap on the playing clip must stop (not re-play)",
            1,
            player.playInvocations.size,
        )
        assertEquals(1, player.stopCount)
        assertEquals(null, sut.uiState.value.playingClipId)
    }

    @Test
    fun playbackProgress_isMirroredIntoUiState() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        val player = FakeAudioPlayer()
        val sut = vm(stt, player)
        dispatcher.scheduler.advanceUntilIdle()

        player.emitState(PlaybackState(clipId = 42L, status = PlaybackStatus.PLAYING))
        dispatcher.scheduler.advanceUntilIdle()
        player.emitProgress(0.42f)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(42L, sut.uiState.value.playingClipId)
        assertEquals(0.42f, sut.uiState.value.playbackProgress, 0.001f)
    }

    // ----- FR-009 item 5.3b auto-stop timer -----

    private val fastAutoStop = AutoStopConfig(
        enabled = true,
        // Do NOT let the VM overwrite these short timings with the
        // settings-driven minutes at session-start.
        applySettings = false,
        warningAfterMs = 100L,
        promptAfterMs = 200L,
        graceAfterPromptMs = 50L,
        extensionMs = 300L,
    )

    @Test
    fun autoStopTimer_firesWarning_thenPrompt_thenAutoStops() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 70L
        val sut = vm(stt, autoStopConfig = fastAutoStop)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.runCurrent()

        assertTrue("recording should be active", sut.uiState.value.isRecording)

        // Advance past the warning deadline; prompt not yet.
        dispatcher.scheduler.advanceTimeBy(110L)
        dispatcher.scheduler.runCurrent()
        assertTrue(sut.uiState.value.autoStopWarningPending)
        assertFalse(sut.uiState.value.autoStopPromptVisible)

        // Advance past the prompt deadline.
        dispatcher.scheduler.advanceTimeBy(100L)
        dispatcher.scheduler.runCurrent()
        assertTrue(sut.uiState.value.autoStopPromptVisible)
        assertTrue("still recording until user decides or grace lapses", sut.uiState.value.isRecording)

        // Advance past the grace period → auto-stop fires.
        dispatcher.scheduler.advanceTimeBy(60L)
        dispatcher.scheduler.advanceUntilIdle()
        assertFalse("auto-stop grace lapse should stop recording", sut.uiState.value.isRecording)
        assertFalse(sut.uiState.value.autoStopPromptVisible)
    }

    @Test
    fun onAutoStopExtend_clearsPrompt_andReschedulesTimer() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 71L
        val sut = vm(stt, autoStopConfig = fastAutoStop)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.runCurrent()

        // Advance to the prompt.
        dispatcher.scheduler.advanceTimeBy(210L)
        dispatcher.scheduler.runCurrent()
        assertTrue(sut.uiState.value.autoStopPromptVisible)

        // Extend.
        sut.onAutoStopExtend()
        dispatcher.scheduler.runCurrent()
        assertFalse(sut.uiState.value.autoStopPromptVisible)
        assertFalse(sut.uiState.value.autoStopWarningPending)
        assertTrue("extend must not stop recording", sut.uiState.value.isRecording)

        // The extended timer cycle kicks in after warningAfterMs + extensionMs.
        dispatcher.scheduler.advanceTimeBy(fastAutoStop.warningAfterMs + fastAutoStop.extensionMs + 10L)
        dispatcher.scheduler.runCurrent()
        assertTrue(
            "extended warning should fire after warning + extension elapsed",
            sut.uiState.value.autoStopWarningPending,
        )
    }

    @Test
    fun onAutoStopPromptStop_stopsRecordingImmediately() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 72L
        val sut = vm(stt, autoStopConfig = fastAutoStop)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.runCurrent()

        dispatcher.scheduler.advanceTimeBy(210L)
        dispatcher.scheduler.runCurrent()
        assertTrue(sut.uiState.value.autoStopPromptVisible)

        sut.onAutoStopPromptStop()
        dispatcher.scheduler.advanceUntilIdle()
        assertFalse(sut.uiState.value.isRecording)
        assertFalse(sut.uiState.value.autoStopPromptVisible)
    }

    @Test
    fun onAutoStopWarningShown_clearsTheOneShotFlag() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 73L
        val sut = vm(stt, autoStopConfig = fastAutoStop)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.runCurrent()

        dispatcher.scheduler.advanceTimeBy(110L)
        dispatcher.scheduler.runCurrent()
        assertTrue(sut.uiState.value.autoStopWarningPending)

        sut.onAutoStopWarningShown()
        assertFalse(sut.uiState.value.autoStopWarningPending)
    }

    @Test
    fun init_collectsVolumeSetting_andPushesIntoAudioPlayer() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        val player = FakeAudioPlayer()
        io.mockk.every { settingsRepo.volume } returns kotlinx.coroutines.flow.flowOf(0.25f, 0.75f)
        vm(stt, player)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(
            "player should receive every volume update the settings flow emits",
            listOf(0.25f, 0.75f),
            player.setVolumeInvocations,
        )
    }

    @Test
    fun autoStop_derivesMinutesFromSettings_when_applySettingsTrue() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        io.mockk.every { settingsRepo.autoStopMinutes } returns kotlinx.coroutines.flow.flowOf(5)
        coEvery { repo.create(any()) } returns 81L

        val sut = vm(
            stt,
            autoStopConfig = AutoStopConfig(
                enabled = true,
                applySettings = true, // default, but explicit for the test's intent
                warningAfterMs = 999_999_999L, // would never fire; ensures we read from settings
                promptAfterMs = 999_999_999L,
                graceAfterPromptMs = 50L,
                extensionMs = 10L,
            ),
        )
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.runCurrent()

        // 5 min = 300_000 ms; warn 3 min before = 120_000 ms.
        dispatcher.scheduler.advanceTimeBy(120_001L)
        dispatcher.scheduler.runCurrent()
        assertTrue(
            "warning fires at settings-derived 5m - 3m = 2m",
            sut.uiState.value.autoStopWarningPending,
        )

        dispatcher.scheduler.advanceTimeBy(180_001L) // reach 5-min prompt
        dispatcher.scheduler.runCurrent()
        assertTrue(
            "prompt fires at settings-derived 5m mark",
            sut.uiState.value.autoStopPromptVisible,
        )
    }

    @Test
    fun onStopTap_cancelsAutoStopTimer() = runTestWithCleanup {
        val stt = FakeSpeechRecognitionDataSource()
        coEvery { repo.create(any()) } returns 74L
        val sut = vm(stt, autoStopConfig = fastAutoStop)
        sut.onRecordTap(language = "nl-NL")
        dispatcher.scheduler.runCurrent()

        // Before warning fires, user stops manually.
        sut.onStopTap()
        dispatcher.scheduler.advanceUntilIdle()

        // Warning + prompt must NEVER surface after an explicit stop.
        assertFalse(sut.uiState.value.autoStopWarningPending)
        assertFalse(sut.uiState.value.autoStopPromptVisible)
        assertFalse(sut.uiState.value.isRecording)
    }

    private fun sampleClip(id: Long, title: String, tags: List<String>) = AudioClip(
        id = id,
        title = title,
        description = null,
        category = AudioCategory.SFX,
        tags = tags,
        durationMs = 5_000,
        filePath = "/nope",
        embeddingVector = null,
        popularityScore = 0.5f,
        popularityUpdatedAt = 0L,
        createdAt = 0L,
        language = "en",
        isBundled = true,
        checksum = "x",
    )
}
