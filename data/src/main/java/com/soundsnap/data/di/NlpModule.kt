package com.soundsnap.data.di

import com.soundsnap.data.nlp.HeuristicContextAnalyzer
import com.soundsnap.data.stt.AndroidSpeechRecognitionDataSource
import com.soundsnap.data.stt.SpeechRecognitionDataSource
import com.soundsnap.domain.analysis.ContextAnalyzer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Sprint-2 bindings for NLP context analysis and speech recognition.
 *
 * Tests override these via `@TestInstallIn` (replacing the entire
 * [SingletonComponent] binding) when they need canned transcripts.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class NlpModule {

    @Binds
    @Singleton
    abstract fun bindContextAnalyzer(
        impl: HeuristicContextAnalyzer,
    ): ContextAnalyzer

    @Binds
    @Singleton
    abstract fun bindSpeechRecognitionDataSource(
        impl: AndroidSpeechRecognitionDataSource,
    ): SpeechRecognitionDataSource
}
