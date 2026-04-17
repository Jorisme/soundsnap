package com.soundsnap.domain.embedding

/**
 * FR-004: Pure-function text → dense-vector embedder.
 *
 * Sprint-3 scope ships a deterministic hash-bucket placeholder
 * (`HashBucketTextEmbedder`) as a STOPGAP while the real on-device
 * distiluse-base-multilingual-cased-v2 TFLite model is integrated in
 * Sprint 4. All callers MUST treat the output as opaque floats — the
 * distance metric is well-defined (cosine) even when the underlying
 * projection changes.
 *
 * [dimension] is stable across a given [modelVersion]; bumping the model
 * invalidates all previously persisted vectors (callers re-compute).
 */
interface TextEmbedder {
    /** Output vector length. 384 for the Sprint-3 hash-bucket placeholder. */
    val dimension: Int

    /** Opaque id written alongside the vector so a migration can invalidate old rows. */
    val modelVersion: String

    /**
     * Returns an L2-normalized [dimension]-float array. Implementations must be:
     *   - deterministic for a given input,
     *   - safe for empty / whitespace input (returns a zero vector),
     *   - thread-safe (callable from many coroutines in parallel).
     */
    fun embed(text: String): FloatArray
}
