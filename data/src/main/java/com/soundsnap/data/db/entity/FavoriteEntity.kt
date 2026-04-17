package com.soundsnap.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for `favorites` (blueprint §7.1). Single-user app — no userId;
 * `audio_clip_id` is unique (a clip is favorited at most once).
 */
@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = AudioClipEntity::class,
            parentColumns = ["id"],
            childColumns = ["audio_clip_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["audio_clip_id"], unique = true),
        Index(value = ["added_at"], orders = [Index.Order.DESC]),
    ],
)
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "audio_clip_id")
    val audioClipId: Long,

    @ColumnInfo(name = "added_at")
    val addedAt: Long,

    @ColumnInfo(name = "user_notes")
    val userNotes: String?,

    @ColumnInfo(name = "playback_count", defaultValue = "0")
    val playbackCount: Int = 0,
)
