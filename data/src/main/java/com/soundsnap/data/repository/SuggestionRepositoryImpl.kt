package com.soundsnap.data.repository

import com.soundsnap.data.db.dao.SuggestionDao
import com.soundsnap.data.mapper.toDomain
import com.soundsnap.data.mapper.toEntity
import com.soundsnap.data.suggestion.SuggestionEngine
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.Suggestion
import com.soundsnap.domain.repository.SuggestionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SuggestionRepositoryImpl @Inject constructor(
    private val suggestionDao: SuggestionDao,
    private val suggestionEngine: SuggestionEngine,
) : SuggestionRepository {

    override suspend fun insert(suggestion: Suggestion): Long =
        suggestionDao.insert(suggestion.toEntity())

    override fun getForSession(sessionId: Long): Flow<List<Suggestion>> =
        suggestionDao.getForSession(sessionId).map { list -> list.map { it.toDomain() } }

    override suspend fun markPlayed(id: Long) {
        suggestionDao.markPlayed(id)
    }

    override suspend fun dismiss(id: Long, reason: String) {
        suggestionDao.dismiss(id, reason)
    }

    override suspend fun generateSuggestions(
        context: ContextAnalysis,
        sessionId: Long,
        excludeClipIds: Set<Long>,
        limit: Int,
        allowedCategories: Set<AudioCategory>,
    ): List<Suggestion> {
        val ranked = suggestionEngine.rank(
            context = context,
            sessionId = sessionId,
            excludeClipIds = excludeClipIds,
            limit = limit,
            allowedCategories = allowedCategories,
        )
        if (ranked.isEmpty()) return emptyList()
        val now = System.currentTimeMillis()
        val out = ArrayList<Suggestion>(ranked.size)
        ranked.forEachIndexed { index, r ->
            val domain = Suggestion(
                id = 0L,
                sessionId = sessionId,
                audioClipId = r.clip.id,
                rank = index + 1,
                suggestedAt = now,
                matchScore = r.finalScore,
                matchMethod = r.matchMethod,
                wasPlayed = false,
                dismissalReason = null,
            )
            val id = suggestionDao.insert(domain.toEntity())
            out += domain.copy(id = id)
        }
        return out
    }
}
