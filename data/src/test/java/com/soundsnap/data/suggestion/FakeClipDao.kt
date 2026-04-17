package com.soundsnap.data.suggestion

import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.entity.AudioClipEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Tiny stub for [AudioClipDao] used by [DefaultSuggestionEngineTest]. The
 * tests exercise the pure `rankInMemory` path and never hit the DAO, but
 * the engine's constructor requires one.
 */
class FakeClipDao(
    initial: List<AudioClipEntity> = emptyList(),
) : AudioClipDao {
    private val state = MutableStateFlow(initial)
    override suspend fun insert(clip: AudioClipEntity): Long = 0L
    override suspend fun insertAll(clips: List<AudioClipEntity>) { state.value = clips }
    override fun getAll(): Flow<List<AudioClipEntity>> = state
    override suspend fun getById(id: Long): AudioClipEntity? = state.value.firstOrNull { it.id == id }
    override fun getByCategory(category: String): Flow<List<AudioClipEntity>> = state
    override fun searchByTag(tag: String): Flow<List<AudioClipEntity>> = state
    override fun searchByTitle(keyword: String): Flow<List<AudioClipEntity>> = state
    override fun getPopular(limit: Int): Flow<List<AudioClipEntity>> = state
    override suspend fun deleteById(id: Long) { state.value = state.value.filterNot { it.id == id } }
    override suspend fun getClipsMissingEmbedding(): List<AudioClipEntity> =
        state.value.filter { it.embeddingVector == null }
    override suspend fun updateEmbedding(id: Long, vector: ByteArray, now: Long) {
        state.value = state.value.map {
            if (it.id == id) it.copy(embeddingVector = vector, popularityUpdatedAt = now) else it
        }
    }
    override suspend fun updateEmbeddingWithVersion(
        id: Long,
        vector: ByteArray,
        modelVersion: String,
        now: Long,
    ) {
        state.value = state.value.map {
            if (it.id == id) {
                it.copy(
                    embeddingVector = vector,
                    embeddingModelVersion = modelVersion,
                    popularityUpdatedAt = now,
                )
            } else it
        }
    }
    override suspend fun getClipsWithStaleEmbedding(currentVersion: String): List<AudioClipEntity> =
        state.value.filter { it.embeddingModelVersion != currentVersion }
    override fun observeCount(): Flow<Int> = state.map { it.size }
}
