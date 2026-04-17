package com.soundsnap.data.repository

import com.soundsnap.data.db.dao.FavoriteDao
import com.soundsnap.data.db.entity.FavoriteEntity
import com.soundsnap.data.mapper.toDomain
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.model.Favorite
import com.soundsnap.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
) : FavoriteRepository {

    override fun observeFavoriteClips(): Flow<List<AudioClip>> =
        favoriteDao.observeFavoriteClips().map { list -> list.map { it.toDomain() } }

    override fun observeFavorites(): Flow<List<Favorite>> =
        favoriteDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun addFavorite(audioClipId: Long): Long =
        favoriteDao.addFavorite(
            FavoriteEntity(
                audioClipId = audioClipId,
                addedAt = System.currentTimeMillis(),
                userNotes = null,
            ),
        )

    override suspend fun removeFavorite(audioClipId: Long) {
        favoriteDao.removeFavorite(audioClipId)
    }

    override suspend fun isFavorited(audioClipId: Long): Boolean =
        favoriteDao.isFavorited(audioClipId)
}
