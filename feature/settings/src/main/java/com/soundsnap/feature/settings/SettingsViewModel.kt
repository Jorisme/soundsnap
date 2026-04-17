package com.soundsnap.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.domain.model.AudioCategory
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
    /**
     * FR-011 Sprint 5 item 5.4 — active category whitelist. Empty set is
     * rendered as "all categories" in the UI (no chip selected == no filter).
     */
    val categoryFilters: Set<AudioCategory> = emptySet(),
    /**
     * FR-009 Sprint 5 item 5.4 — auto-stop length in minutes. Defaults to
     * the 30-min blueprint value.
     */
    val autoStopMinutes: Int = SettingsRepository.DEFAULT_AUTO_STOP_MINUTES,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.language,
        settingsRepository.micSensitivity,
        settingsRepository.volume,
        settingsRepository.categoryFilters,
        settingsRepository.autoStopMinutes,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        SettingsUiState(
            language = values[0] as String,
            micSensitivity = values[1] as Float,
            volume = values[2] as Float,
            categoryFilters = values[3] as Set<AudioCategory>,
            autoStopMinutes = values[4] as Int,
        )
    }.stateIn(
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

    /**
     * Toggle [category] in the active filter set. An empty final set
     * means "all categories" (the suggestion engine treats empty == no
     * filter).
     */
    fun toggleCategoryFilter(category: AudioCategory) {
        viewModelScope.launch {
            val current = uiState.value.categoryFilters
            val next = if (category in current) current - category else current + category
            settingsRepository.setCategoryFilters(next)
        }
    }

    /**
     * FR-009 — valid inputs are [SettingsRepository.ALLOWED_AUTO_STOP_MINUTES]
     * (5 / 10 / 30). The repository enforces the domain; the UI is
     * responsible for only offering valid options.
     */
    fun setAutoStopMinutes(minutes: Int) {
        viewModelScope.launch { settingsRepository.setAutoStopMinutes(minutes) }
    }
}
