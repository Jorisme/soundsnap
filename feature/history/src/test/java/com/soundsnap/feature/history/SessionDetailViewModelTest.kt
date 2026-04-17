package com.soundsnap.feature.history

import androidx.lifecycle.SavedStateHandle
import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SessionDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repo: RecordingRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repo = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun vm(sessionId: String?): SessionDetailViewModel = SessionDetailViewModel(
        recordingRepository = repo,
        savedStateHandle = SavedStateHandle(
            if (sessionId != null) mapOf(SessionDetailViewModel.ARG_SESSION_ID to sessionId) else emptyMap(),
        ),
    )

    private fun sampleSession(id: Long = 10L): RecordingSession = RecordingSession(
        id = id,
        startTime = 1_000L,
        endTime = 2_000L,
        durationMs = 1_000L,
        transcript = "hello",
        transcriptSegments = null,
        suggestionCount = 0,
        playbackCount = 0,
        notes = null,
        language = "nl-NL",
        micSensitivity = MicSensitivity.MEDIUM,
        exported = false,
    )

    @Test
    fun load_setsSession_whenRepoReturnsRow() = runTest {
        coEvery { repo.getById(10L) } returns sampleSession()

        val sut = vm("10")
        dispatcher.scheduler.advanceUntilIdle()

        val s = sut.uiState.value
        assertFalse(s.isLoading)
        assertFalse(s.notFound)
        assertEquals(10L, s.session?.id)
    }

    @Test
    fun load_setsNotFound_whenRepoReturnsNull() = runTest {
        coEvery { repo.getById(99L) } returns null
        val sut = vm("99")
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(sut.uiState.value.notFound)
    }

    @Test
    fun load_setsNotFound_whenIdMissing() = runTest {
        val sut = vm(null)
        dispatcher.scheduler.advanceUntilIdle()
        assertTrue(sut.uiState.value.notFound)
    }

    @Test
    fun onDelete_callsRepoAndFlipsDeletedFlag() = runTest {
        coEvery { repo.getById(10L) } returns sampleSession()
        coEvery { repo.deleteById(10L) } just Runs

        val sut = vm("10")
        dispatcher.scheduler.advanceUntilIdle()

        sut.onDelete()
        dispatcher.scheduler.advanceUntilIdle()

        coVerify { repo.deleteById(10L) }
        assertTrue(sut.uiState.value.deleted)
        assertFalse(sut.uiState.value.isDeleting)
    }

    @Test
    fun onDelete_whenRepoThrows_setsError() = runTest {
        coEvery { repo.getById(10L) } returns sampleSession()
        coEvery { repo.deleteById(10L) } throws RuntimeException("locked")

        val sut = vm("10")
        dispatcher.scheduler.advanceUntilIdle()

        sut.onDelete()
        dispatcher.scheduler.advanceUntilIdle()

        assertFalse(sut.uiState.value.deleted)
        assertEquals("locked", sut.uiState.value.error)
    }

    @Test
    fun renderExport_returnsNullUntilSessionLoaded() = runTest {
        val sut = vm(null)
        dispatcher.scheduler.advanceUntilIdle()
        assertNull(sut.renderExport(ExportFormat.JSON))
        assertNull(sut.renderExport(ExportFormat.PLAIN_TEXT))
    }

    @Test
    fun renderExport_returnsJsonAndPlainTextWhenLoaded() = runTest {
        coEvery { repo.getById(10L) } returns sampleSession()
        val sut = vm("10")
        dispatcher.scheduler.advanceUntilIdle()

        val json = sut.renderExport(ExportFormat.JSON)!!
        assertTrue(json.startsWith("{"))
        assertTrue(json.contains("\"id\": 10"))

        val text = sut.renderExport(ExportFormat.PLAIN_TEXT)!!
        assertEquals("hello", text)
    }
}
