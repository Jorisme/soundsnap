package com.soundsnap.domain.repository

import com.soundsnap.domain.model.RecordingSession
import kotlinx.coroutines.flow.Flow

/**
 * Sprint-1 scope: CRUD on recording sessions + transcript + finalize.
 * STT streaming and export land in later sprints.
 */
interface RecordingRepository {
    suspend fun create(session: RecordingSession): Long
    suspend fun update(session: RecordingSession)
    suspend fun getById(id: Long): RecordingSession?
    fun observeAll(): Flow<List<RecordingSession>>
    fun getInDateRange(start: Long, end: Long): Flow<List<RecordingSession>>
    suspend fun deleteById(id: Long)
    suspend fun updateTranscript(id: Long, transcript: String)
    suspend fun finalize(id: Long, endTime: Long, durationMs: Long)

    /**
     * FR-009 Sprint-3: persist per-segment transcript JSON
     * (`[{startMs, endMs, text}, ...]`) against the session row.
     * Stored as a single text column on `recording_sessions` —
     * callers are responsible for serialization.
     */
    suspend fun updateTranscriptSegments(id: Long, segmentsJson: String)
}
