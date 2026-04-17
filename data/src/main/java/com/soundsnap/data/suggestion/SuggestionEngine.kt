package com.soundsnap.data.suggestion

import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.embedding.cosineSimilarity
import com.soundsnap.data.mapper.toDomain
import com.soundsnap.domain.embedding.TextEmbedder
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.MatchMethod
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * FR-004 suggestion engine.
 *
 * Converts a [ContextAnalysis] into a ranked list of [RankedSuggestion]
 * by combining:
 *   - **tag match** (lexical overlap with the clip's CSV tag list),
 *   - **semantic match** (cosine similarity between the query embedding
 *     and the pre-computed clip embedding).
 *
 * Final score: `0.4 * tag + 0.6 * semantic`. Blueprint §5 FR-004.
 *
 * Implementations must be side-effect free; persistence of the ranked
 * results into `SuggestionEntity` is the caller's responsibility
 * (see `SuggestionRepositoryImpl.generateSuggestions`).
 */
interface SuggestionEngine {
    suspend fun rank(
        context: ContextAnalysis,
        sessionId: Long,
        excludeClipIds: Set<Long> = emptySet(),
        limit: Int = 5,
        /**
         * FR-011 Sprint 5 item 5.4 — when non-empty, only clips whose
         * [AudioClip.category] is in this set are eligible for ranking.
         * Empty set == "all categories allowed" (no filter).
         */
        allowedCategories: Set<com.soundsnap.domain.model.AudioCategory> = emptySet(),
    ): List<RankedSuggestion>
}

data class RankedSuggestion(
    val clip: AudioClip,
    /** Lexical tag-overlap score, clipped to `[0, 1]`. */
    val tagMatchScore: Float,
    /** Cosine-similarity between query-embedding and clip-embedding, `[0, 1]`. */
    val semanticScore: Float,
    /** `0.4 * tagMatchScore + 0.6 * semanticScore`, clipped to `[0, 1]`. */
    val finalScore: Float,
    val matchMethod: MatchMethod,
)

/**
 * Production implementation. Reads the full clip table via
 * [AudioClipDao.getAll] and ranks in-memory; the seed library is small
 * (15 clips in Sprint 3), so O(n) per rank is fine. Scale this to
 * FTS-indexed tag search + an on-device ANN index (e.g. HNSW / ScaNN)
 * once the 300-clip library lands in Sprint 4+.
 */
@Singleton
class DefaultSuggestionEngine @Inject constructor(
    private val audioClipDao: AudioClipDao,
    private val embedder: TextEmbedder,
) : SuggestionEngine {

    override suspend fun rank(
        context: ContextAnalysis,
        sessionId: Long,
        excludeClipIds: Set<Long>,
        limit: Int,
        allowedCategories: Set<com.soundsnap.domain.model.AudioCategory>,
    ): List<RankedSuggestion> = withContext(Dispatchers.Default) {
        val clips = audioClipDao.getAll().first().map { it.toDomain() }
        rankInMemory(context, clips, excludeClipIds, limit, allowedCategories)
    }

    /**
     * Pure ranking logic exposed for fast unit tests that bypass Room.
     * Visibility is `internal` on purpose so tests in the same module
     * can exercise it without spinning up a database.
     */
    internal fun rankInMemory(
        context: ContextAnalysis,
        clips: List<AudioClip>,
        excludeClipIds: Set<Long>,
        limit: Int,
        allowedCategories: Set<com.soundsnap.domain.model.AudioCategory> = emptySet(),
    ): List<RankedSuggestion> {
        if (clips.isEmpty()) return emptyList()
        val filteredByCategory = if (allowedCategories.isEmpty()) clips
        else clips.filter { it.category in allowedCategories }
        if (filteredByCategory.isEmpty()) return emptyList()

        val queryText = buildString {
            append(context.keywords.joinToString(" "))
            if (context.topics.isNotEmpty()) {
                if (isNotEmpty()) append(' ')
                append(context.topics.joinToString(" "))
            }
        }.trim()
        val queryVec = if (queryText.isBlank()) {
            FloatArray(embedder.dimension)
        } else {
            embedder.embed(queryText)
        }

        val contextKeywords = context.keywords.map { it.lowercase() }
        val contextTopics = context.topics.map { it.lowercase() }

        val ranked = filteredByCategory.asSequence()
            .filter { it.id !in excludeClipIds }
            .map { clip -> score(clip, contextKeywords, contextTopics, queryVec) }
            .toList()

        val comparator = compareByDescending<RankedSuggestion> { it.finalScore }
            .thenByDescending { it.clip.popularityScore }
            .thenBy { it.clip.id }

        val sorted = ranked.sortedWith(comparator)

        // FR-004 fallback semantics:
        //   - If at least one clip meets the 0.3 "relevant" threshold,
        //     return up to `limit` results, padding from the sorted list
        //     when fewer than `limit` clear the threshold — the UI asked
        //     for `limit` cards and the best-available completions are
        //     still the most useful filler.
        //   - If NO clip meets the threshold, fall back to the top-3 by
        //     finalScore so the UI is never empty while the library has
        //     clips.
        val aboveThreshold = sorted.filter { it.finalScore >= RELEVANT_THRESHOLD }
        val effective = if (aboveThreshold.isNotEmpty()) {
            sorted.take(limit)
        } else {
            sorted.take(minOf(FALLBACK_LIMIT, limit))
        }
        return effective
    }

    private fun score(
        clip: AudioClip,
        contextKeywordsLower: List<String>,
        contextTopicsLower: List<String>,
        queryVec: FloatArray,
    ): RankedSuggestion {
        val clipTagsLower = clip.tags.map { it.lowercase() }
        val keywordDenom = maxOf(1, contextKeywordsLower.size)
        val keywordMatches = contextKeywordsLower.count { kw ->
            clipTagsLower.any { tag -> tag == kw || tag.contains(kw) || kw.contains(tag) }
        }
        val tagBaseScore = keywordMatches.toFloat() / keywordDenom.toFloat()
        val topicBoost = if (contextTopicsLower.any { t -> clipTagsLower.any { it == t || it.contains(t) } }) 0.2f else 0f
        val tagScore = (tagBaseScore + topicBoost).coerceIn(0f, 1f)

        val clipVec = clip.embeddingVector?.toFloatArray()
        val semanticScore = if (clipVec != null && clipVec.size == queryVec.size) {
            cosineSimilarity(queryVec, clipVec)
        } else {
            0f
        }

        val finalScore = (WEIGHT_TAG * tagScore + WEIGHT_SEMANTIC * semanticScore)
            .coerceIn(0f, 1f)

        val method = when {
            semanticScore < 0.1f && tagScore > 0f -> MatchMethod.TAG_MATCH
            tagScore == 0f && semanticScore > 0f -> MatchMethod.SEMANTIC
            tagScore == 0f && semanticScore == 0f -> MatchMethod.SEMANTIC
            else -> MatchMethod.HYBRID
        }

        return RankedSuggestion(
            clip = clip,
            tagMatchScore = tagScore,
            semanticScore = semanticScore,
            finalScore = finalScore,
            matchMethod = method,
        )
    }

    companion object {
        const val WEIGHT_TAG: Float = 0.4f
        const val WEIGHT_SEMANTIC: Float = 0.6f

        /** FR-004 acceptance: score ≥ 0.3 is "relevant"; below is fallback. */
        const val RELEVANT_THRESHOLD: Float = 0.3f
        const val FALLBACK_LIMIT: Int = 3
    }
}

private fun List<Float>.toFloatArray(): FloatArray {
    val out = FloatArray(size)
    for (i in indices) out[i] = this[i]
    return out
}
