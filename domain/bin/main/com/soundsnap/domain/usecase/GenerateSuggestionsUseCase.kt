package com.soundsnap.domain.usecase

import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.Suggestion
import com.soundsnap.domain.repository.SuggestionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * FR-004 / FR-005: rank the audio library against the current
 * [ContextAnalysis] and persist the top suggestions for this session.
 *
 * Wraps [SuggestionRepository.generateSuggestions] so the VM caller
 * observes a Flow of [Result] and never has to try/catch around a
 * suspend fun.
 */
class GenerateSuggestionsUseCase @Inject constructor(
    private val repository: SuggestionRepository,
) {
    operator fun invoke(
        context: ContextAnalysis,
        sessionId: Long,
        excludeClipIds: Set<Long> = emptySet(),
        limit: Int = 5,
        allowedCategories: Set<AudioCategory> = emptySet(),
    ): Flow<Result<List<Suggestion>>> = flow {
        val result = runCatching {
            repository.generateSuggestions(
                context = context,
                sessionId = sessionId,
                excludeClipIds = excludeClipIds,
                limit = limit,
                allowedCategories = allowedCategories,
            )
        }
        emit(result)
    }
}
