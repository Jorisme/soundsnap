package com.soundsnap.domain.repository

import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.model.AudioCategory
import kotlinx.coroutines.flow.Flow

/**
 * Sprint-1 scope: CRUD + tag/title/category/popularity queries on the bundled library.
 * Semantic embedding search, library refresh, and remote bootstrap land in later sprints.
 */
interface AudioRepository {
    fun observeAll(): Flow<List<AudioClip>>
    suspend fun getById(id: Long): AudioClip?
    fun getByCategory(category: AudioCategory): Flow<List<AudioClip>>
    fun searchByTag(tag: String): Flow<List<AudioClip>>
    fun searchByTitle(keyword: String): Flow<List<AudioClip>>
    fun getPopular(limit: Int): Flow<List<AudioClip>>
    suspend fun insert(clip: AudioClip): Long
    suspend fun insertAll(clips: List<AudioClip>)
    suspend fun deleteById(id: Long)
}
