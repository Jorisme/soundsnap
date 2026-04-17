package com.soundsnap.feature.recording

import com.soundsnap.data.stt.SpeechRecognitionDataSource
import com.soundsnap.data.stt.TranscriptUpdate
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Duplicate of [com.soundsnap.data.stt.FakeSpeechRecognitionDataSource] kept
 * local to the feature:recording test sourceset. Gradle does not expose the
 * data module's test classes across module boundaries without a custom
 * testFixtures wiring; a tiny duplicate keeps the sprint-2 test pipeline
 * dependency-free.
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
