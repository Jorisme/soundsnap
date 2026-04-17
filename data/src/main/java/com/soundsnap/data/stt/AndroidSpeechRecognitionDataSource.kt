package com.soundsnap.data.stt

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SoundSnapSTT"

/**
 * FR-001 production implementation using Android's built-in
 * [android.speech.SpeechRecognizer]. Held against the application context
 * only — no Activity leak. The recognizer is created/destroyed on the main
 * thread (required by the Android API) via a `Handler(Looper.getMainLooper())`.
 *
 * The recognizer is *not* natively continuous; we restart it after every
 * final result (or benign error like `ERROR_NO_MATCH`) to emulate continuous
 * dictation. Hard errors (client/server) are logged and retried with a short
 * backoff so the stream stays alive for the duration of the user's recording.
 */
@Singleton
class AndroidSpeechRecognitionDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : SpeechRecognitionDataSource {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    override fun isAvailable(): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context)

    override fun transcriptStream(language: String): Flow<TranscriptUpdate> {
        if (!isAvailable()) {
            Log.w(TAG, "SpeechRecognizer not available on this device")
            return flowOf(
                TranscriptUpdate(
                    partialText = "Speech recognition unavailable on this device",
                    isFinal = true,
                    confidence = null,
                    segmentStartMs = System.currentTimeMillis(),
                    timestampMs = System.currentTimeMillis(),
                ),
            )
        }

        return callbackFlow {
            var segmentStartMs = System.currentTimeMillis()
            var stopped = false

            fun buildIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }

            val listener = object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    segmentStartMs = System.currentTimeMillis()
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onEvent(eventType: Int, params: Bundle?) {}

                override fun onPartialResults(partialResults: Bundle?) {
                    val texts = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        .orEmpty()
                    val text = texts.firstOrNull().orEmpty()
                    if (text.isNotEmpty()) {
                        trySend(
                            TranscriptUpdate(
                                partialText = text,
                                isFinal = false,
                                confidence = null,
                                segmentStartMs = segmentStartMs,
                                timestampMs = System.currentTimeMillis(),
                            ),
                        )
                    }
                }

                override fun onResults(results: Bundle?) {
                    val texts = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        .orEmpty()
                    val scores = results
                        ?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                    val text = texts.firstOrNull().orEmpty()
                    val confidence = scores?.firstOrNull()
                    if (text.isNotEmpty()) {
                        trySend(
                            TranscriptUpdate(
                                partialText = text,
                                isFinal = true,
                                confidence = confidence,
                                segmentStartMs = segmentStartMs,
                                timestampMs = System.currentTimeMillis(),
                            ),
                        )
                    }
                    if (!stopped) {
                        mainHandler.post { recognizer?.startListening(buildIntent()) }
                    }
                }

                override fun onError(error: Int) {
                    Log.d(TAG, "onError: $error")
                    if (stopped) return
                    // Benign errors: immediately restart
                    when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                            mainHandler.postDelayed({
                                if (!stopped) recognizer?.startListening(buildIntent())
                            }, 150L)
                        }
                        // Client/server/network/audio: back off a bit longer
                        else -> {
                            mainHandler.postDelayed({
                                if (!stopped) {
                                    try {
                                        recognizer?.cancel()
                                        recognizer?.startListening(buildIntent())
                                    } catch (t: Throwable) {
                                        Log.w(TAG, "restart failed", t)
                                    }
                                }
                            }, 500L)
                        }
                    }
                }
            }

            mainHandler.post {
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).also {
                    it.setRecognitionListener(listener)
                    it.startListening(buildIntent())
                }
            }

            awaitClose {
                stopped = true
                mainHandler.post {
                    try {
                        recognizer?.stopListening()
                        recognizer?.destroy()
                    } catch (t: Throwable) {
                        Log.w(TAG, "teardown", t)
                    } finally {
                        recognizer = null
                    }
                }
            }
        }
    }

    override fun stop() {
        mainHandler.post {
            try {
                recognizer?.stopListening()
                recognizer?.destroy()
            } catch (_: Throwable) {
                // swallow
            } finally {
                recognizer = null
            }
        }
    }
}
