package com.soundsnap.domain.usecase

import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.MatchMethod
import com.soundsnap.domain.model.Polarity
import com.soundsnap.domain.model.Sentiment
import com.soundsnap.domain.model.Suggestion
import com.soundsnap.domain.repository.SuggestionRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerateSuggestionsUseCaseTest {

    private val repo: SuggestionRepository = mockk(relaxUnitFun = true)
    private val useCase = GenerateSuggestionsUseCase(repo)

    private val sampleContext = ContextAnalysis(
        keywords = listOf("pizza"),
        entities = emptyList(),
        sentiment = Sentiment(Polarity.NEUTRAL, 0f),
        topics = listOf("food"),
    )

    @Test
    fun invoke_returnsRepositoryResults() = runTest {
        val expected = listOf(
            Suggestion(
                id = 1L,
                sessionId = 42L,
                audioClipId = 99L,
                rank = 1,
                suggestedAt = 0L,
                matchScore = 0.9f,
                matchMethod = MatchMethod.HYBRID,
            ),
        )
        coEvery {
            repo.generateSuggestions(sampleContext, 42L, emptySet(), 5, emptySet())
        } returns expected

        val result = useCase(sampleContext, sessionId = 42L).first()
        assertTrue(result.isSuccess)
        assertEquals(expected, result.getOrNull())
        coVerify { repo.generateSuggestions(sampleContext, 42L, emptySet(), 5) }
    }

    @Test
    fun invoke_propagatesFailure() = runTest {
        coEvery {
            repo.generateSuggestions(any(), any(), any(), any(), any())
        } throws RuntimeException("boom")

        val result = useCase(sampleContext, sessionId = 1L).first()
        assertFalse(result.isSuccess)
        assertEquals("boom", result.exceptionOrNull()?.message)
    }

    @Test
    fun invoke_passesExcludeClipIds_andLimit() = runTest {
        val exclude = setOf(1L, 2L, 3L)
        coEvery {
            repo.generateSuggestions(sampleContext, 7L, exclude, 3, emptySet())
        } returns emptyList()

        val result = useCase(sampleContext, sessionId = 7L, excludeClipIds = exclude, limit = 3).first()
        assertTrue(result.isSuccess)
        coVerify { repo.generateSuggestions(sampleContext, 7L, exclude, 3) }
    }
}
