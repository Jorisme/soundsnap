package com.soundsnap.feature.history

import com.soundsnap.domain.model.RecordingSession

/**
 * FR-009 Sprint 5 item 5.3 — list + detail state for session history.
 */
data class HistoryUiState(
    val isLoading: Boolean = true,
    val groups: List<HistoryGroup> = emptyList(),
    val error: String? = null,
)

/** Day-bucketed group of session rows, for section headers in the list. */
data class HistoryGroup(
    /** Start-of-day epoch millis — the bucket key. Display is formatted by the UI. */
    val dayStartEpochMs: Long,
    val sessions: List<SessionSummary>,
)

/** Lightweight projection of [RecordingSession] for the list screen. */
data class SessionSummary(
    val id: Long,
    val startTime: Long,
    val durationMs: Long,
    val suggestionCount: Int,
    val playbackCount: Int,
    val language: String,
    /** First ~80 chars of the transcript; null if no transcript captured. */
    val transcriptPreview: String?,
)

data class SessionDetailUiState(
    val isLoading: Boolean = true,
    val session: RecordingSession? = null,
    val notFound: Boolean = false,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false,
    val error: String? = null,
)

/**
 * The two export formats the share sheet exposes, per Sprint 5 plan §Decisions #4.
 *   - `JSON`: full schema (session metadata + transcript segments).
 *   - `PLAIN_TEXT`: concatenated final transcript segments, human-readable.
 */
enum class ExportFormat { JSON, PLAIN_TEXT }
