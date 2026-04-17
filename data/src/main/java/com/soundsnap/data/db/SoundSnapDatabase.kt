package com.soundsnap.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.dao.AudioPlaybackDao
import com.soundsnap.data.db.dao.FavoriteDao
import com.soundsnap.data.db.dao.RecordingSessionDao
import com.soundsnap.data.db.dao.SuggestionDao
import com.soundsnap.data.db.entity.AudioClipEntity
import com.soundsnap.data.db.entity.AudioPlaybackEntity
import com.soundsnap.data.db.entity.FavoriteEntity
import com.soundsnap.data.db.entity.RecordingSessionEntity
import com.soundsnap.data.db.entity.SuggestionEntity

@Database(
    entities = [
        AudioClipEntity::class,
        RecordingSessionEntity::class,
        FavoriteEntity::class,
        SuggestionEntity::class,
        AudioPlaybackEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class SoundSnapDatabase : RoomDatabase() {
    abstract fun audioClipDao(): AudioClipDao
    abstract fun recordingSessionDao(): RecordingSessionDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun suggestionDao(): SuggestionDao
    abstract fun audioPlaybackDao(): AudioPlaybackDao

    companion object {
        const val DATABASE_NAME = "soundsnap.db"
    }
}
