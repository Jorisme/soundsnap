package com.soundsnap.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for `suggestions` (blueprint §7.1). Cascade-deletes when the
 * owning recording session is deleted.
 */
@Entity(
    tableName = "suggestions",
    foreignKeys = [
        ForeignKey(
            entity = RecordingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = AudioClipEntity::class,
            parentColumns = ["id"],
            childColumns = ["audio_clip_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["session_id"]),
        Index(value = ["audio_clip_id"]),
        Index(value = ["suggested_at"], orders = [Index.Order.DESC]),
        Index(value = ["match_score"], orders = [Index.Order.DESC]),
    ],
)
data class SuggestionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "session_id")
    val sessionId: Long,

    @ColumnInfo(name = "audio_clip_id")
    val audioClipId: Long,

    @ColumnInfo(name = "rank")
    val rank: Int,

    @ColumnInfo(name = "suggested_at")
    val suggestedAt: Long,

    @ColumnInfo(name = "match_score")
    val matchScore: Float,

    @ColumnInfo(name = "match_method")
    val matchMethod: String,

    @ColumnInfo(name = "was_played", defaultValue = "0")
    val wasPlayed: Boolean = false,

    @ColumnInfo(name = "dismissal_reason")
    val dismissalReason: String?,
)
