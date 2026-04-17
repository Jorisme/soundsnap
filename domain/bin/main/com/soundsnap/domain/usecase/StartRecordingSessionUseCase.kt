package com.soundsnap.domain.usecase

import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * FR-009: Open a new recording session and persist the opening row.
 *
 * Emits a single [Result] carrying the Room-assigned `sessionId`. Failures
 * (DB IO, etc.) are wrapped in [Result.failure] so callers don't need a
 * try/catch around collect.
 */
class StartRecordingSessionUseCase @Inject constructor(
    private val repository: RecordingRepository,
) {
    operator fun invoke(
        language: String,
        micSensitivity: MicSensitivity,
        now: () -> Long = { System.currentTimeMillis() },
    ): Flow<Result<Long>> = flow {
        val session = RecordingSession(
            id = 0L,
            startTime = now(),
            endTime = null,
            durationMs = 0L,
            transcript = null,
            transcriptSegments = null,
            suggestionCount = 0,
            playbackCount = 0,
            notes = null,
            language = language,
            micSensitivity = micSensitivity,
            exported = false,
        )
        val result = runCatching { repository.create(session) }
        emit(result)
    }
}
