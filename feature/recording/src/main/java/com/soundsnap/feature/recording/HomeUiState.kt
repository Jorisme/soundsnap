package com.soundsnap.feature.recording

import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.Polarity

/**
 * UI state for the SoundSnap HomeScreen.
 *
 * Sprint-3 scope adds [suggestions] (rendered as cards below the record
 * button) and [isRanking] (spinner / skeleton hint while the
 * [com.soundsnap.data.suggestion.SuggestionEngine] runs).
 */
data class HomeUiState(
    val isRecording: Boolean = false,
    val sessionId: Long? = null,
    val liveTranscript: String = "",
    val currentPartial: String = "",
    val detectedKeywords: List<String> = emptyList(),
    val sentiment: Polarity? = null,
    val sentimentConfidence: Float = 0f,
    val topics: List<String> = emptyList(),
    val recognitionAvailable: Boolean = true,
    val error: String? = null,
    val permissionDenied: Boolean = false,
    val suggestions: List<SuggestionCardUi> = emptyList(),
    val isRanking: Boolean = false,
    /** FR-006: id of the clip whose audio is currently playing, else null. */
    val playingClipId: Long? = null,
    /** FR-006: current playback progress 0f..1f (0f when idle). */
    val playbackProgress: Float = 0f,
    /**
     * FR-009 Sprint 5 item 5.3b — true while a one-shot "recording
     * auto-stops in 3 minutes" toast is pending on the UI. Flip back to
     * false via [HomeScreenViewModel.onAutoStopWarningShown] after
     * rendering.
     */
    val autoStopWarningPending: Boolean = false,
    /**
     * FR-009 Sprint 5 item 5.3b — true when the 30-minute "Continue
     * recording?" dialog should be shown. User must either extend or
     * stop; timeout triggers auto-stop internally.
     */
    val autoStopPromptVisible: Boolean = false,
)

/**
 * Presentation model for a single FR-005 suggestion card.
 * Keeps rendering code free of Room/domain types.
 */
data class SuggestionCardUi(
    val suggestionId: Long,
    val clipId: Long,
    val title: String,
    val category: AudioCategory,
    val durationMs: Int,
    val matchScore: Float,
    /** FR-006 playback source; relative to bundled `assets/audio/` tree. */
    val filePath: String = "",
    val wasPlayed: Boolean = false,
    val isBookmarked: Boolean = false,
)
