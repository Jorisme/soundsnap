package com.soundsnap.feature.recording.di

import com.soundsnap.feature.recording.AutoStopConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * FR-009 Sprint 5 item 5.3b — provides the default auto-stop timing
 * (27-min warning, 30-min prompt, 1-min grace, 10-min extension) to
 * `HomeScreenViewModel`. Tests bypass this by constructing the VM
 * directly with their own [AutoStopConfig].
 *
 * A future item 5.4 that wires `FR-011 Settings` auto-stop minutes
 * into behaviour would replace this `@Provides` with one that reads
 * from `SettingsRepository`.
 */
@Module
@InstallIn(SingletonComponent::class)
object AutoStopModule {

    @Provides
    @Singleton
    fun provideAutoStopConfig(): AutoStopConfig = AutoStopConfig()
}
