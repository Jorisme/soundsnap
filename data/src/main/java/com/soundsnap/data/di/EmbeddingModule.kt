package com.soundsnap.data.di

import android.content.Context
import android.util.Log
import com.soundsnap.data.embedding.HashBucketTextEmbedder
import com.soundsnap.data.embedding.TFLiteTextEmbedder
import com.soundsnap.data.embedding.WordPieceTokenizer
import com.soundsnap.data.ml.ModelDownloader
import com.soundsnap.domain.embedding.TextEmbedder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

/**
 * Sprint 5 items 5.1 + 5.2 — feature-flagged binding for [TextEmbedder].
 *
 * Resolution order on app start:
 *   1. **Downloaded TFLite** — `filesDir/models/embedder-int8.tflite` +
 *      `filesDir/models/vocab.txt` produced by [ModelDownloader]. Takes
 *      priority because the downloaded bundle is the production model.
 *   2. **Bundled asset TFLite** — `assets/model/embedder.tflite` +
 *      `assets/model/vocab.txt`. Kept so a release-flavor build can ship a
 *      pre-bundled model without first-launch download.
 *   3. **HashBucket stopgap** — lexical hash embedder. Zero-regression
 *      fallback matching Sprint-4 behavior.
 *
 * The downloader writes to `filesDir/models/` via `ensureModel()`; after
 * a successful download the app needs to be restarted for Hilt to re-resolve
 * this binding with the new files. A seamless hot-swap requires a
 * delegating `TextEmbedder` wrapper; deferred to a later sprint.
 */
@Module
@InstallIn(SingletonComponent::class)
object EmbeddingModule {

    private const val TAG = "EmbeddingModule"

    @Provides
    @Singleton
    fun provideTextEmbedder(
        @ApplicationContext context: Context,
        hashBucket: HashBucketTextEmbedder,
    ): TextEmbedder {
        // 1. Prefer the downloaded model, if present and intact on disk.
        val modelsDir = File(context.filesDir, "models")
        val downloadedModel = File(modelsDir, ModelDownloader.MODEL_FILENAME)
        val downloadedVocab = File(modelsDir, ModelDownloader.VOCAB_FILENAME)
        if (downloadedModel.exists() && downloadedVocab.exists()) {
            val buffer = TFLiteTextEmbedder.loadFile(downloadedModel)
            val tokenizer = runCatching { WordPieceTokenizer.loadFromFile(downloadedVocab) }
                .onFailure { t ->
                    Log.w(TAG, "Downloaded vocab unreadable (${t.message}); falling back to assets.")
                }
                .getOrNull()
            if (buffer != null && tokenizer != null) {
                return runCatching {
                    TFLiteTextEmbedder(
                        modelBuffer = buffer,
                        tokenizer = tokenizer,
                        modelVersion = "distiluse-multilingual-v2-int8",
                    )
                }.onFailure { t ->
                    Log.w(TAG, "Downloaded TFLite embedder failed: ${t.message}; falling back.", t)
                }.getOrElse { /* fall through */ null } ?: fallbackChain(context, hashBucket)
            }
        }

        // 2. Fallback chain: bundled asset → HashBucket stopgap.
        return fallbackChain(context, hashBucket)
    }

    private fun fallbackChain(
        context: Context,
        hashBucket: HashBucketTextEmbedder,
    ): TextEmbedder {
        val modelBuffer = TFLiteTextEmbedder.loadAsset(context) ?: run {
            Log.i(TAG, "TFLite model asset missing — using HashBucketTextEmbedder stopgap.")
            return hashBucket
        }

        val tokenizer = runCatching { WordPieceTokenizer.loadFromAssets(context) }
            .onFailure { t ->
                Log.i(TAG, "Tokenizer vocab missing (${t.message}) — using HashBucketTextEmbedder stopgap.")
            }
            .getOrElse { return hashBucket }

        return runCatching {
            TFLiteTextEmbedder(
                modelBuffer = modelBuffer,
                tokenizer = tokenizer,
                modelVersion = "distiluse-multilingual-v2-int8",
            )
        }.onFailure { t ->
            Log.w(TAG, "TFLite embedder construction failed: ${t.message}. Falling back.", t)
        }.getOrElse { hashBucket }
    }
}
