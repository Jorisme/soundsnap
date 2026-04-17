package com.soundsnap.data.di

import com.soundsnap.data.audio.ExoPlayerAudioPlayer
import com.soundsnap.domain.audio.AudioPlayer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * FR-006: bind the [AudioPlayer] contract to the Media3-backed
 * [ExoPlayerAudioPlayer]. Single instance per-process so progress and
 * state stay consistent across the HomeScreen ViewModel lifetime.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AudioModule {

    @Binds
    @Singleton
    abstract fun bindAudioPlayer(impl: ExoPlayerAudioPlayer): AudioPlayer
}
