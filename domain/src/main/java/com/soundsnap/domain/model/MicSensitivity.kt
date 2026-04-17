package com.soundsnap.domain.model

/**
 * Microphone-sensitivity preset applied when capturing a recording session.
 * Persisted as the string name in Room / DataStore.
 */
enum class MicSensitivity {
    LOW,
    MEDIUM,
    HIGH,
    ;

    companion object {
        fun fromRaw(raw: String): MicSensitivity =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}
