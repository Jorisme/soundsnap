package com.soundsnap.data.repository

import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.mapper.toDomain
import com.soundsnap.data.mapper.toEntity
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val audioClipDao: AudioClipDao,
) : AudioRepository {

    override fun observeAll(): Flow<List<AudioClip>> =
        audioClipDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): AudioClip? =
        audioClipDao.getById(id)?.toDomain()

    override fun getByCategory(category: AudioCategory): Flow<List<AudioClip>> =
        audioClipDao.getByCategory(category.name).map { list -> list.map { it.toDomain() } }

    override fun searchByTag(tag: String): Flow<List<AudioClip>> =
        audioClipDao.searchByTag(tag).map { list -> list.map { it.toDomain() } }

    override fun searchByTitle(keyword: String): Flow<List<AudioClip>> =
        audioClipDao.searchByTitle(keyword).map { list -> list.map { it.toDomain() } }

    override fun getPopular(limit: Int): Flow<List<AudioClip>> =
        audioClipDao.getPopular(limit).map { list -> list.map { it.toDomain() } }

    override suspend fun insert(clip: AudioClip): Long = audioClipDao.insert(clip.toEntity())

    override suspend fun insertAll(clips: List<AudioClip>) {
        audioClipDao.insertAll(clips.map { it.toEntity() })
    }

    override suspend fun deleteById(id: Long) {
        audioClipDao.deleteById(id)
    }
}
