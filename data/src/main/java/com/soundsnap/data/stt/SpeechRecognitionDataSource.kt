package com.soundsnap.data.stt

import kotlinx.coroutines.flow.Flow

/**
 * FR-001: Real-Time Speech-to-Text data source.
 *
 * Production implementation uses [android.speech.SpeechRecognizer] with the
 * default Google STT service on the device. The interface lets us swap in a
 * fake implementation for unit / instrumented tests without bringing in
 * Android framework types.
 */
interface SpeechRecognitionDataSource {
    /** Returns `true` if the device exposes a recognition service. */
    fun isAvailable(): Boolean

    /**
     * Cold flow of transcript updates. Cancelling the collection (or calling
     * [stop]) tears down the underlying recognizer. Implementations must
     * internally restart the recognizer after each final result to emulate
     * a continuous dictation stream, and must gracefully surface
     * `ERROR_NO_MATCH` / `ERROR_SPEECH_TIMEOUT` as backoff retries (not
     * errors to the caller).
     *
     * @param language BCP-47 code, e.g. `nl-NL` or `en-US`.
     */
    fun transcriptStream(language: String): Flow<TranscriptUpdate>

    /** Stops any in-flight recognition. Idempotent. */
    fun stop()
}

/**
 * A single partial or final chunk of transcript emitted by the STT pipeline.
 *
 * @param partialText text for this segment — may grow between partial
 *   emissions and is finalized when [isFinal] flips to `true`.
 * @param isFinal `true` when the segment is closed; the next partial starts
 *   a new segment.
 * @param confidence recognizer-reported confidence in `[0.0, 1.0]`, or `null`
 *   when the engine does not surface it (common on partials).
 * @param segmentStartMs wall-clock ms at which the current segment began.
 * @param timestampMs wall-clock ms at which this specific update was emitted.
 */
data class TranscriptUpdate(
    val partialText: String,
    val isFinal: Boolean,
    val confidence: Float?,
    val segmentStartMs: Long,
    val timestampMs: Long,
)
