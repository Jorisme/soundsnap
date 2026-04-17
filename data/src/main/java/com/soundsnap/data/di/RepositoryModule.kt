package com.soundsnap.data.di

import com.soundsnap.data.repository.AudioPlaybackRepositoryImpl
import com.soundsnap.data.repository.AudioRepositoryImpl
import com.soundsnap.data.repository.FavoriteRepositoryImpl
import com.soundsnap.data.repository.PrivacyRepositoryImpl
import com.soundsnap.data.repository.RecordingRepositoryImpl
import com.soundsnap.data.repository.SettingsRepositoryImpl
import com.soundsnap.data.repository.SuggestionRepositoryImpl
import com.soundsnap.domain.repository.AudioPlaybackRepository
import com.soundsnap.domain.repository.AudioRepository
import com.soundsnap.domain.repository.FavoriteRepository
import com.soundsnap.domain.repository.PrivacyRepository
import com.soundsnap.domain.repository.RecordingRepository
import com.soundsnap.domain.repository.SettingsRepository
import com.soundsnap.domain.repository.SuggestionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAudioRepository(impl: AudioRepositoryImpl): AudioRepository

    @Binds
    @Singleton
    abstract fun bindRecordingRepository(impl: RecordingRepositoryImpl): RecordingRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository

    @Binds
    @Singleton
    abstract fun bindSuggestionRepository(impl: SuggestionRepositoryImpl): SuggestionRepository

    @Binds
    @Singleton
    abstract fun bindAudioPlaybackRepository(impl: AudioPlaybackRepositoryImpl): AudioPlaybackRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindPrivacyRepository(impl: PrivacyRepositoryImpl): PrivacyRepository
}
