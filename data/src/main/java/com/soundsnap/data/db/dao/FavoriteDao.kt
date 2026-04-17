package com.soundsnap.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.soundsnap.data.db.entity.AudioClipEntity
import com.soundsnap.data.db.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the `favorites` table (blueprint §7.2). Single-user app — no `userId`.
 */
@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity): Long

    @Query("DELETE FROM favorites WHERE audio_clip_id = :audioClipId")
    suspend fun removeFavorite(audioClipId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE audio_clip_id = :audioClipId)")
    suspend fun isFavorited(audioClipId: Long): Boolean

    @Query("SELECT * FROM favorites ORDER BY added_at DESC")
    fun getAll(): Flow<List<FavoriteEntity>>

    @Query(
        """
        SELECT ac.* FROM audio_clips ac
        INNER JOIN favorites f ON ac.id = f.audio_clip_id
        ORDER BY f.added_at DESC
        """,
    )
    fun observeFavoriteClips(): Flow<List<AudioClipEntity>>

    /** FR-014 Sprint 5 item 5.6 — total favorited clips. */
    @Query("SELECT COUNT(*) FROM favorites")
    fun observeCount(): Flow<Int>
}
