package com.soundsnap.domain.model

/**
 * A single suggestion shown in a recording session (blueprint §7.1).
 * `rank` is 1..5, `matchScore` is 0..1.
 */
data class Suggestion(
    val id: Long = 0L,
    val sessionId: Long,
    val audioClipId: Long,
    val rank: Int,
    val suggestedAt: Long,
    val matchScore: Float,
    val matchMethod: MatchMethod,
    val wasPlayed: Boolean = false,
    val dismissalReason: String? = null,
)
