package com.soundsnap.domain.usecase

import com.soundsnap.domain.repository.RecordingRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscardRecordingSessionUseCaseTest {

    @Test
    fun invoke_deletesSession() = runTest {
        val repo: RecordingRepository = mockk()
        coEvery { repo.deleteById(11L) } returns Unit
        val useCase = DiscardRecordingSessionUseCase(repo)

        val result = useCase(11L).first()

        assertTrue(result.isSuccess)
        coVerify { repo.deleteById(11L) }
    }

    @Test
    fun invoke_wrapsFailure() = runTest {
        val repo: RecordingRepository = mockk()
        coEvery { repo.deleteById(11L) } throws IllegalStateException("db down")
        val useCase = DiscardRecordingSessionUseCase(repo)

        val result = useCase(11L).first()

        assertTrue(result.isFailure)
    }
}
