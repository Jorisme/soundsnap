package com.soundsnap.data.embedding

import android.content.Context
import com.soundsnap.domain.embedding.TokenizedInput
import com.soundsnap.domain.embedding.Tokenizer
import java.io.File
import java.io.FileNotFoundException

/**
 * Sprint 5 item 5.1 — WordPiece-style [Tokenizer] scaffolding.
 *
 * This is the minimal tokenizer that lets the rest of the TFLite
 * pipeline compile and run end-to-end. It loads a simple vocab file
 * from `assets/model/vocab.txt` (one token per line, line number = id)
 * and uses greedy longest-match WordPiece. [CLS] at position 0,
 * [SEP] at the last real-token position.
 *
 * Real distiluse-base-multilingual-cased-v2 uses **SentencePiece**,
 * not WordPiece — a proper SentencePiece port lands with Sprint 5
 * item 5.2 (the model-conversion item, where the `tokenizer.model`
 * binary is produced). Until then this skeleton serves two purposes:
 *   1. Unblocks [TFLiteTextEmbedder] scaffolding so it can be wired
 *      and tested against a placeholder model.
 *   2. Documents the contract concretely so the SentencePiece port
 *      only has to replace the `basicTokenize` + `pieceLookup` steps.
 *
 * Throws [FileNotFoundException] from [loadFromAssets] if the vocab
 * file is missing — Hilt catches this and falls back to
 * [HashBucketTextEmbedder] (see `EmbeddingModule`).
 */
class WordPieceTokenizer private constructor(
    private val vocab: Map<String, Int>,
    override val maxSequenceLength: Int,
    override val vocabVersion: String,
) : Tokenizer {

    private val clsId = vocab[CLS_TOKEN] ?: 0
    private val sepId = vocab[SEP_TOKEN] ?: 0
    private val padId = vocab[PAD_TOKEN] ?: 0
    private val unkId = vocab[UNK_TOKEN] ?: 0

    override fun encode(text: String): TokenizedInput {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return TokenizedInput.EMPTY

        val pieces = basicTokenize(trimmed).flatMap { pieceLookup(it) }
            // Leave room for [CLS] + [SEP] wrapping.
            .take(maxSequenceLength - 2)

        val tokenIds = IntArray(maxSequenceLength) { padId }
        val attentionMask = IntArray(maxSequenceLength) { 0 }

        tokenIds[0] = clsId
        attentionMask[0] = 1
        pieces.forEachIndexed { idx, id ->
            tokenIds[idx + 1] = id
            attentionMask[idx + 1] = 1
        }
        val sepIndex = pieces.size + 1
        tokenIds[sepIndex] = sepId
        attentionMask[sepIndex] = 1

        return TokenizedInput(
            tokenIds = tokenIds,
            attentionMask = attentionMask,
            actualLength = sepIndex + 1,
        )
    }

    /** Whitespace + Unicode letter/digit split. Lowercase output. */
    private fun basicTokenize(text: String): List<String> =
        WHITESPACE_OR_BOUNDARY.split(text.lowercase())
            .filter { it.isNotEmpty() }

    /**
     * Greedy longest-match WordPiece. Tokens after the first in a word
     * are prefixed `##`, matching BERT multilingual convention. Returns
     * the ID list; unknown sub-pieces collapse into a single [UNK].
     */
    private fun pieceLookup(word: String): List<Int> {
        if (word in vocab) return listOf(vocab.getValue(word))

        val result = mutableListOf<Int>()
        var start = 0
        while (start < word.length) {
            var end = word.length
            var matched: Int? = null
            while (end > start) {
                val sub = (if (start == 0) "" else "##") + word.substring(start, end)
                val id = vocab[sub]
                if (id != null) {
                    matched = id
                    break
                }
                end--
            }
            if (matched == null) {
                // Whole word unrepresentable — emit a single [UNK].
                return listOf(unkId)
            }
            result += matched
            start = end
        }
        return result
    }

    companion object {
        private const val CLS_TOKEN = "[CLS]"
        private const val SEP_TOKEN = "[SEP]"
        private const val PAD_TOKEN = "[PAD]"
        private const val UNK_TOKEN = "[UNK]"

        /** Default max sequence length for distiluse-style sentence embedders. */
        const val DEFAULT_MAX_SEQ_LEN: Int = 128

        // Unicode-aware boundary: split on anything that isn't a letter/digit.
        private val WHITESPACE_OR_BOUNDARY = Regex("[^\\p{L}\\p{Nd}]+")

        /**
         * Load `assets/model/vocab.txt` (one token per line, 0-indexed).
         * Throws [FileNotFoundException] if the asset is absent — callers
         * are expected to catch and fall back.
         */
        fun loadFromAssets(
            context: Context,
            assetPath: String = "model/vocab.txt",
            maxSequenceLength: Int = DEFAULT_MAX_SEQ_LEN,
            vocabVersion: String = "wordpiece-placeholder-v1",
        ): WordPieceTokenizer {
            val vocab = mutableMapOf<String, Int>()
            context.assets.open(assetPath).bufferedReader().useLines { lines ->
                lines.forEachIndexed { index, line ->
                    val token = line.trim()
                    if (token.isNotEmpty()) vocab[token] = index
                }
            }
            require(vocab.isNotEmpty()) { "vocab.txt at $assetPath is empty" }
            return WordPieceTokenizer(
                vocab = vocab,
                maxSequenceLength = maxSequenceLength,
                vocabVersion = vocabVersion,
            )
        }

        /**
         * Sprint 5 item 5.2 — load the vocab file the `ModelDownloader`
         * placed under `filesDir/models/`. Throws if the file is missing
         * or empty so the caller falls back cleanly.
         */
        fun loadFromFile(
            vocabFile: File,
            maxSequenceLength: Int = DEFAULT_MAX_SEQ_LEN,
            vocabVersion: String = "distiluse-multilingual-v2-vocab",
        ): WordPieceTokenizer {
            if (!vocabFile.exists()) throw FileNotFoundException(vocabFile.absolutePath)
            val vocab = mutableMapOf<String, Int>()
            vocabFile.bufferedReader().useLines { lines ->
                lines.forEachIndexed { index, line ->
                    val token = line.trim()
                    if (token.isNotEmpty()) vocab[token] = index
                }
            }
            require(vocab.isNotEmpty()) { "vocab.txt at ${vocabFile.absolutePath} is empty" }
            return WordPieceTokenizer(
                vocab = vocab,
                maxSequenceLength = maxSequenceLength,
                vocabVersion = vocabVersion,
            )
        }
    }
}
