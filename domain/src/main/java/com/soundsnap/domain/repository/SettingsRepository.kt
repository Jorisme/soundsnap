package com.soundsnap.domain.repository

import com.soundsnap.domain.model.AudioCategory
import kotlinx.coroutines.flow.Flow

/**
 * FR-011 Settings & Preferences — single source of truth for user-adjustable
 * knobs. Backed by DataStore in [com.soundsnap.data.repository.SettingsRepositoryImpl].
 *
 * Sprint 5 item 5.4 added [categoryFilters] + [autoStopMinutes] so that the
 * suggestion pipeline, audio player, and recording auto-stop logic all read
 * their config from the same place — the user's settings screen.
 */
interface SettingsRepository {
    /** IETF BCP-47 language tag; default `"nl"`. */
    val language: Flow<String>

    /** Mic sensitivity as a 0f..1f slider; default `0.5f`. */
    val micSensitivity: Flow<Float>

    /** Playback volume as a 0f..1f slider; default `0.8f`. */
    val volume: Flow<Float>

    /**
     * Which [AudioCategory]s may appear in suggestions. Empty set == "all on"
     * (same end-user outcome as toggling every category on; keeps the
     * flow-initial value trivial). Default: all four categories enabled.
     */
    val categoryFilters: Flow<Set<AudioCategory>>

    /**
     * FR-009 auto-stop timeout in minutes. Default: 30. UI exposes
     * 5 / 10 / 30 per blueprint. The `HomeScreenViewModel` collects this
     * and rebuilds its `AutoStopConfig` at the next session start.
     */
    val autoStopMinutes: Flow<Int>

    suspend fun setLanguage(language: String)
    suspend fun setMicSensitivity(value: Float)
    suspend fun setVolume(value: Float)
    suspend fun setCategoryFilters(categories: Set<AudioCategory>)
    suspend fun setAutoStopMinutes(minutes: Int)

    companion object {
        /** FR-009 / FR-011 default auto-stop minutes — blueprint-specified. */
        const val DEFAULT_AUTO_STOP_MINUTES: Int = 30

        /** FR-011 — the three valid auto-stop options the UI exposes. */
        val ALLOWED_AUTO_STOP_MINUTES: Set<Int> = setOf(5, 10, 30)
    }
}
