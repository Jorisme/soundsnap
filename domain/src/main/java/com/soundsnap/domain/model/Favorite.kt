package com.soundsnap.domain.model

/**
 * A user-saved favorite. Single-user app — no userId; `audioClipId` is unique.
 * Mirrors the `favorites` Room table (blueprint §7.1).
 */
data class Favorite(
    val id: Long = 0L,
    val audioClipId: Long,
    val addedAt: Long,
    val userNotes: String? = null,
    val playbackCount: Int = 0,
)
