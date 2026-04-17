package com.soundsnap.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.soundsnap.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "soundsnap_settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    private val keyLanguage = stringPreferencesKey("language")
    private val keyMicSensitivity = floatPreferencesKey("mic_sensitivity")
    private val keyVolume = floatPreferencesKey("volume")

    override val language: Flow<String> =
        context.settingsDataStore.data.map { it[keyLanguage] ?: "nl" }

    override val micSensitivity: Flow<Float> =
        context.settingsDataStore.data.map { it[keyMicSensitivity] ?: 0.5f }

    override val volume: Flow<Float> =
        context.settingsDataStore.data.map { it[keyVolume] ?: 0.8f }

    override suspend fun setLanguage(language: String) {
        context.settingsDataStore.edit { it[keyLanguage] = language }
    }

    override suspend fun setMicSensitivity(value: Float) {
        context.settingsDataStore.edit { it[keyMicSensitivity] = value }
    }

    override suspend fun setVolume(value: Float) {
        context.settingsDataStore.edit { it[keyVolume] = value }
    }
}
