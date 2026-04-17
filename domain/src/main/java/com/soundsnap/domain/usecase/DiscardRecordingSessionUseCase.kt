package com.soundsnap.domain.usecase

import com.soundsnap.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * FR-009: Discard an open recording session — deletes the session row
 * without persisting any transcript.
 */
class DiscardRecordingSessionUseCase @Inject constructor(
    private val repository: RecordingRepository,
) {
    operator fun invoke(sessionId: Long): Flow<Result<Unit>> = flow {
        val result = runCatching { repository.deleteById(sessionId) }
        emit(result)
    }
}
