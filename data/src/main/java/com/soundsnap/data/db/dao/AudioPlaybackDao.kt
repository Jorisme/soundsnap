package com.soundsnap.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.soundsnap.data.db.entity.AudioPlaybackEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the `audio_playbacks` table (blueprint §7.2).
 */
@Dao
interface AudioPlaybackDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playback: AudioPlaybackEntity): Long

    @Query("SELECT * FROM audio_playbacks WHERE session_id = :sessionId ORDER BY played_at ASC")
    fun getForSession(sessionId: Long): Flow<List<AudioPlaybackEntity>>

    @Query("SELECT * FROM audio_playbacks ORDER BY played_at DESC LIMIT :limit")
    fun recent(limit: Int): Flow<List<AudioPlaybackEntity>>
}
