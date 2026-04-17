package com.soundsnap.domain.model

/**
 * Origin of an AudioPlayback record — whether the clip was auto-suggested,
 * manually searched, played from favorites, or replayed from history.
 */
enum class PlaybackSource {
    AUTO_SUGGESTION,
    MANUAL_SEARCH,
    FAVORITE,
    HISTORY,
    ;

    companion object {
        fun fromRaw(raw: String): PlaybackSource =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MANUAL_SEARCH
    }
}
