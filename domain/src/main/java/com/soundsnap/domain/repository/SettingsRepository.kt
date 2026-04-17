package com.soundsnap.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val language: Flow<String>
    val micSensitivity: Flow<Float>
    val volume: Flow<Float>

    suspend fun setLanguage(language: String)
    suspend fun setMicSensitivity(value: Float)
    suspend fun setVolume(value: Float)
}
