package com.soundsnap.feature.favorites

import app.cash.turbine.test
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.usecase.GetFavoritesUseCase
import com.soundsnap.domain.usecase.RemoveFavoriteUseCase
import io.mockk.coVerify
import io.mockk.every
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
class FavoritesViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun clip(id: Long) = AudioClip(
        id = id,
        title = "t-$id",
        description = null,
        category = AudioCategory.SFX,
        tags = emptyList(),
        durationMs = 1000,
        filePath = "/$id",
        embeddingVector = null,
        popularityScore = 0.5f,
        popularityUpdatedAt = 0L,
        createdAt = 0L,
        language = "nl_NL",
        isBundled = true,
        checksum = "deadbeef",
    )

    @Test
    fun initialState_is_empty() = runTest {
        val flow = MutableStateFlow<List<AudioClip>>(emptyList())
        val getFavorites: GetFavoritesUseCase = mockk { every { this@mockk() } returns flow }
        val removeFavorite: RemoveFavoriteUseCase = mockk(relaxed = true)

        val vm = FavoritesViewModel(getFavorites, removeFavorite)

        vm.favorites.test {
            assertEquals(emptyList<AudioClip>(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun state_reflects_repository_emissions() = runTest {
        val flow = MutableStateFlow<List<AudioClip>>(emptyList())
        val getFavorites: GetFavoritesUseCase = mockk { every { this@mockk() } returns flow }
        val removeFavorite: RemoveFavoriteUseCase = mockk(relaxed = true)

        val vm = FavoritesViewModel(getFavorites, removeFavorite)

        vm.favorites.test {
            assertEquals(emptyList<AudioClip>(), awaitItem())
            flow.value = listOf(clip(1L), clip(2L))
            assertEquals(2, awaitItem().size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun removeFavorite_calls_usecase() = runTest {
        val flow = MutableStateFlow<List<AudioClip>>(emptyList())
        val getFavorites: GetFavoritesUseCase = mockk { every { this@mockk() } returns flow }
        val removeFavorite: RemoveFavoriteUseCase = mockk(relaxed = true)

        val vm = FavoritesViewModel(getFavorites, removeFavorite)
        vm.removeFavorite(1L)
        dispatcher.scheduler.advanceUntilIdle()

        coVerify { removeFavorite.invoke(1L) }
    }
}
