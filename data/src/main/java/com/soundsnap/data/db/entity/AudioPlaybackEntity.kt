package com.soundsnap.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for `audio_playbacks` (blueprint §7.1). `session_id` is nullable
 * because playback can occur outside an active recording session.
 */
@Entity(
    tableName = "audio_playbacks",
    foreignKeys = [
        ForeignKey(
            entity = AudioClipEntity::class,
            parentColumns = ["id"],
            childColumns = ["audio_clip_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = RecordingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["audio_clip_id"]),
        Index(value = ["session_id"]),
        Index(value = ["played_at"], orders = [Index.Order.DESC]),
        Index(value = ["user_rating"]),
    ],
)
data class AudioPlaybackEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "audio_clip_id")
    val audioClipId: Long,

    @ColumnInfo(name = "session_id")
    val sessionId: Long?,

    @ColumnInfo(name = "played_at")
    val playedAt: Long,

    @ColumnInfo(name = "duration_played_ms")
    val durationPlayedMs: Int,

    @ColumnInfo(name = "was_completed", defaultValue = "0")
    val wasCompleted: Boolean,

    @ColumnInfo(name = "user_rating", defaultValue = "0")
    val userRating: Int = 0,

    @ColumnInfo(name = "playback_source")
    val playbackSource: String,
)
