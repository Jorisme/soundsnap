package com.soundsnap.data.di

import com.soundsnap.data.embedding.HashBucketTextEmbedder
import com.soundsnap.domain.embedding.TextEmbedder
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Sprint-3 binding for the text-embedder. The current implementation
 * [HashBucketTextEmbedder] is a STOPGAP (see its KDoc). Sprint 4 swaps
 * this binding for a real TFLite-backed `DistiluseTextEmbedder` without
 * touching callers.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class EmbeddingModule {

    @Binds
    @Singleton
    abstract fun bindTextEmbedder(
        impl: HashBucketTextEmbedder,
    ): TextEmbedder
}
