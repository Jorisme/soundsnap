package com.soundsnap.domain.model

/**
 * A recording session — open (endTime == null) or closed — mirroring the
 * `recording_sessions` Room table (blueprint §7.1). Single-user app, so no userId.
 */
data class RecordingSession(
    val id: Long = 0L,
    val startTime: Long,
    val endTime: Long? = null,
    val durationMs: Long = 0L,
    val transcript: String? = null,
    val transcriptSegments: String? = null,
    val suggestionCount: Int = 0,
    val playbackCount: Int = 0,
    val notes: String? = null,
    val language: String,
    val micSensitivity: MicSensitivity = MicSensitivity.MEDIUM,
    val exported: Boolean = false,
)
