package com.soundsnap.feature.recording.audio

import com.soundsnap.domain.audio.AudioPlayer
import com.soundsnap.domain.audio.PlaybackState
import com.soundsnap.domain.audio.PlaybackStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Test double for [AudioPlayer]. Records every `play` / `stop` / `release`
 * invocation and lets the test author drive the exposed [state] /
 * [progress] flows synchronously. No real audio is produced.
 */
class FakeAudioPlayer : AudioPlayer {

    private val _state = MutableStateFlow(PlaybackState.IDLE)
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    override val progress: StateFlow<Float> = _progress.asStateFlow()

    /** All play calls in invocation order. */
    val playInvocations: MutableList<PlayCall> = mutableListOf()
    var stopCount: Int = 0
        private set
    var releaseCount: Int = 0
        private set

    /** All volume values the VM pushed into the player, in order (latest = last). */
    val setVolumeInvocations: MutableList<Float> = mutableListOf()

    override fun play(clipId: Long, filePath: String) {
        playInvocations += PlayCall(clipId, filePath)
        _state.value = PlaybackState(clipId = clipId, status = PlaybackStatus.PLAYING)
        _progress.value = 0f
    }

    override fun stop() {
        stopCount++
        _state.value = PlaybackState.IDLE
        _progress.value = 0f
    }

    override fun setVolume(volume: Float) {
        setVolumeInvocations += volume.coerceIn(0f, 1f)
    }

    override fun release() {
        releaseCount++
    }

    /** Drive progress from a test. */
    fun emitProgress(value: Float) {
        _progress.value = value.coerceIn(0f, 1f)
    }

    /** Drive a terminal state from a test. */
    fun emitState(state: PlaybackState) {
        _state.value = state
    }

    data class PlayCall(val clipId: Long, val filePath: String)
}
