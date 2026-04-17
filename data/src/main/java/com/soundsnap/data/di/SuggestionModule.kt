package com.soundsnap.data.di

import com.soundsnap.data.suggestion.DefaultSuggestionEngine
import com.soundsnap.data.suggestion.SuggestionEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Sprint-3 binding for the FR-004 [SuggestionEngine].
 *
 * [DefaultSuggestionEngine] takes the Room clip table, the active
 * [com.soundsnap.domain.embedding.TextEmbedder], and produces
 * weighted ranked suggestions. Future sprints may swap in an
 * FTS+ANN variant behind the same interface.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class SuggestionModule {

    @Binds
    @Singleton
    abstract fun bindSuggestionEngine(
        impl: DefaultSuggestionEngine,
    ): SuggestionEngine
}
