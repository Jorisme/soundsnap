package com.soundsnap.domain.repository

import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.model.Favorite
import kotlinx.coroutines.flow.Flow

/**
 * Single-user app — no `userId` on any method. Unique constraint on `audioClipId`
 * enforces a one-to-one relationship between a clip and its Favorite row.
 */
interface FavoriteRepository {
    fun observeFavoriteClips(): Flow<List<AudioClip>>
    fun observeFavorites(): Flow<List<Favorite>>
    suspend fun addFavorite(audioClipId: Long): Long
    suspend fun removeFavorite(audioClipId: Long)
    suspend fun isFavorited(audioClipId: Long): Boolean
}
