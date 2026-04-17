package com.soundsnap.domain.model

/**
 * How a suggestion was matched to a recording-session context.
 * Persisted as the string name in Room.
 */
enum class MatchMethod {
    TAG_MATCH,
    SEMANTIC,
    HYBRID,
    ;

    companion object {
        fun fromRaw(raw: String): MatchMethod =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: TAG_MATCH
    }
}
