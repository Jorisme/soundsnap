package com.soundsnap.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.domain.model.YourDataStats
import com.soundsnap.domain.repository.PrivacyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * FR-014 Sprint 5 item 5.6 — drives the "Your data" section of the Settings
 * screen. Reads [PrivacyRepository.observeStats] live so counts refresh
 * immediately after a Clear / Reset action.
 */
@HiltViewModel
class PrivacyViewModel @Inject constructor(
    private val privacyRepository: PrivacyRepository,
) : ViewModel() {

    val stats: StateFlow<YourDataStats> = privacyRepository.observeStats()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = YourDataStats.EMPTY,
        )

    fun clearTranscripts() {
        viewModelScope.launch { privacyRepository.clearTranscripts() }
    }

    /**
     * Destructive: clears every table and re-seeds the library. The caller
     * is expected to navigate back to onboarding after this fires.
     */
    fun resetApp(onComplete: () -> Unit) {
        viewModelScope.launch {
            privacyRepository.resetApp()
            onComplete()
        }
    }
}
