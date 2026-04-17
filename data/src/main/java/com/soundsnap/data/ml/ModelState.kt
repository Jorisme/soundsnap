package com.soundsnap.data.ml

import java.io.File

/**
 * Lifecycle state of the TFLite embedder model bundle. Mirrored into
 * the UI so `ModelDownloadScreen` can show progress / retry / success.
 *
 * Transitions:
 *   NotDownloaded -> Downloading -> Verifying -> Ready
 *                 |             |             |
 *                 v             v             v
 *               Error <-------- Error <-------+
 *                 |
 *                 +--> NotDownloaded (on retry tap)
 */
sealed class ModelState {

    /** Initial; no model on disk. App runs with the hash-bucket stopgap. */
    data object NotDownloaded : ModelState()

    /**
     * Download in progress. [bytesDownloaded] / [totalBytes] drives the
     * progress bar. `totalBytes == -1L` when the server didn't send a
     * `Content-Length` header.
     */
    data class Downloading(
        val bytesDownloaded: Long,
        val totalBytes: Long,
    ) : ModelState() {
        /** 0f..1f, or null when size is unknown. */
        val fraction: Float?
            get() = if (totalBytes > 0) {
                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else null
    }

    /** SHA-256 check running against freshly-downloaded file. */
    data object Verifying : ModelState()

    /**
     * Success. [modelFile] / [tokenizerFile] / [vocabFile] point at the
     * installed binaries under `filesDir/models/`; [manifest] carries
     * the version + checksums the downloader just verified.
     */
    data class Ready(
        val manifest: ModelManifest,
        val modelFile: File,
        val tokenizerFile: File,
        val vocabFile: File,
    ) : ModelState()

    /** Unrecoverable without user intervention (retry / settings). */
    data class Error(
        val reason: Reason,
        val message: String,
        val cause: Throwable? = null,
    ) : ModelState() {

        enum class Reason {
            NETWORK,          // no connectivity / DNS failure
            HTTP_STATUS,      // 4xx / 5xx
            HASH_MISMATCH,    // downloaded file failed SHA-256
            MANIFEST_PARSE,   // manifest.txt couldn't be parsed
            DISK_FULL,
            UNKNOWN,
        }
    }
}
