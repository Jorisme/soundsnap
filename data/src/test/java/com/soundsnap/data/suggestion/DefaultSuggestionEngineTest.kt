package com.soundsnap.data.suggestion

import com.soundsnap.data.db.Converters
import com.soundsnap.data.embedding.HashBucketTextEmbedder
import com.soundsnap.domain.embedding.TextEmbedder
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.MatchMethod
import com.soundsnap.domain.model.Polarity
import com.soundsnap.domain.model.Sentiment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class DefaultSuggestionEngineTest {

    private val embedder: TextEmbedder = HashBucketTextEmbedder()
    private val converters = Converters()

    /**
     * The suspend `rank(...)` pulls from a DAO; for pure-Kotlin tests we
     * exercise the internal `rankInMemory` instead which takes the clip
     * list directly.
     */
    private val engine = DefaultSuggestionEngine(
        audioClipDao = FakeClipDao(),
        embedder = embedder,
    )

    private fun clip(
        id: Long,
        title: String = "clip $id",
        tags: List<String> = emptyList(),
        description: String? = null,
        popularity: Float = 0.5f,
        embeddingSource: String? = null,
    ): AudioClip {
        val source = embeddingSource ?: (title + " " + (description ?: "") + " " + tags.joinToString(" "))
        val vec = embedder.embed(source)
        return AudioClip(
            id = id,
            title = title,
            description = description,
            category = AudioCategory.SFX,
            tags = tags,
            durationMs = 2_000,
            filePath = "/p/$id",
            embeddingVector = vec.toList(),
            popularityScore = popularity,
            popularityUpdatedAt = 0L,
            createdAt = 0L,
            language = "en",
            isBundled = true,
            checksum = id.toString(),
        )
    }

    private fun context(
        keywords: List<String> = emptyList(),
        topics: List<String> = emptyList(),
    ): ContextAnalysis = ContextAnalysis(
        keywords = keywords,
        entities = emptyList(),
        sentiment = Sentiment(Polarity.NEUTRAL, 0f),
        topics = topics,
    )

    @Test
    fun rank_returnsFiveByDefault_when15ClipsAvailable() {
        val clips = (1..15).map { clip(id = it.toLong(), tags = listOf("tag$it", "party")) }
        val out = engine.rankInMemory(
            context = context(keywords = listOf("party"), topics = listOf("food")),
            clips = clips,
            excludeClipIds = emptySet(),
            limit = 5,
        )
        assertEquals(5, out.size)
    }

    @Test
    fun rank_respectsExcludeClipIds() {
        val clips = (1..15).map { clip(id = it.toLong(), tags = listOf("party")) }
        val exclude = setOf(1L, 2L, 3L, 4L, 5L)
        val out = engine.rankInMemory(
            context = context(keywords = listOf("party")),
            clips = clips,
            excludeClipIds = exclude,
            limit = 5,
        )
        assertFalse("excluded ids must not appear", out.any { it.clip.id in exclude })
    }

    @Test
    fun rank_weightsAreApplied() {
        // Clip A: perfect tag match, zero semantic (embedding override below).
        val clipA = AudioClip(
            id = 100,
            title = "A",
            description = null,
            category = AudioCategory.SFX,
            tags = listOf("pizza", "beer"),
            durationMs = 1_000,
            filePath = "/a",
            embeddingVector = FloatArray(embedder.dimension).toList(), // zero vector
            popularityScore = 0.5f,
            popularityUpdatedAt = 0L,
            createdAt = 0L,
            language = "en",
            isBundled = true,
            checksum = "a",
        )
        val ctx = context(keywords = listOf("pizza", "beer"))
        val out = engine.rankInMemory(
            context = ctx,
            clips = listOf(clipA),
            excludeClipIds = emptySet(),
            limit = 5,
        )
        assertEquals(1, out.size)
        val r = out.first()
        assertEquals(1.0f, r.tagMatchScore, 0.001f)
        assertEquals(0.0f, r.semanticScore, 0.001f)
        val expected = 0.4f * r.tagMatchScore + 0.6f * r.semanticScore
        assertEquals(expected, r.finalScore, 0.001f)
    }

    @Test
    fun rank_topicKeywordsBoostTagScore() {
        val clip = clip(id = 1, tags = listOf("food", "dinner"))
        val ctxWithTopic = context(keywords = listOf("nope"), topics = listOf("food"))
        val ctxWithoutTopic = context(keywords = listOf("nope"))
        val withTopic = engine.rankInMemory(ctxWithTopic, listOf(clip), emptySet(), 5).first()
        val withoutTopic = engine.rankInMemory(ctxWithoutTopic, listOf(clip), emptySet(), 5).first()
        assertTrue(
            "topic match should boost tag score, with=${withTopic.tagMatchScore} without=${withoutTopic.tagMatchScore}",
            withTopic.tagMatchScore > withoutTopic.tagMatchScore,
        )
    }

    @Test
    fun rank_fallbackWhenNoHighScorers_returnsTopThree() {
        // Ctx unrelated to any tags; no clip scores ≥ 0.3 yet we still get top-3.
        val clips = (1..5).map { clip(id = it.toLong(), tags = listOf("random$it")) }
        val out = engine.rankInMemory(
            context = context(keywords = listOf("completelyorthogonalzzz")),
            clips = clips,
            excludeClipIds = emptySet(),
            limit = 5,
        )
        assertEquals(3, out.size)
    }

    @Test
    fun rank_returnsEmpty_whenLibraryEmpty() {
        val out = engine.rankInMemory(
            context = context(keywords = listOf("x")),
            clips = emptyList(),
            excludeClipIds = emptySet(),
            limit = 5,
        )
        assertTrue(out.isEmpty())
    }

    @Test
    fun rank_latencyUnder500ms_with100SyntheticClips() {
        val clips = (1..100).map {
            clip(
                id = it.toLong(),
                tags = listOf("tag$it", "misc"),
                description = "clip description for number $it with some extra words",
            )
        }
        val ctx = context(keywords = listOf("misc", "tag42"), topics = listOf("food"))
        // Warmup
        engine.rankInMemory(ctx, clips, emptySet(), 5)
        val started = System.nanoTime()
        val out = engine.rankInMemory(ctx, clips, emptySet(), 5)
        val elapsedMs = (System.nanoTime() - started) / 1_000_000.0
        assertEquals(5, out.size)
        assertTrue("rank took ${elapsedMs}ms, expected < 500ms", elapsedMs < 500)
    }

    @Test
    fun rank_tieBreaksByPopularityDesc_thenIdAsc() {
        // Three clips that will produce identical scores (all same tags,
        // same embedding source) — tie-break on popularity DESC then id ASC.
        val clipLow = clip(id = 10, tags = listOf("party"), popularity = 0.1f, embeddingSource = "X")
        val clipHigh1 = clip(id = 20, tags = listOf("party"), popularity = 0.9f, embeddingSource = "X")
        val clipHigh2 = clip(id = 5, tags = listOf("party"), popularity = 0.9f, embeddingSource = "X")
        val ctx = context(keywords = listOf("party"))
        val out = engine.rankInMemory(ctx, listOf(clipLow, clipHigh1, clipHigh2), emptySet(), 5)
        val ids = out.map { it.clip.id }
        // Expected order: 5 (pop 0.9, id ASC), 20 (pop 0.9), 10 (pop 0.1)
        assertEquals(listOf(5L, 20L, 10L), ids)
    }

    @Test
    fun rank_matchMethodIsHybrid_whenBothSignalsPresent() {
        // Same text ensures the semantic query and clip embeddings overlap.
        val clip = clip(id = 1, title = "party", tags = listOf("party", "dance"))
        val ctx = context(keywords = listOf("party", "dance"))
        val out = engine.rankInMemory(ctx, listOf(clip), emptySet(), 5)
        assertEquals(1, out.size)
        val r = out.first()
        assertTrue("tag should be > 0, got ${r.tagMatchScore}", r.tagMatchScore > 0f)
        assertTrue("semantic should be > 0.1, got ${r.semanticScore}", r.semanticScore >= 0.1f)
        assertEquals(MatchMethod.HYBRID, r.matchMethod)
    }
}
