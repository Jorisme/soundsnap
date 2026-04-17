package com.soundsnap.data.di

import android.content.Context
import androidx.room.Room
import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.dao.AudioPlaybackDao
import com.soundsnap.data.db.dao.FavoriteDao
import com.soundsnap.data.db.dao.RecordingSessionDao
import com.soundsnap.data.db.dao.SuggestionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SoundSnapDatabase =
        Room.databaseBuilder(context, SoundSnapDatabase::class.java, SoundSnapDatabase.DATABASE_NAME)
            .addMigrations(SoundSnapDatabase.MIGRATION_1_2)
            // Kept as a safety net; proper migrations are registered above.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides fun provideAudioClipDao(db: SoundSnapDatabase): AudioClipDao = db.audioClipDao()

    @Provides fun provideRecordingSessionDao(db: SoundSnapDatabase): RecordingSessionDao =
        db.recordingSessionDao()

    @Provides fun provideFavoriteDao(db: SoundSnapDatabase): FavoriteDao = db.favoriteDao()

    @Provides fun provideSuggestionDao(db: SoundSnapDatabase): SuggestionDao = db.suggestionDao()

    @Provides fun provideAudioPlaybackDao(db: SoundSnapDatabase): AudioPlaybackDao =
        db.audioPlaybackDao()
}
