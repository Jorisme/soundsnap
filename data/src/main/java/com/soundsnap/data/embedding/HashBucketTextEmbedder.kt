package com.soundsnap.data.embedding

import com.soundsnap.domain.embedding.TextEmbedder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue
import kotlin.math.sqrt

/**
 * ⚠️ STOPGAP embedding implementation. Sprint 4 replaces this with the
 * on-device distiluse-base-multilingual-cased-v2 TFLite model.
 * Do NOT ship to production without replacement.
 *
 * Algorithm:
 *   1. Lowercase + tokenize on non-word characters (Unicode-aware via \p{L}\p{Nd}).
 *   2. For every token, hash with `String.hashCode()`, take `absoluteValue`,
 *      compute `bucket = hash % 384` and accumulate `1f` into the bucket.
 *   3. L2-normalize the accumulator so cosine similarity collapses to a dot
 *      product.
 *
 * Properties:
 *   - Deterministic: same input → same vector, always.
 *   - Fast: O(tokens) per `embed()`; negligible cost at typical transcript sizes.
 *   - Language-agnostic: pure string hashing.
 *   - Empty/whitespace input returns a zero vector (not NaN — callers must
 *     handle zero-vectors defensively in cosine similarity).
 *
 * Limitations (why Sprint 4 replaces it):
 *   - No notion of semantic proximity — "pizza" and "pasta" are orthogonal.
 *   - High-frequency English/Dutch words collide into the same buckets
 *     (e.g. 384 buckets for an unbounded vocabulary).
 *   - Cannot support the true FR-004 acceptance criteria "contextual
 *     recommendations by meaning"; it only supports tag-shaped lexical
 *     overlap, which is why [SuggestionEngine] weights it at 0.6 and
 *     still gives 0.4 to direct tag matching.
 */
@Singleton
class HashBucketTextEmbedder @Inject constructor() : TextEmbedder {

    override val dimension: Int = DIM
    override val modelVersion: String = VERSION

    override fun embed(text: String): FloatArray {
        val vec = FloatArray(DIM)
        val tokens = tokenize(text)
        if (tokens.isEmpty()) return vec
        for (token in tokens) {
            val bucket = (token.hashCode().absoluteValue) % DIM
            vec[bucket] += 1f
        }
        return l2Normalize(vec)
    }

    private fun tokenize(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        return text.lowercase()
            .split(TOKEN_SPLIT)
            .filter { it.isNotBlank() }
    }

    private fun l2Normalize(v: FloatArray): FloatArray {
        var sumSq = 0.0
        for (f in v) sumSq += (f * f).toDouble()
        if (sumSq == 0.0) return v
        val norm = sqrt(sumSq).toFloat()
        for (i in v.indices) v[i] = v[i] / norm
        return v
    }

    companion object {
        const val DIM: Int = 384
        const val VERSION: String = "hash-bucket-v1-placeholder"

        /**
         * Splits on anything that is not a Unicode letter or digit.
         * Empty strings between consecutive separators are filtered out by
         * the tokenizer.
         */
        private val TOKEN_SPLIT: Regex = Regex("[^\\p{L}\\p{Nd}]+")
    }
}

/**
 * Cosine similarity clipped to `[0, 1]`. Returns `0f` if either vector has
 * zero magnitude (the hash-bucket embedder produces zero vectors for empty
 * input; cosine against such a vector is defined as 0 here).
 *
 * Vectors MUST share the same length; the callers in [SuggestionEngine]
 * guard on this with an explicit dimension check before invoking.
 */
fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
    if (a.size != b.size || a.isEmpty()) return 0f
    var dot = 0.0
    var normA = 0.0
    var normB = 0.0
    for (i in a.indices) {
        dot += (a[i] * b[i]).toDouble()
        normA += (a[i] * a[i]).toDouble()
        normB += (b[i] * b[i]).toDouble()
    }
    if (normA == 0.0 || normB == 0.0) return 0f
    val cos = dot / (sqrt(normA) * sqrt(normB))
    return cos.toFloat().coerceIn(0f, 1f)
}
