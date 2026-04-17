package com.soundsnap.data.audio

import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.soundsnap.domain.audio.AudioPlayer
import com.soundsnap.domain.audio.PlaybackState
import com.soundsnap.domain.audio.PlaybackStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ExoPlayerAudioPlayer"
private const val ASSET_PREFIX = "file:///android_asset/audio/"
private const val PLACEHOLDER_ASSET = "placeholder.wav"
private const val PROGRESS_POLL_MS = 75L

/**
 * Production [AudioPlayer] backed by Media3 ExoPlayer.
 *
 * Sprint-4 FR-006 scope:
 *   - Plays a clip from `assets/audio/<filePath>`. If the asset is missing
 *     (most seed clips are manifest-only for now) we transparently fall
 *     back to `assets/audio/placeholder.wav` so the user still hears
 *     something and the waveform animates.
 *   - Exposes [state] + [progress] as StateFlows for the ViewModel to
 *     mirror into UI state.
 *   - Stopping a clip and re-playing the same clip does NOT create a
 *     queue (FR-006 acceptance).
 *
 * All Player mutations must happen on the application main thread — see
 * [ExoPlayer] contract.
 */
@Singleton
class ExoPlayerAudioPlayer @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AudioPlayer {

    private val _state = MutableStateFlow(PlaybackState.IDLE)
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    override val progress: StateFlow<Float> = _progress.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Main)
    private var progressJob: Job? = null

    /**
     * Lazily built on the main thread — avoids spinning up the player on
     * app start when no one plays anything, and keeps test-only graph
     * construction cheap.
     */
    private var player: ExoPlayer? = null

    private fun ensurePlayer(): ExoPlayer {
        val existing = player
        if (existing != null) return existing
        val created = ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    when (state) {
                        Player.STATE_BUFFERING -> updateStatus(PlaybackStatus.LOADING)
                        Player.STATE_READY -> if (isPlaying) updateStatus(PlaybackStatus.PLAYING)
                        Player.STATE_ENDED -> {
                            _progress.value = 1f
                            updateStatus(PlaybackStatus.STOPPED)
                        }
                    }
                }

                override fun onIsPlayingChanged(playing: Boolean) {
                    if (playing) updateStatus(PlaybackStatus.PLAYING)
                }

                override fun onPlayerError(error: PlaybackException) {
                    Log.w(TAG, "playback error: ${error.message}", error)
                    _state.value = _state.value.copy(
                        status = PlaybackStatus.ERROR,
                        errorMessage = error.message,
                    )
                }
            })
        }
        player = created
        return created
    }

    private fun updateStatus(status: PlaybackStatus) {
        _state.value = _state.value.copy(status = status)
    }

    override fun play(clipId: Long, filePath: String) {
        scope.launch {
            val uri = resolveAssetUri(filePath)
            val p = ensurePlayer()
            p.stop()
            p.clearMediaItems()
            _state.value = PlaybackState(clipId = clipId, status = PlaybackStatus.LOADING)
            _progress.value = 0f
            p.setMediaItem(MediaItem.fromUri(uri))
            p.prepare()
            p.volume = currentVolume
            p.playWhenReady = true
            startProgressPolling()
        }
    }

    override fun stop() {
        scope.launch {
            progressJob?.cancel()
            progressJob = null
            player?.stop()
            _progress.value = 0f
            _state.value = PlaybackState.IDLE
        }
    }

    /**
     * Latest volume set via [setVolume]. Applied both immediately to the
     * live player (if any) and to every subsequent [play] call — Media3's
     * `Interpolator` resets certain per-play mixers, so we re-apply on
     * prepare().
     */
    @Volatile
    private var currentVolume: Float = 1f

    override fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        currentVolume = clamped
        scope.launch { player?.volume = clamped }
    }

    override fun release() {
        scope.launch {
            progressJob?.cancel()
            progressJob = null
            player?.release()
            player = null
            _state.value = PlaybackState.IDLE
            _progress.value = 0f
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val p = player ?: break
                val duration = p.duration.takeIf { it > 0 } ?: 0L
                val position = p.currentPosition.coerceAtLeast(0L)
                _progress.value = if (duration > 0) {
                    (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                } else 0f
                delay(PROGRESS_POLL_MS)
            }
        }
    }

    /**
     * Pick the best asset URI for [filePath]. Tries the exact path first;
     * if that asset is missing (common in Sprint 4 — most seed clips have
     * no bundled audio yet) falls back to the single shipped
     * `placeholder.wav`.
     */
    private suspend fun resolveAssetUri(filePath: String): String = withContext(Dispatchers.IO) {
        val candidate = filePath.trim().removePrefix("/")
        val available = runCatching {
            context.assets.open("audio/$candidate").close()
            true
        }.getOrDefault(false)
        if (available) ASSET_PREFIX + candidate else ASSET_PREFIX + PLACEHOLDER_ASSET
    }
}
