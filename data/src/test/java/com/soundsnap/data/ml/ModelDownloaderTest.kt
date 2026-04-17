package com.soundsnap.data.ml

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.MessageDigest

@OptIn(ExperimentalCoroutinesApi::class)
class ModelDownloaderTest {

    @get:Rule
    val tempDir = TemporaryFolder()

    private lateinit var server: MockWebServer
    private lateinit var context: Context
    private lateinit var filesDir: File

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        filesDir = tempDir.newFolder("files")
        context = mockk(relaxed = true)
        every { context.filesDir } returns filesDir
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    /** Build a ModelDownloader pointed at the mock server. */
    private fun downloader(): ModelDownloader = ModelDownloader(context, OkHttpClient())

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun manifest(
        tfliteBytes: ByteArray,
        tokenizerBytes: ByteArray,
        vocabBytes: ByteArray,
    ): String = buildString {
        appendLine("version=models-v1")
        appendLine("created_at=2026-04-17T00:00:00Z")
        appendLine("source_model=test")
        appendLine("license=Apache-2.0")
        appendLine("embedding_dim=512")
        appendLine("max_seq_len=128")
        appendLine("tokenizer_type=sentencepiece")
        appendLine("tflite_sha256=${sha256(tfliteBytes)}")
        appendLine("tokenizer_sha256=${sha256(tokenizerBytes)}")
        appendLine("vocab_sha256=${sha256(vocabBytes)}")
        appendLine("tflite_bytes=${tfliteBytes.size}")
        appendLine("tokenizer_bytes=${tokenizerBytes.size}")
        appendLine("vocab_bytes=${vocabBytes.size}")
    }

    @Test
    fun happyPath_downloadsAllArtifacts_verifiesHashes_andReachesReady() = runTest {
        val tflite = "TFLITE_MODEL_PLACEHOLDER".toByteArray()
        val tokenizer = "TOKENIZER_MODEL_PLACEHOLDER".toByteArray()
        val vocab = "[CLS]\n[SEP]\n[UNK]\nhello\nworld\n".toByteArray()

        server.enqueue(MockResponse().setResponseCode(200).setBody(manifest(tflite, tokenizer, vocab)))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(tflite)))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(tokenizer)))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(vocab)))

        val manifestUrl = server.url("/models-v1/manifest.txt").toString()
        val terminal = downloader().ensureModel(manifestUrl)

        assertTrue("expected Ready, got $terminal", terminal is ModelState.Ready)
        val ready = terminal as ModelState.Ready
        assertEquals("models-v1", ready.manifest.version)
        assertTrue(ready.modelFile.exists())
        assertTrue(ready.tokenizerFile.exists())
        assertTrue(ready.vocabFile.exists())
        assertEquals(tflite.size.toLong(), ready.modelFile.length())
    }

    @Test
    fun manifestHttp404_emitsNetworkError() = runTest {
        server.enqueue(MockResponse().setResponseCode(404))
        val terminal = downloader().ensureModel(server.url("/nope/manifest.txt").toString())
        assertTrue(terminal is ModelState.Error)
        val err = terminal as ModelState.Error
        assertEquals(ModelState.Error.Reason.NETWORK, err.reason)
    }

    @Test
    fun manifestMalformed_emitsManifestParseError() = runTest {
        server.enqueue(MockResponse().setResponseCode(200).setBody("this is not a manifest"))
        val terminal = downloader().ensureModel(server.url("/m/manifest.txt").toString())
        assertTrue(terminal is ModelState.Error)
        assertEquals(ModelState.Error.Reason.MANIFEST_PARSE, (terminal as ModelState.Error).reason)
    }

    @Test
    fun corruptTfliteBody_emitsHashMismatch_andDeletesFile() = runTest {
        val tflite = "real content".toByteArray()
        val tokenizer = "tokenizer".toByteArray()
        val vocab = "[CLS]\n".toByteArray()

        server.enqueue(MockResponse().setResponseCode(200).setBody(manifest(tflite, tokenizer, vocab)))
        // Serve the WRONG body for the tflite request — hash will mismatch.
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().writeUtf8("CORRUPTED")))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(tokenizer)))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(vocab)))

        val terminal = downloader().ensureModel(server.url("/m/manifest.txt").toString())
        assertTrue(terminal is ModelState.Error)
        val err = terminal as ModelState.Error
        assertEquals(ModelState.Error.Reason.HASH_MISMATCH, err.reason)

        // Bad file deleted.
        val modelFile = File(filesDir, "models/${ModelDownloader.MODEL_FILENAME}")
        assertTrue("corrupt file must be deleted", !modelFile.exists())
    }

    @Test
    fun secondEnsure_whenReady_returnsImmediatelyWithoutHttpCall() = runTest {
        val tflite = "m".toByteArray()
        val tokenizer = "t".toByteArray()
        val vocab = "v".toByteArray()

        // First call: serve full bundle.
        server.enqueue(MockResponse().setResponseCode(200).setBody(manifest(tflite, tokenizer, vocab)))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(tflite)))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(tokenizer)))
        server.enqueue(MockResponse().setResponseCode(200).setBody(okio.Buffer().write(vocab)))

        val d = downloader()
        val first = d.ensureModel(server.url("/m/manifest.txt").toString())
        assertTrue(first is ModelState.Ready)

        val requestsAfterFirst = server.requestCount

        // Second call — no more enqueued responses; if it hits the network it'll hang.
        val second = d.ensureModel(server.url("/m/manifest.txt").toString())
        assertTrue(second is ModelState.Ready)
        assertEquals(
            "second ensureModel must short-circuit without extra HTTP calls",
            requestsAfterFirst,
            server.requestCount,
        )
    }
}
