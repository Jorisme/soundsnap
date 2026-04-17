package com.soundsnap.domain.model

/**
 * A single playback event for an audio clip (blueprint §7.1 `audio_playbacks`).
 * `sessionId` is nullable: playback can occur outside an active recording session
 * (e.g. from Favorites or Search tab).
 */
data class AudioPlayback(
    val id: Long = 0L,
    val audioClipId: Long,
    val sessionId: Long? = null,
    val playedAt: Long,
    val durationPlayedMs: Int,
    val wasCompleted: Boolean,
    val userRating: Int = 0,
    val playbackSource: PlaybackSource,
)
