package com.soundsnap.domain.usecase

import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StartRecordingSessionUseCaseTest {

    @Test
    fun invoke_persistsSessionAndReturnsId() = runTest {
        val repo: RecordingRepository = mockk()
        val captured = slot<RecordingSession>()
        coEvery { repo.create(capture(captured)) } returns 42L
        val useCase = StartRecordingSessionUseCase(repo)

        val result = useCase("nl-NL", MicSensitivity.HIGH) { 1000L }.first()

        assertTrue(result.isSuccess)
        assertEquals(42L, result.getOrNull())
        val session = captured.captured
        assertEquals("nl-NL", session.language)
        assertEquals(MicSensitivity.HIGH, session.micSensitivity)
        assertEquals(1000L, session.startTime)
        assertEquals(null, session.endTime)
        coVerify { repo.create(any()) }
    }

    @Test
    fun invoke_wrapsRepositoryFailure() = runTest {
        val repo: RecordingRepository = mockk()
        coEvery { repo.create(any()) } throws RuntimeException("boom")
        val useCase = StartRecordingSessionUseCase(repo)

        val result = useCase("en-US", MicSensitivity.MEDIUM).first()

        assertTrue(result.isFailure)
        assertEquals("boom", result.exceptionOrNull()?.message)
    }
}
