package com.soundsnap.domain.repository

import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.Suggestion
import kotlinx.coroutines.flow.Flow

/**
 * Sprint-1 scope: CRUD on suggestion rows + mark-played / dismiss.
 * Sprint-3 adds [generateSuggestions] — run the FR-004 engine and
 * persist the ranked rows against the given session.
 */
interface SuggestionRepository {
    suspend fun insert(suggestion: Suggestion): Long
    fun getForSession(sessionId: Long): Flow<List<Suggestion>>
    suspend fun markPlayed(id: Long)
    suspend fun dismiss(id: Long, reason: String)

    /**
     * FR-004 / FR-005: rank the audio library against [context], persist
     * the top rows as `SuggestionEntity` linked to [sessionId], and return
     * the domain-level [Suggestion] rows with their Room-assigned ids.
     *
     * [excludeClipIds] lets the caller deduplicate against previously-shown
     * clips in the same recording session.
     */
    suspend fun generateSuggestions(
        context: ContextAnalysis,
        sessionId: Long,
        excludeClipIds: Set<Long> = emptySet(),
        limit: Int = 5,
        /**
         * FR-011 Sprint 5 item 5.4 — when non-empty, only clips whose
         * category is in this set are eligible. Empty == no filter.
         */
        allowedCategories: Set<AudioCategory> = emptySet(),
    ): List<Suggestion>
}
