package com.soundsnap.data.stt

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Test double used by unit tests to drive a canned transcript stream at the
 * ViewModel level. Push scripted [TranscriptUpdate]s via [emit]; the next
 * collector of [transcriptStream] receives them in order.
 *
 * Not a Singleton — tests construct a fresh one per scenario.
 */
class FakeSpeechRecognitionDataSource(
    private val available: Boolean = true,
) : SpeechRecognitionDataSource {

    private val channel = Channel<TranscriptUpdate>(Channel.UNLIMITED)
    var stopCalled: Boolean = false
        private set
    var lastLanguage: String? = null
        private set

    override fun isAvailable(): Boolean = available

    override fun transcriptStream(language: String): Flow<TranscriptUpdate> {
        lastLanguage = language
        return channel.receiveAsFlow()
    }

    override fun stop() {
        stopCalled = true
    }

    suspend fun emit(update: TranscriptUpdate) {
        channel.send(update)
    }

    fun close() {
        channel.close()
    }
}
