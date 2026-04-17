package com.soundsnap.domain.usecase

import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * FR-009: Close an open recording session. Writes the final transcript,
 * sets `end_time`, computes `duration_ms`, and returns the persisted row.
 */
class StopRecordingSessionUseCase @Inject constructor(
    private val repository: RecordingRepository,
) {
    operator fun invoke(
        sessionId: Long,
        finalTranscript: String?,
        now: () -> Long = { System.currentTimeMillis() },
    ): Flow<Result<RecordingSession>> = flow {
        val result = runCatching {
            val existing = repository.getById(sessionId)
                ?: error("Recording session $sessionId not found")
            val endTime = now()
            val duration = (endTime - existing.startTime).coerceAtLeast(0L)
            if (finalTranscript != null) {
                repository.updateTranscript(sessionId, finalTranscript)
            }
            repository.finalize(sessionId, endTime, duration)
            // Re-fetch after updates so callers see the persisted state.
            repository.getById(sessionId)
                ?: existing.copy(endTime = endTime, durationMs = duration, transcript = finalTranscript)
        }
        emit(result)
    }
}
