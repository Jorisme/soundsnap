package com.soundsnap.domain.audio

import kotlinx.coroutines.flow.StateFlow

/**
 * FR-006 audio playback contract.
 *
 * Implementations (Media3 ExoPlayer in production, `FakeAudioPlayer` in
 * unit tests) expose reactive [state] and [progress] so the UI can render
 * a waveform animation without polling. File paths are relative to the
 * bundled `assets/audio/` tree (e.g. `seed/party_anthem_loop.ogg`); missing
 * assets fall back to `assets/audio/placeholder.wav`.
 *
 * Blueprint acceptance:
 *   - Playback starts within 500ms (NFR-004)
 *   - Waveform visualizer reflects progress
 *   - Stop/pause interrupts cleanly
 *   - Multiple plays of same clip don't create a queue
 */
interface AudioPlayer {
    /** Lifecycle state of the underlying player. */
    val state: StateFlow<PlaybackState>

    /** Current playback progress in the 0f..1f range; 0f when idle. */
    val progress: StateFlow<Float>

    /**
     * Start playback of [filePath]. If another clip is already playing it
     * is stopped first (no queueing). [clipId] is exposed on the state
     * so the UI can tell which card is active.
     */
    fun play(clipId: Long, filePath: String)

    /** Stop the current clip (if any) and reset progress to 0f. */
    fun stop()

    /**
     * FR-011 Sprint 5 item 5.4 — set the playback volume multiplier.
     * Valid range is 0f..1f inclusive; values outside are clamped.
     * Applies immediately if a clip is playing, and persists across
     * subsequent [play] calls until changed.
     */
    fun setVolume(volume: Float)

    /** Free underlying resources. Safe to call multiple times. */
    fun release()
}

/**
 * Full playback lifecycle. [clipId] == 0L when no clip is active.
 */
data class PlaybackState(
    val clipId: Long = 0L,
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val errorMessage: String? = null,
) {
    companion object {
        val IDLE = PlaybackState()
    }
}

enum class PlaybackStatus { IDLE, LOADING, PLAYING, STOPPED, ERROR }
