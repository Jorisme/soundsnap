package com.soundsnap.data.ml

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sprint 5 item 5.2 — first-launch TFLite model downloader.
 *
 * Flow (per [ensureModel] call):
 *   1. If [state] is already [ModelState.Ready], return it. Idempotent.
 *   2. Download `manifest.txt` from [manifestUrl] (or a [mirrorUrls]
 *      fallback on transport failure). Parse via [ModelManifest.parse].
 *   3. Skip files that already exist on disk with a matching hash.
 *   4. Download `embedder-int8.tflite`, `tokenizer.model`, `vocab.txt`
 *      to `filesDir/models/<name>.part`, streaming + emitting
 *      [ModelState.Downloading] with byte progress.
 *   5. [ModelState.Verifying] — compute SHA-256 on every downloaded file,
 *      compare to the manifest. Hash mismatch → delete the bad file
 *      and [ModelState.Error] with [ModelState.Error.Reason.HASH_MISMATCH].
 *   6. Atomic rename `.part` → final. Emit [ModelState.Ready].
 *
 * Thread model: network + disk I/O on Dispatchers.IO. [state] is safe
 * to collect from the main thread. [ensureModel] is guarded by a Mutex
 * so concurrent callers collapse to a single download.
 *
 * Not in scope this session (documented as Sprint 5 item 5.2 follow-up):
 *   - Resumable downloads via HTTP Range (right now a failed download
 *     discards any partial bytes).
 *   - Background WorkManager scheduling (right now the caller's scope
 *     holds the download alive).
 *   - LibrarySeeder re-embedding trigger on READY transition.
 */
@Singleton
class ModelDownloader @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val okHttpClient: OkHttpClient,
) {

    // File fields MUST be declared before `_state` — `_state`'s initializer
    // calls `initialStateFromDisk()` which reads them.
    private val modelsDir: File = File(appContext.filesDir, "models").apply { mkdirs() }
    private val modelFile: File = File(modelsDir, MODEL_FILENAME)
    private val tokenizerFile: File = File(modelsDir, TOKENIZER_FILENAME)
    private val vocabFile: File = File(modelsDir, VOCAB_FILENAME)
    private val manifestFile: File = File(modelsDir, MANIFEST_FILENAME)

    private val _state: MutableStateFlow<ModelState> = MutableStateFlow(initialStateFromDisk())
    val state: StateFlow<ModelState> = _state.asStateFlow()

    private val mutex = Mutex()

    /** @return the terminal [ModelState] reached during this call. */
    suspend fun ensureModel(
        manifestUrl: String,
        mirrorUrls: List<String> = emptyList(),
    ): ModelState = mutex.withLock {
        val current = _state.value
        if (current is ModelState.Ready) return@withLock current

        withContext(Dispatchers.IO) {
            val downloadResult = runCatching { runFlow(manifestUrl, mirrorUrls) }
            downloadResult.getOrElse { t ->
                val state = ModelState.Error(
                    reason = classifyError(t),
                    message = t.message ?: t.javaClass.simpleName,
                    cause = t,
                )
                _state.value = state
                state
            }
        }
    }

    private suspend fun runFlow(manifestUrl: String, mirrorUrls: List<String>): ModelState {
        // 1. manifest
        val manifestText = downloadText(manifestUrl, mirrorUrls)
            ?: return ModelState.Error(
                ModelState.Error.Reason.NETWORK,
                "could not reach any manifest URL",
            ).also { _state.value = it }
        manifestFile.writeText(manifestText)
        val manifest = ModelManifest.parse(manifestText).getOrElse {
            return ModelState.Error(
                ModelState.Error.Reason.MANIFEST_PARSE,
                "manifest parse failed: ${it.message}",
                it,
            ).also { s -> _state.value = s }
        }

        // 2. download each artifact (skip if already on disk with matching hash)
        val artifacts = listOf(
            Artifact(MODEL_FILENAME, modelFile, manifest.tfliteSha256, manifest.tfliteBytes, manifestUrl),
            Artifact(TOKENIZER_FILENAME, tokenizerFile, manifest.tokenizerSha256, manifest.tokenizerBytes, manifestUrl),
            Artifact(VOCAB_FILENAME, vocabFile, manifest.vocabSha256, manifest.vocabBytes, manifestUrl),
        )

        for (artifact in artifacts) {
            if (artifact.target.exists() && sha256(artifact.target) == artifact.expectedSha256) {
                continue // already installed and intact
            }
            downloadArtifact(artifact, mirrorUrls)
        }

        // 3. verify
        _state.value = ModelState.Verifying
        for (artifact in artifacts) {
            val actual = sha256(artifact.target)
            if (actual != artifact.expectedSha256) {
                artifact.target.delete()
                return ModelState.Error(
                    ModelState.Error.Reason.HASH_MISMATCH,
                    "hash mismatch for ${artifact.name}: expected ${artifact.expectedSha256}, got $actual",
                ).also { _state.value = it }
            }
        }

        // 4. Ready
        val ready = ModelState.Ready(
            manifest = manifest,
            modelFile = modelFile,
            tokenizerFile = tokenizerFile,
            vocabFile = vocabFile,
        )
        _state.value = ready
        return ready
    }

    /**
     * Downloads the artifact into a `.part` temp file, streams bytes into
     * the progress StateFlow, and atomically renames on success.
     */
    private fun downloadArtifact(artifact: Artifact, mirrorUrls: List<String>) {
        val tempFile = File(artifact.target.absolutePath + ".part")
        tempFile.delete()

        val urls = mutableListOf(siblingUrl(artifact.manifestUrl, artifact.name))
        urls += mirrorUrls.map { siblingUrl(it, artifact.name) }

        val contentLength = streamTo(urls, tempFile, artifact.expectedBytes)
        Log.i(TAG, "downloaded ${artifact.name}: $contentLength bytes")

        if (!tempFile.renameTo(artifact.target)) {
            tempFile.copyTo(artifact.target, overwrite = true)
            tempFile.delete()
        }
    }

    /**
     * Try each [urls] in order; first 2xx response wins. Streams the body
     * to [target], emitting [ModelState.Downloading] every 64 KB.
     */
    private fun streamTo(urls: List<String>, target: File, expectedBytes: Long): Long {
        var lastError: Throwable? = null
        for (url in urls) {
            try {
                okHttpClient.newCall(Request.Builder().url(url).build()).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        lastError = IOException("HTTP ${resp.code} on $url")
                        return@use
                    }
                    val body = resp.body ?: throw IOException("empty body on $url")
                    val totalBytes = resp.header("Content-Length")?.toLongOrNull() ?: expectedBytes

                    body.byteStream().use { input ->
                        target.outputStream().use { output ->
                            val buffer = ByteArray(BUFFER_SIZE)
                            var downloaded = 0L
                            var lastEmitted = 0L
                            while (true) {
                                val n = input.read(buffer)
                                if (n < 0) break
                                output.write(buffer, 0, n)
                                downloaded += n
                                if (downloaded - lastEmitted >= PROGRESS_EMIT_EVERY) {
                                    _state.value = ModelState.Downloading(downloaded, totalBytes)
                                    lastEmitted = downloaded
                                }
                            }
                            _state.value = ModelState.Downloading(downloaded, totalBytes)
                            return downloaded
                        }
                    }
                }
            } catch (t: Throwable) {
                lastError = t
            }
        }
        throw lastError ?: IOException("all URLs failed: $urls")
    }

    /** Download [manifestUrl] as UTF-8 text; try mirrors on failure. Returns null if every URL fails. */
    private fun downloadText(manifestUrl: String, mirrorUrls: List<String>): String? {
        val urls = mutableListOf(manifestUrl)
        urls += mirrorUrls.map { siblingUrl(it, MANIFEST_FILENAME) }
        for (url in urls) {
            try {
                okHttpClient.newCall(Request.Builder().url(url).build()).execute().use { resp ->
                    if (resp.isSuccessful) return resp.body?.string()
                }
            } catch (_: Throwable) { /* try next */ }
        }
        return null
    }

    /**
     * For a manifest URL like `.../models-v1/manifest.txt`, derive the
     * sibling URL for a given artifact name by replacing the last path
     * segment.
     */
    private fun siblingUrl(manifestUrl: String, artifactName: String): String {
        val idx = manifestUrl.lastIndexOf('/')
        return if (idx >= 0) manifestUrl.substring(0, idx + 1) + artifactName else artifactName
    }

    private fun initialStateFromDisk(): ModelState {
        if (!manifestFile.exists() || !modelFile.exists() ||
            !tokenizerFile.exists() || !vocabFile.exists()
        ) return ModelState.NotDownloaded

        val manifest = ModelManifest.parse(manifestFile.readText()).getOrElse { return ModelState.NotDownloaded }
        return ModelState.Ready(
            manifest = manifest,
            modelFile = modelFile,
            tokenizerFile = tokenizerFile,
            vocabFile = vocabFile,
        )
    }

    private fun classifyError(t: Throwable): ModelState.Error.Reason = when (t) {
        is IOException -> ModelState.Error.Reason.NETWORK
        else -> ModelState.Error.Reason.UNKNOWN
    }

    private fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER_SIZE)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                md.update(buffer, 0, n)
            }
        }
        return md.digest().joinToString(separator = "") { "%02x".format(it) }
    }

    private data class Artifact(
        val name: String,
        val target: File,
        val expectedSha256: String,
        val expectedBytes: Long,
        val manifestUrl: String,
    )

    companion object {
        private const val TAG = "ModelDownloader"
        const val MODEL_FILENAME = "embedder-int8.tflite"
        const val TOKENIZER_FILENAME = "tokenizer.model"
        const val VOCAB_FILENAME = "vocab.txt"
        const val MANIFEST_FILENAME = "manifest.txt"
        private const val BUFFER_SIZE = 64 * 1024
        private const val PROGRESS_EMIT_EVERY = 64 * 1024L
    }
}
