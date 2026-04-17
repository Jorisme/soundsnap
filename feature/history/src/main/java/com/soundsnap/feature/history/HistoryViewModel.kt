package com.soundsnap.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

/**
 * FR-009 Sprint 5 item 5.3 — session history list.
 *
 * Observes [RecordingRepository.observeAll], projects each row to a
 * [SessionSummary], buckets by start-of-day, and exposes the result.
 * Delete uses [RecordingRepository.deleteById]; the observed stream
 * handles the UI refresh automatically.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val recordingRepository: RecordingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            recordingRepository.observeAll()
                .onEach { rows ->
                    _uiState.value = HistoryUiState(
                        isLoading = false,
                        groups = groupByDay(rows),
                        error = null,
                    )
                }
                .catch { t ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = t.message ?: "Failed to load history",
                    )
                }
                .collect { /* side effects already in onEach */ }
        }
    }

    fun onDeleteSession(id: Long) {
        viewModelScope.launch {
            runCatching { recordingRepository.deleteById(id) }
                .onFailure { t ->
                    _uiState.value = _uiState.value.copy(
                        error = t.message ?: "Failed to delete session",
                    )
                }
            // Success path: observeAll flow emits a new list; UI refreshes.
        }
    }

    /** Public for test + UI — clears any previously-set error banner. */
    fun clearError() {
        if (_uiState.value.error != null) {
            _uiState.value = _uiState.value.copy(error = null)
        }
    }

    private fun groupByDay(rows: List<RecordingSession>): List<HistoryGroup> {
        if (rows.isEmpty()) return emptyList()
        return rows
            .sortedByDescending { it.startTime }
            .groupBy { startOfDay(it.startTime) }
            .toSortedMap(compareByDescending { it })
            .map { (dayStart, sessions) ->
                HistoryGroup(
                    dayStartEpochMs = dayStart,
                    sessions = sessions.map { it.toSummary() },
                )
            }
    }

    private fun startOfDay(epochMs: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMs
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun RecordingSession.toSummary(): SessionSummary = SessionSummary(
        id = id,
        startTime = startTime,
        durationMs = durationMs,
        suggestionCount = suggestionCount,
        playbackCount = playbackCount,
        language = language,
        transcriptPreview = transcript
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.take(TRANSCRIPT_PREVIEW_CHARS),
    )

    companion object {
        private const val TRANSCRIPT_PREVIEW_CHARS = 120
    }
}
