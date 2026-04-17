package com.soundsnap.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for `recording_sessions` (blueprint §7.1).
 * Single-user app — no userId column.
 */
@Entity(
    tableName = "recording_sessions",
    indices = [
        Index(value = ["start_time"], orders = [Index.Order.DESC]),
        Index(value = ["language"]),
        Index(value = ["suggestion_count"]),
    ],
)
data class RecordingSessionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "start_time")
    val startTime: Long,

    @ColumnInfo(name = "end_time")
    val endTime: Long?,

    @ColumnInfo(name = "duration_ms", defaultValue = "0")
    val durationMs: Long = 0L,

    @ColumnInfo(name = "transcript")
    val transcript: String?,

    @ColumnInfo(name = "transcript_segments")
    val transcriptSegments: String?,

    @ColumnInfo(name = "suggestion_count", defaultValue = "0")
    val suggestionCount: Int = 0,

    @ColumnInfo(name = "playback_count", defaultValue = "0")
    val playbackCount: Int = 0,

    @ColumnInfo(name = "notes")
    val notes: String?,

    @ColumnInfo(name = "language")
    val language: String,

    @ColumnInfo(name = "mic_sensitivity")
    val micSensitivity: String,

    @ColumnInfo(name = "exported", defaultValue = "0")
    val exported: Boolean = false,
)
