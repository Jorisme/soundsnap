package com.soundsnap.data.repository

import com.soundsnap.data.db.dao.AudioPlaybackDao
import com.soundsnap.data.mapper.toDomain
import com.soundsnap.data.mapper.toEntity
import com.soundsnap.domain.model.AudioPlayback
import com.soundsnap.domain.repository.AudioPlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioPlaybackRepositoryImpl @Inject constructor(
    private val audioPlaybackDao: AudioPlaybackDao,
) : AudioPlaybackRepository {

    override suspend fun insert(playback: AudioPlayback): Long =
        audioPlaybackDao.insert(playback.toEntity())

    override fun getForSession(sessionId: Long): Flow<List<AudioPlayback>> =
        audioPlaybackDao.getForSession(sessionId).map { list -> list.map { it.toDomain() } }

    override fun recent(limit: Int): Flow<List<AudioPlayback>> =
        audioPlaybackDao.recent(limit).map { list -> list.map { it.toDomain() } }
}
