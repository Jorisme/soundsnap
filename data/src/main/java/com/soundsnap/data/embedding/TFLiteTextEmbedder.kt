package com.soundsnap.data.embedding

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.util.Log
import com.soundsnap.domain.embedding.TextEmbedder
import com.soundsnap.domain.embedding.Tokenizer
import org.tensorflow.lite.Interpreter
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.sqrt

/**
 * Sprint 5 item 5.1 — TFLite-backed implementation of [TextEmbedder].
 *
 * Scaffolding status: **the actual `embedder-int8.tflite` asset is not
 * bundled yet**; it arrives in Sprint 5 item 5.2 via the first-launch
 * download pipeline. Until that lands, `EmbeddingModule` only selects
 * this embedder when both `assets/model/embedder.tflite` and a working
 * [Tokenizer] can be loaded — otherwise Hilt binds the stopgap
 * [HashBucketTextEmbedder] and no one calls this class.
 *
 * Thread model: the underlying `Interpreter` is NOT thread-safe; all
 * access to `interpreter.run(...)` is guarded by `synchronized(lock)`.
 * Callers (SuggestionEngine, LibrarySeeder backfill) can invoke
 * [embed] from any coroutine.
 *
 * Expected model I/O contract (distiluse-base-multilingual-cased-v2):
 *   - Inputs: `int32[1, maxSeqLen]` token IDs, `int32[1, maxSeqLen]` attention mask.
 *   - Output: `float32[1, dim]` sentence embedding (dim == 512 for distiluse).
 *   - This class verifies shapes at construction + throws if the model
 *     doesn't match, so a wrong-dim .tflite fails fast instead of
 *     silently producing noise.
 */
class TFLiteTextEmbedder(
    modelBuffer: MappedByteBuffer,
    private val tokenizer: Tokenizer,
    override val modelVersion: String,
) : TextEmbedder {

    private val interpreter: Interpreter = Interpreter(modelBuffer)
    private val lock = Any()

    override val dimension: Int

    init {
        // Sanity-check the model signature. Fail fast on shape mismatch
        // rather than silently producing noise downstream.
        val outputShape = interpreter.getOutputTensor(0).shape()
        require(outputShape.size == 2 && outputShape[0] == 1) {
            "Expected output shape [1, dim]; got ${outputShape.toList()}"
        }
        dimension = outputShape[1]
        require(dimension > 0) { "Model reports non-positive embedding dimension: $dimension" }

        val inputShape = interpreter.getInputTensor(0).shape()
        require(inputShape.size == 2 && inputShape[1] == tokenizer.maxSequenceLength) {
            "Model input seq len ${inputShape.getOrNull(1)} != tokenizer.maxSequenceLength ${tokenizer.maxSequenceLength}"
        }

        Log.i(TAG, "TFLiteTextEmbedder ready — dim=$dimension seqLen=${tokenizer.maxSequenceLength} modelVersion=$modelVersion")
    }

    override fun embed(text: String): FloatArray {
        val encoded = tokenizer.encode(text)
        if (encoded.actualLength == 0) return FloatArray(dimension)

        val seqLen = tokenizer.maxSequenceLength
        val tokenIdsBuffer = ByteBuffer.allocateDirect(seqLen * Int.SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
            .asIntBuffer()
            .put(encoded.tokenIds)
        val attentionMaskBuffer = ByteBuffer.allocateDirect(seqLen * Int.SIZE_BYTES)
            .order(ByteOrder.nativeOrder())
            .asIntBuffer()
            .put(encoded.attentionMask)

        val output = Array(1) { FloatArray(dimension) }
        synchronized(lock) {
            interpreter.runForMultipleInputsOutputs(
                arrayOf<Any>(tokenIdsBuffer.rewind() as Any, attentionMaskBuffer.rewind() as Any),
                mapOf(0 to output),
            )
        }
        return l2Normalize(output[0])
    }

    /** Release the interpreter. Safe to call multiple times. */
    fun close() {
        synchronized(lock) { interpreter.close() }
    }

    private fun l2Normalize(v: FloatArray): FloatArray {
        var sumSq = 0f
        for (x in v) sumSq += x * x
        if (sumSq <= 0f) return v
        val inv = 1f / sqrt(sumSq)
        return FloatArray(v.size) { v[it] * inv }
    }

    companion object {
        private const val TAG = "TFLiteTextEmbedder"

        /** Default asset path the embedder tries on first-launch + on boot. */
        const val DEFAULT_MODEL_ASSET = "model/embedder.tflite"

        /**
         * Best-effort load of a TFLite model from the app assets. Returns
         * null if the asset is missing — caller decides whether to fall
         * back to [HashBucketTextEmbedder] or another source.
         */
        fun loadAsset(context: Context, assetPath: String = DEFAULT_MODEL_ASSET): MappedByteBuffer? =
            try {
                val afd: AssetFileDescriptor = context.assets.openFd(assetPath)
                FileInputStream(afd.fileDescriptor).use { fis ->
                    fis.channel.map(FileChannel.MapMode.READ_ONLY, afd.startOffset, afd.declaredLength)
                }
            } catch (e: IOException) {
                Log.w(TAG, "Model asset $assetPath not available: ${e.message}")
                null
            }

        /**
         * Sprint 5 item 5.2 — memory-map a downloaded `.tflite` file from
         * `filesDir/models/`. Returns null if the file is missing or
         * unreadable so the caller can fall back to [loadAsset] or the
         * hash-bucket stopgap.
         */
        fun loadFile(file: File): MappedByteBuffer? =
            try {
                if (!file.exists() || file.length() == 0L) null
                else FileInputStream(file).use { fis ->
                    fis.channel.map(FileChannel.MapMode.READ_ONLY, 0L, file.length())
                }
            } catch (e: IOException) {
                Log.w(TAG, "Model file ${file.absolutePath} not loadable: ${e.message}")
                null
            }
    }
}
