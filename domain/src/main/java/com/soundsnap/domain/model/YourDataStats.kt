package com.soundsnap.domain.model

/**
 * FR-014 Sprint 5 item 5.6 — live counters the "Your data" settings panel
 * renders so users see exactly what SoundSnap keeps on-device.
 */
data class YourDataStats(
    /** Total `recording_sessions` rows currently stored. */
    val sessionCount: Int,
    /** Total transcript + transcript-segments storage in bytes. */
    val transcriptBytes: Long,
    /** Total `favorites` rows. */
    val favoritesCount: Int,
    /** Total clips cached in `audio_clips`. */
    val clipsCachedCount: Int,
) {
    companion object {
        val EMPTY = YourDataStats(
            sessionCount = 0,
            transcriptBytes = 0L,
            favoritesCount = 0,
            clipsCachedCount = 0,
        )
    }
}
