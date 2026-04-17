package com.soundsnap.feature.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.domain.repository.RecordingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * FR-009 Sprint 5 item 5.3 — single-session detail screen.
 *
 * Loads the session by id on init. Supports delete + export to JSON or
 * plain-text. Export content is produced pure-functionally by
 * [SessionExporter]; the UI wraps the resulting String in an
 * `Intent.ACTION_SEND` share sheet.
 */
@HiltViewModel
class SessionDetailViewModel @Inject constructor(
    private val recordingRepository: RecordingRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val sessionId: Long =
        savedStateHandle.get<String>(ARG_SESSION_ID)?.toLongOrNull()
            ?: savedStateHandle.get<Long>(ARG_SESSION_ID)
            ?: 0L

    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            if (sessionId <= 0L) {
                _uiState.value = SessionDetailUiState(isLoading = false, notFound = true)
                return@launch
            }
            val result = runCatching { recordingRepository.getById(sessionId) }
            result.onSuccess { session ->
                _uiState.value = SessionDetailUiState(
                    isLoading = false,
                    session = session,
                    notFound = session == null,
                )
            }.onFailure { t ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = t.message ?: "Failed to load session",
                )
            }
        }
    }

    fun onDelete() {
        val current = _uiState.value.session ?: return
        _uiState.value = _uiState.value.copy(isDeleting = true)
        viewModelScope.launch {
            runCatching { recordingRepository.deleteById(current.id) }
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isDeleting = false, deleted = true)
                }
                .onFailure { t ->
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        error = t.message ?: "Failed to delete",
                    )
                }
        }
    }

    /**
     * Returns the export payload for [format], or null if no session is
     * loaded. The UI is responsible for turning this into a share Intent.
     */
    fun renderExport(format: ExportFormat): String? {
        val s = _uiState.value.session ?: return null
        return when (format) {
            ExportFormat.JSON -> SessionExporter.toJson(s)
            ExportFormat.PLAIN_TEXT -> SessionExporter.toPlainText(s)
        }
    }

    fun clearError() {
        if (_uiState.value.error != null) {
            _uiState.value = _uiState.value.copy(error = null)
        }
    }

    companion object {
        const val ARG_SESSION_ID = "sessionId"
    }
}
