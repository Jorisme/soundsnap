package com.soundsnap.domain.embedding

/**
 * FR-004 sub-contract: text → model-ready token IDs + attention mask.
 *
 * Sprint 5 scaffolding (item 5.1) adds this interface so a future
 * SentencePiece implementation can slot into [TFLiteTextEmbedder]
 * without changing the embedder itself. The production implementation
 * arrives with Sprint 5 item 5.2 once the real
 * distiluse-base-multilingual-cased-v2 vocab + tokenizer.model ship.
 *
 * Until then, implementations may return [TokenizedInput.EMPTY] to
 * signal "cannot tokenize" — the embedder then falls back to a
 * zero-vector (which the ranking engine handles as "no semantic signal").
 */
interface Tokenizer {

    /** Maximum sequence length the backing model accepts. */
    val maxSequenceLength: Int

    /** Opaque vocabulary identifier; persisted alongside embedding vectors. */
    val vocabVersion: String

    /**
     * Encode [text] into fixed-length token IDs + attention mask.
     *
     *   - Must be deterministic for a given input + vocabVersion.
     *   - Must pad / truncate to [maxSequenceLength].
     *   - Must be safe on empty / whitespace-only input — return
     *     [TokenizedInput.EMPTY] in that case.
     */
    fun encode(text: String): TokenizedInput
}

/**
 * Result of tokenization. `tokenIds` and `attentionMask` always have
 * length == [Tokenizer.maxSequenceLength]. `actualLength` reports how
 * many leading positions are real tokens (the rest are padding).
 */
data class TokenizedInput(
    val tokenIds: IntArray,
    val attentionMask: IntArray,
    val actualLength: Int,
) {
    companion object {
        /** Sentinel used when tokenization is unavailable (no vocab bundled). */
        val EMPTY: TokenizedInput = TokenizedInput(
            tokenIds = IntArray(0),
            attentionMask = IntArray(0),
            actualLength = 0,
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TokenizedInput) return false
        return tokenIds.contentEquals(other.tokenIds) &&
            attentionMask.contentEquals(other.attentionMask) &&
            actualLength == other.actualLength
    }

    override fun hashCode(): Int {
        var result = tokenIds.contentHashCode()
        result = 31 * result + attentionMask.contentHashCode()
        result = 31 * result + actualLength
        return result
    }
}
