package com.soundsnap.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.soundsnap.data.db.entity.SuggestionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the `suggestions` table (blueprint §7.2).
 */
@Dao
interface SuggestionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(suggestion: SuggestionEntity): Long

    @Query("SELECT * FROM suggestions WHERE session_id = :sessionId ORDER BY rank ASC")
    fun getForSession(sessionId: Long): Flow<List<SuggestionEntity>>

    @Query("UPDATE suggestions SET was_played = 1 WHERE id = :id")
    suspend fun markPlayed(id: Long)

    @Query("UPDATE suggestions SET dismissal_reason = :reason WHERE id = :id")
    suspend fun dismiss(id: Long, reason: String)
}
