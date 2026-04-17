package com.soundsnap.data.ml

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelManifestTest {

    @Test
    fun parse_validManifest_returnsAllFields() {
        val text = """
            version=models-v1
            created_at=2026-04-17T14:00:00Z
            source_model=sentence-transformers/distiluse-base-multilingual-cased-v2
            license=Apache-2.0
            embedding_dim=512
            max_seq_len=128
            tokenizer_type=sentencepiece
            tflite_sha256=${"a".repeat(64)}
            tokenizer_sha256=${"b".repeat(64)}
            vocab_sha256=${"c".repeat(64)}
            tflite_bytes=134217728
            tokenizer_bytes=5242880
            vocab_bytes=524288
        """.trimIndent()

        val manifest = ModelManifest.parse(text).getOrThrow()

        assertEquals("models-v1", manifest.version)
        assertEquals("Apache-2.0", manifest.license)
        assertEquals(512, manifest.embeddingDim)
        assertEquals(128, manifest.maxSeqLen)
        assertEquals("a".repeat(64), manifest.tfliteSha256)
        assertEquals(134_217_728L, manifest.tfliteBytes)
    }

    @Test
    fun parse_ignoresBlankLinesAndComments() {
        val text = """
            # a leading comment
            version=models-v1

            created_at=2026-04-17T00:00:00Z
            # another comment
            source_model=x
            license=Apache-2.0
            embedding_dim=512
            max_seq_len=128
            tokenizer_type=sentencepiece
            tflite_sha256=${"0".repeat(64)}
            tokenizer_sha256=${"1".repeat(64)}
            vocab_sha256=${"2".repeat(64)}
            tflite_bytes=1
            tokenizer_bytes=1
            vocab_bytes=1
        """.trimIndent()

        val result = ModelManifest.parse(text)
        assertTrue(result.isSuccess)
    }

    @Test
    fun parse_missingRequiredKey_returnsFailure() {
        val text = "version=models-v1\ncreated_at=now"
        val result = ModelManifest.parse(text)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()!!.message!!.contains("missing required key"))
    }

    @Test
    fun parse_nonHexSha256_returnsFailure() {
        val text = """
            version=v
            created_at=now
            source_model=x
            license=Apache-2.0
            embedding_dim=512
            max_seq_len=128
            tokenizer_type=sentencepiece
            tflite_sha256=notavalidhashatall${"z".repeat(46)}
            tokenizer_sha256=${"b".repeat(64)}
            vocab_sha256=${"c".repeat(64)}
            tflite_bytes=1
            tokenizer_bytes=1
            vocab_bytes=1
        """.trimIndent()
        val result = ModelManifest.parse(text)
        assertTrue("must reject non-hex sha256", result.isFailure)
    }

    @Test
    fun parse_wrongLengthSha256_returnsFailure() {
        val text = """
            version=v
            created_at=now
            source_model=x
            license=Apache-2.0
            embedding_dim=512
            max_seq_len=128
            tokenizer_type=sentencepiece
            tflite_sha256=abc
            tokenizer_sha256=${"b".repeat(64)}
            vocab_sha256=${"c".repeat(64)}
            tflite_bytes=1
            tokenizer_bytes=1
            vocab_bytes=1
        """.trimIndent()
        val result = ModelManifest.parse(text)
        assertTrue("must reject short hash", result.isFailure)
    }

    @Test
    fun parse_nonNumericDim_returnsFailure() {
        val text = """
            version=v
            created_at=now
            source_model=x
            license=Apache-2.0
            embedding_dim=five
            max_seq_len=128
            tokenizer_type=sentencepiece
            tflite_sha256=${"a".repeat(64)}
            tokenizer_sha256=${"b".repeat(64)}
            vocab_sha256=${"c".repeat(64)}
            tflite_bytes=1
            tokenizer_bytes=1
            vocab_bytes=1
        """.trimIndent()
        val result = ModelManifest.parse(text)
        assertTrue(result.isFailure)
    }

    @Test
    fun parse_unknownKeys_areIgnored() {
        val text = """
            version=models-v1
            created_at=now
            source_model=x
            license=Apache-2.0
            embedding_dim=512
            max_seq_len=128
            tokenizer_type=sentencepiece
            tflite_sha256=${"a".repeat(64)}
            tokenizer_sha256=${"b".repeat(64)}
            vocab_sha256=${"c".repeat(64)}
            tflite_bytes=1
            tokenizer_bytes=1
            vocab_bytes=1
            future_key=surprise_value
        """.trimIndent()
        val result = ModelManifest.parse(text)
        assertTrue("forward-compat — unknown keys must not fail", result.isSuccess)
    }
}
