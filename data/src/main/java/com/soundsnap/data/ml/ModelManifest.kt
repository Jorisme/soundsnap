package com.soundsnap.data.ml

/**
 * Plain-text manifest for a downloaded TFLite model bundle.
 *
 * Schema (one `key=value` per line, produced by `scripts/convert_embedder.py`):
 *
 *   version=models-v1
 *   created_at=2026-04-17T14:00:00Z
 *   source_model=sentence-transformers/distiluse-base-multilingual-cased-v2
 *   license=Apache-2.0
 *   embedding_dim=512
 *   max_seq_len=128
 *   tokenizer_type=sentencepiece
 *   tflite_sha256=<64-hex>
 *   tokenizer_sha256=<64-hex>
 *   vocab_sha256=<64-hex>
 *   tflite_bytes=<int>
 *   tokenizer_bytes=<int>
 *   vocab_bytes=<int>
 *
 * Deliberately plain-text (no JSON) so [parse] has zero parser deps and
 * is trivially inspectable from the GitHub Release body.
 */
data class ModelManifest(
    val version: String,
    val createdAt: String,
    val sourceModel: String,
    val license: String,
    val embeddingDim: Int,
    val maxSeqLen: Int,
    val tokenizerType: String,
    val tfliteSha256: String,
    val tokenizerSha256: String,
    val vocabSha256: String,
    val tfliteBytes: Long,
    val tokenizerBytes: Long,
    val vocabBytes: Long,
) {
    companion object {

        /**
         * Parse the plain-text manifest format. Returns failure on missing
         * required keys, malformed integers, or non-hex SHA-256 values.
         *
         * Unknown keys are silently ignored — forward-compatible with
         * future script versions that add fields.
         */
        fun parse(text: String): Result<ModelManifest> = runCatching {
            val map = text.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("#") }
                .mapNotNull {
                    val idx = it.indexOf('=')
                    if (idx <= 0) null else it.substring(0, idx).trim() to it.substring(idx + 1).trim()
                }
                .toMap()

            ModelManifest(
                version = map.req("version"),
                createdAt = map.req("created_at"),
                sourceModel = map.req("source_model"),
                license = map.req("license"),
                embeddingDim = map.req("embedding_dim").toInt(),
                maxSeqLen = map.req("max_seq_len").toInt(),
                tokenizerType = map.req("tokenizer_type"),
                tfliteSha256 = map.req("tflite_sha256").validateHex(64),
                tokenizerSha256 = map.req("tokenizer_sha256").validateHex(64),
                vocabSha256 = map.req("vocab_sha256").validateHex(64),
                tfliteBytes = map.req("tflite_bytes").toLong(),
                tokenizerBytes = map.req("tokenizer_bytes").toLong(),
                vocabBytes = map.req("vocab_bytes").toLong(),
            )
        }

        private fun Map<String, String>.req(key: String): String =
            get(key) ?: error("manifest missing required key: $key")

        private fun String.validateHex(expectedLength: Int): String {
            require(length == expectedLength) {
                "expected $expectedLength hex chars, got ${length} in '$this'"
            }
            require(all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                "expected hex string, got '$this'"
            }
            return lowercase()
        }
    }
}
