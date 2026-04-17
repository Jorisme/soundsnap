package com.soundsnap.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "soundsnap_settings")

/**
 * FR-011 DataStore-backed [SettingsRepository]. Sprint 5 item 5.4 added
 * category filters + auto-stop minutes. Defaults:
 *   - language: `"nl"`
 *   - micSensitivity: 0.5f
 *   - volume: 0.8f
 *   - categoryFilters: empty Set (treated as "all categories on" — see
 *     contract) so first-launch users see everything.
 *   - autoStopMinutes: 30 (blueprint FR-011 default)
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SettingsRepository {

    private val keyLanguage = stringPreferencesKey("language")
    private val keyMicSensitivity = floatPreferencesKey("mic_sensitivity")
    private val keyVolume = floatPreferencesKey("volume")
    private val keyCategoryFilters = stringSetPreferencesKey("category_filters")
    private val keyAutoStopMinutes = intPreferencesKey("auto_stop_minutes")

    override val language: Flow<String> =
        context.settingsDataStore.data.map { it[keyLanguage] ?: "nl" }

    override val micSensitivity: Flow<Float> =
        context.settingsDataStore.data.map { it[keyMicSensitivity] ?: 0.5f }

    override val volume: Flow<Float> =
        context.settingsDataStore.data.map { it[keyVolume] ?: 0.8f }

    override val categoryFilters: Flow<Set<AudioCategory>> =
        context.settingsDataStore.data.map { prefs ->
            prefs[keyCategoryFilters]
                ?.mapNotNull { runCatching { AudioCategory.valueOf(it) }.getOrNull() }
                ?.toSet()
                ?: emptySet()
        }

    override val autoStopMinutes: Flow<Int> =
        context.settingsDataStore.data.map { it[keyAutoStopMinutes] ?: SettingsRepository.DEFAULT_AUTO_STOP_MINUTES }

    override suspend fun setLanguage(language: String) {
        context.settingsDataStore.edit { it[keyLanguage] = language }
    }

    override suspend fun setMicSensitivity(value: Float) {
        context.settingsDataStore.edit { it[keyMicSensitivity] = value }
    }

    override suspend fun setVolume(value: Float) {
        context.settingsDataStore.edit { it[keyVolume] = value }
    }

    override suspend fun setCategoryFilters(categories: Set<AudioCategory>) {
        context.settingsDataStore.edit { prefs ->
            prefs[keyCategoryFilters] = categories.map { it.name }.toSet()
        }
    }

    override suspend fun setAutoStopMinutes(minutes: Int) {
        require(minutes in SettingsRepository.ALLOWED_AUTO_STOP_MINUTES) {
            "autoStopMinutes must be one of ${SettingsRepository.ALLOWED_AUTO_STOP_MINUTES}; got $minutes"
        }
        context.settingsDataStore.edit { it[keyAutoStopMinutes] = minutes }
    }
}
