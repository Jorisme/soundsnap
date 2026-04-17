package com.soundsnap.data.repository

import com.soundsnap.data.db.dao.RecordingSessionDao
import com.soundsnap.data.mapper.toDomain
import com.soundsnap.data.mapper.toEntity
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordingRepositoryImpl @Inject constructor(
    private val recordingSessionDao: RecordingSessionDao,
) : RecordingRepository {

    override suspend fun create(session: RecordingSession): Long =
        recordingSessionDao.insert(session.toEntity())

    override suspend fun update(session: RecordingSession) {
        recordingSessionDao.update(session.toEntity())
    }

    override suspend fun getById(id: Long): RecordingSession? =
        recordingSessionDao.getById(id)?.toDomain()

    override fun observeAll(): Flow<List<RecordingSession>> =
        recordingSessionDao.getAll().map { list -> list.map { it.toDomain() } }

    override fun getInDateRange(start: Long, end: Long): Flow<List<RecordingSession>> =
        recordingSessionDao.getInDateRange(start, end).map { list -> list.map { it.toDomain() } }

    override suspend fun deleteById(id: Long) {
        recordingSessionDao.deleteById(id)
    }

    override suspend fun updateTranscript(id: Long, transcript: String) {
        recordingSessionDao.updateTranscript(id, transcript)
    }

    override suspend fun finalize(id: Long, endTime: Long, durationMs: Long) {
        recordingSessionDao.finalize(id, endTime, durationMs)
    }

    override suspend fun updateTranscriptSegments(id: Long, segmentsJson: String) {
        recordingSessionDao.updateTranscriptSegments(id, segmentsJson)
    }
}
