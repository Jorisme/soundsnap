package com.soundsnap.feature.recording.di

import com.soundsnap.feature.recording.DebugTranscriptBus
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DebugTranscriptEvents

/**
 * Exposes [DebugTranscriptBus.events] as an injectable [Flow] so
 * `HomeScreenViewModel` can be unit-tested with an [emptyFlow] that
 * completes immediately. The real bus is a hot `SharedFlow` that never
 * completes, which is fine for production (cancelled by `viewModelScope`)
 * but causes `runTest` to hang — see Sprint 4 blocker #1.
 */
@Module
@InstallIn(SingletonComponent::class)
object DebugTranscriptModule {

    @Provides
    @Singleton
    @DebugTranscriptEvents
    fun provideDebugTranscriptEvents(): Flow<String> = DebugTranscriptBus.events
}
