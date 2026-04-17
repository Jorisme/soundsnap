package com.soundsnap.domain.usecase

import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StopRecordingSessionUseCaseTest {

    private fun openSession(start: Long) = RecordingSession(
        id = 7L,
        startTime = start,
        endTime = null,
        durationMs = 0L,
        transcript = null,
        transcriptSegments = null,
        suggestionCount = 0,
        playbackCount = 0,
        notes = null,
        language = "en-US",
        micSensitivity = MicSensitivity.MEDIUM,
        exported = false,
    )

    @Test
    fun invoke_writesTranscriptAndFinalizes() = runTest {
        val repo: RecordingRepository = mockk()
        coEvery { repo.getById(7L) } returnsMany listOf(
            openSession(1_000L),
            openSession(1_000L).copy(
                endTime = 6_000L,
                durationMs = 5_000L,
                transcript = "hello world",
            ),
        )
        coEvery { repo.updateTranscript(7L, "hello world") } returns Unit
        coEvery { repo.finalize(7L, 6_000L, 5_000L) } returns Unit

        val useCase = StopRecordingSessionUseCase(repo)
        val result = useCase(7L, "hello world") { 6_000L }.first()

        assertTrue(result.isSuccess)
        val session = result.getOrNull()!!
        assertEquals(6_000L, session.endTime)
        assertEquals(5_000L, session.durationMs)
        assertEquals("hello world", session.transcript)
        coVerify { repo.updateTranscript(7L, "hello world") }
        coVerify { repo.finalize(7L, 6_000L, 5_000L) }
    }

    @Test
    fun invoke_missingSession_yieldsFailure() = runTest {
        val repo: RecordingRepository = mockk()
        coEvery { repo.getById(99L) } returns null
        val useCase = StopRecordingSessionUseCase(repo)

        val result = useCase(99L, null) { 1L }.first()

        assertTrue(result.isFailure)
    }

    @Test
    fun invoke_nullTranscript_skipsTranscriptUpdate() = runTest {
        val repo: RecordingRepository = mockk(relaxUnitFun = true)
        coEvery { repo.getById(5L) } returns openSession(100L)
        coEvery { repo.finalize(any(), any(), any()) } returns Unit

        val useCase = StopRecordingSessionUseCase(repo)
        val result = useCase(5L, null) { 600L }.first()

        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { repo.updateTranscript(any(), any()) }
    }
}
