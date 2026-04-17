package com.soundsnap.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.soundsnap.data.db.entity.RecordingSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for the `recording_sessions` table (blueprint §7.2).
 */
@Dao
interface RecordingSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: RecordingSessionEntity): Long

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(session: RecordingSessionEntity)

    @Query("SELECT * FROM recording_sessions WHERE id = :id")
    suspend fun getById(id: Long): RecordingSessionEntity?

    @Query("SELECT * FROM recording_sessions ORDER BY start_time DESC")
    fun getAll(): Flow<List<RecordingSessionEntity>>

    @Query("SELECT * FROM recording_sessions WHERE start_time BETWEEN :start AND :end ORDER BY start_time DESC")
    fun getInDateRange(start: Long, end: Long): Flow<List<RecordingSessionEntity>>

    @Query("DELETE FROM recording_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE recording_sessions SET transcript = :transcript WHERE id = :id")
    suspend fun updateTranscript(id: Long, transcript: String)

    @Query("UPDATE recording_sessions SET end_time = :endTime, duration_ms = :durationMs WHERE id = :id")
    suspend fun finalize(id: Long, endTime: Long, durationMs: Long)

    @Query("UPDATE recording_sessions SET transcript_segments = :segmentsJson WHERE id = :id")
    suspend fun updateTranscriptSegments(id: Long, segmentsJson: String)

    /** FR-014 Sprint 5 item 5.6 — total recorded-session rows. */
    @Query("SELECT COUNT(*) FROM recording_sessions")
    fun observeCount(): Flow<Int>

    /**
     * FR-014 Sprint 5 item 5.6 — total bytes used by transcript + segmented
     * transcript storage. Matches what "Your data" shows the user; computed
     * server-side so the UI doesn't pull full rows.
     */
    @Query(
        """
        SELECT COALESCE(SUM(
            LENGTH(COALESCE(transcript, '')) +
            LENGTH(COALESCE(transcript_segments, ''))
        ), 0)
        FROM recording_sessions
        """,
    )
    fun observeTranscriptBytes(): Flow<Long>

    /**
     * FR-014 Sprint 5 item 5.6 — "Clear transcripts" action. Removes all
     * recording sessions; the `suggestions` rows that reference them are
     * cascaded via the entity's foreign-key constraint.
     */
    @Query("DELETE FROM recording_sessions")
    suspend fun deleteAll()
}
