package com.soundsnap.feature.history

import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.repository.RecordingRepository
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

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

    private fun vm(): HistoryViewModel = HistoryViewModel(repo)

    @Test
    fun initialState_isLoading_thenEmpty_whenNoSessionsExist() = runTest {
        every { repo.observeAll() } returns flowOf(emptyList())

        val sut = vm()
        dispatcher.scheduler.advanceUntilIdle()

        val state = sut.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.groups.isEmpty())
        assertNull(state.error)
    }

    @Test
    fun observes_sessions_groupedByDay_sortedDescending() = runTest {
        // 3 sessions across 2 days
        val today = startOfDay(System.currentTimeMillis())
        val yesterday = today - 24L * 60L * 60L * 1000L
        val sessions = listOf(
            session(id = 1, startTime = today + 10_000L, durationMs = 20_000L, transcript = "first today"),
            session(id = 2, startTime = today + 30_000L, durationMs = 40_000L, transcript = "second today"),
            session(id = 3, startTime = yesterday + 500L, durationMs = 5_000L, transcript = "yesterday"),
        )
        every { repo.observeAll() } returns flowOf(sessions)

        val sut = vm()
        dispatcher.scheduler.advanceUntilIdle()

        val groups = sut.uiState.value.groups
        assertEquals("expected 2 day buckets", 2, groups.size)
        // Newest day first.
        assertEquals(today, groups[0].dayStartEpochMs)
        assertEquals(yesterday, groups[1].dayStartEpochMs)
        // Within the today bucket, id=2 (later start) sorts before id=1.
        assertEquals(listOf(2L, 1L), groups[0].sessions.map { it.id })
        // Projection pulls transcript preview.
        assertEquals("second today", groups[0].sessions[0].transcriptPreview)
    }

    @Test
    fun transcriptPreview_truncatesAndTrimsInput() = runTest {
        val longText = "   " + "a".repeat(200) + "   "
        every { repo.observeAll() } returns flowOf(
            listOf(session(id = 9, startTime = 1L, transcript = longText)),
        )

        val sut = vm()
        dispatcher.scheduler.advanceUntilIdle()
        val preview = sut.uiState.value.groups[0].sessions[0].transcriptPreview!!
        assertEquals(120, preview.length)
        assertTrue(preview.all { it == 'a' })
    }

    @Test
    fun onDeleteSession_callsRepoAndDoesNotSetError() = runTest {
        val flow = MutableStateFlow(
            listOf(session(id = 11, startTime = 1L, transcript = "hello")),
        )
        every { repo.observeAll() } returns flow
        coEvery { repo.deleteById(11L) } just Runs

        val sut = vm()
        dispatcher.scheduler.advanceUntilIdle()

        sut.onDeleteSession(11L)
        dispatcher.scheduler.advanceUntilIdle()

        coVerify { repo.deleteById(11L) }
        assertNull(sut.uiState.value.error)
    }

    @Test
    fun onDeleteSession_surfacesErrorOnRepoFailure() = runTest {
        every { repo.observeAll() } returns flowOf(
            listOf(session(id = 12, startTime = 1L, transcript = "x")),
        )
        coEvery { repo.deleteById(12L) } throws RuntimeException("disk full")

        val sut = vm()
        dispatcher.scheduler.advanceUntilIdle()

        sut.onDeleteSession(12L)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("disk full", sut.uiState.value.error)
    }

    @Test
    fun clearError_removesErrorBanner() = runTest {
        every { repo.observeAll() } returns flowOf(emptyList())
        coEvery { repo.deleteById(any()) } throws RuntimeException("boom")

        val sut = vm()
        dispatcher.scheduler.advanceUntilIdle()
        sut.onDeleteSession(1L)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("boom", sut.uiState.value.error)

        sut.clearError()
        assertNull(sut.uiState.value.error)
    }

    private fun session(
        id: Long,
        startTime: Long,
        durationMs: Long = 1_000L,
        transcript: String? = null,
    ): RecordingSession = RecordingSession(
        id = id,
        startTime = startTime,
        endTime = startTime + durationMs,
        durationMs = durationMs,
        transcript = transcript,
        transcriptSegments = null,
        suggestionCount = 0,
        playbackCount = 0,
        notes = null,
        language = "nl-NL",
        micSensitivity = MicSensitivity.MEDIUM,
        exported = false,
    )

    private fun startOfDay(epochMs: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = epochMs
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
