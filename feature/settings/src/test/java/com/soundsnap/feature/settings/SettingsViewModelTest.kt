package com.soundsnap.feature.settings

import app.cash.turbine.test
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.repository.SettingsRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val languageFlow = MutableStateFlow("nl")
    private val micFlow = MutableStateFlow(0.5f)
    private val volumeFlow = MutableStateFlow(0.8f)
    private val categoriesFlow = MutableStateFlow<Set<AudioCategory>>(emptySet())
    private val autoStopFlow = MutableStateFlow(30)

    private lateinit var repository: SettingsRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = mockk(relaxed = true) {
            io.mockk.every { language } returns languageFlow
            io.mockk.every { micSensitivity } returns micFlow
            io.mockk.every { volume } returns volumeFlow
            io.mockk.every { categoryFilters } returns categoriesFlow
            io.mockk.every { autoStopMinutes } returns autoStopFlow
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initial_state_reflects_repository() = runTest {
        val vm = SettingsViewModel(repository)
        vm.uiState.test {
            // Initial emission may be the default until the flows combine.
            val first = awaitItem()
            // Either default or the combined value — both acceptable for initial.
            assertEquals("nl", first.language)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun setLanguage_calls_repository() = runTest {
        val vm = SettingsViewModel(repository)
        vm.setLanguage("en")
        dispatcher.scheduler.advanceUntilIdle()
        coVerify { repository.setLanguage("en") }
    }

    @Test
    fun setMicSensitivity_calls_repository() = runTest {
        val vm = SettingsViewModel(repository)
        vm.setMicSensitivity(0.9f)
        dispatcher.scheduler.advanceUntilIdle()
        coVerify { repository.setMicSensitivity(0.9f) }
    }

    @Test
    fun toggleCategoryFilter_addsWhenAbsent_removesWhenPresent() = runTest {
        val vm = SettingsViewModel(repository)
        // Subscribe so the internal combine starts emitting and uiState.value
        // reflects the mocked categories flow (empty set), not the
        // SettingsUiState() stateIn default.
        vm.uiState.test {
            awaitItem()
            // Add MUSIC: empty -> {MUSIC}
            vm.toggleCategoryFilter(AudioCategory.MUSIC)
            dispatcher.scheduler.advanceUntilIdle()
            coVerify { repository.setCategoryFilters(setOf(AudioCategory.MUSIC)) }

            // Simulate DataStore echo so uiState.categoryFilters == {MUSIC}
            categoriesFlow.value = setOf(AudioCategory.MUSIC)
            awaitItem() // new state with MUSIC

            // Toggle again: should REMOVE MUSIC
            vm.toggleCategoryFilter(AudioCategory.MUSIC)
            dispatcher.scheduler.advanceUntilIdle()
            coVerify { repository.setCategoryFilters(emptySet()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun setAutoStopMinutes_forwardsToRepository() = runTest {
        val vm = SettingsViewModel(repository)
        vm.setAutoStopMinutes(10)
        dispatcher.scheduler.advanceUntilIdle()
        coVerify { repository.setAutoStopMinutes(10) }
    }
}
