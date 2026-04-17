package com.soundsnap.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val language: String = "nl",
    val micSensitivity: Float = 0.5f,
    val volume: Float = 0.8f,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.language,
        settingsRepository.micSensitivity,
        settingsRepository.volume,
    ) { lang, sens, vol -> SettingsUiState(lang, sens, vol) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState(),
        )

    fun setLanguage(language: String) {
        viewModelScope.launch { settingsRepository.setLanguage(language) }
    }

    fun setMicSensitivity(value: Float) {
        viewModelScope.launch { settingsRepository.setMicSensitivity(value) }
    }

    fun setVolume(value: Float) {
        viewModelScope.launch { settingsRepository.setVolume(value) }
    }
}
