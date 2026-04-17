package com.soundsnap.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.soundsnap.data.db.entity.AudioClipEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the `audio_clips` table (blueprint §7.2).
 *
 * Sprint-1 scope: CRUD + tag/title/category/popularity queries. Semantic
 * embedding search lands in a later sprint.
 */
@Dao
interface AudioClipDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(clip: AudioClipEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(clips: List<AudioClipEntity>)

    @Query("SELECT * FROM audio_clips ORDER BY title ASC")
    fun getAll(): Flow<List<AudioClipEntity>>

    @Query("SELECT * FROM audio_clips WHERE id = :id")
    suspend fun getById(id: Long): AudioClipEntity?

    @Query("SELECT * FROM audio_clips WHERE category = :category ORDER BY title ASC")
    fun getByCategory(category: String): Flow<List<AudioClipEntity>>

    /** Naive LIKE match on the CSV `tags` column — sufficient for sprint 1. */
    @Query("SELECT * FROM audio_clips WHERE tags LIKE '%' || :tag || '%' ORDER BY title ASC")
    fun searchByTag(tag: String): Flow<List<AudioClipEntity>>

    @Query("SELECT * FROM audio_clips WHERE title LIKE '%' || :keyword || '%' ORDER BY title ASC")
    fun searchByTitle(keyword: String): Flow<List<AudioClipEntity>>

    @Query("SELECT * FROM audio_clips ORDER BY popularity_score DESC, id ASC LIMIT :limit")
    fun getPopular(limit: Int): Flow<List<AudioClipEntity>>

    @Query("DELETE FROM audio_clips WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** Sprint-3 FR-004: all clips missing an embedding vector — used for backfill on boot. */
    @Query("SELECT * FROM audio_clips WHERE embedding_vector IS NULL")
    suspend fun getClipsMissingEmbedding(): List<AudioClipEntity>

    /** Sprint-3 FR-004: set the serialized little-endian float32 embedding + timestamp. */
    @Query(
        "UPDATE audio_clips SET embedding_vector = :vector, popularity_updated_at = :now WHERE id = :id"
    )
    suspend fun updateEmbedding(id: Long, vector: ByteArray, now: Long)

    /**
     * Sprint 5 item 5.2 — set embedding + record which model produced it.
     * Used by [LibrarySeeder] after a model-version switch to re-embed
     * the catalog with the newly-active [TextEmbedder].
     */
    @Query(
        """
        UPDATE audio_clips
        SET embedding_vector = :vector,
            embedding_model_version = :modelVersion,
            popularity_updated_at = :now
        WHERE id = :id
        """,
    )
    suspend fun updateEmbeddingWithVersion(
        id: Long,
        vector: ByteArray,
        modelVersion: String,
        now: Long,
    )

    /**
     * Sprint 5 item 5.2 — rows whose embedding was produced by a different
     * model than the one currently active. The seeder re-embeds these on
     * the next library sync so the whole catalog shares one vector space.
     */
    @Query("SELECT * FROM audio_clips WHERE embedding_model_version != :currentVersion")
    suspend fun getClipsWithStaleEmbedding(currentVersion: String): List<AudioClipEntity>

    /** FR-014 Sprint 5 item 5.6 — total clips currently cached in the library. */
    @Query("SELECT COUNT(*) FROM audio_clips")
    fun observeCount(): Flow<Int>
}
