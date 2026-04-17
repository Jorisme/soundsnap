package com.soundsnap.domain.model

/**
 * Broad audio-clip taxonomy used across library filtering, suggestions, and settings.
 * Persisted as the string name (e.g. "MUSIC") in Room.
 */
enum class AudioCategory {
    MUSIC,
    QUOTE,
    SFX,
    MEME,
    ;

    companion object {
        fun fromRaw(raw: String): AudioCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SFX
    }
}
