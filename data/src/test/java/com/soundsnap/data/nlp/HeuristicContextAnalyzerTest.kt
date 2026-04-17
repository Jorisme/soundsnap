package com.soundsnap.data.nlp

import com.soundsnap.domain.model.EntityType
import com.soundsnap.domain.model.Polarity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.system.measureTimeMillis

/**
 * Unit tests for [HeuristicContextAnalyzer]. Uses the compiled-in
 * [DefaultNlpResources] lexicons so it runs without Android assets.
 */
class HeuristicContextAnalyzerTest {

    private val analyzer = HeuristicContextAnalyzer()

    @Test
    fun analyze_extractsKeywords_fromEnglishSentence() = runTest {
        val result = analyzer.analyze(
            "We had pizza and beer at the beach party last night",
            "en-US",
        )
        assertTrue(
            "expected >=3 keywords, got ${result.keywords}",
            result.keywords.size >= 3,
        )
        // stopwords should be filtered
        assertFalse(result.keywords.any { it in setOf("the", "and", "at", "we") })
        assertTrue(result.keywords.any { it == "pizza" })
    }

    @Test
    fun analyze_extractsKeywords_fromDutchSentence() = runTest {
        val result = analyzer.analyze(
            "We hebben een pizza en een biertje gegeten op het strand",
            "nl-NL",
        )
        assertTrue(
            "expected >=3 keywords, got ${result.keywords}",
            result.keywords.size >= 3,
        )
        assertFalse(result.keywords.any { it in setOf("de", "het", "een", "en", "op") })
        assertTrue(result.keywords.any { it == "pizza" })
    }

    @Test
    fun analyze_detectsPositiveSentiment() = runTest {
        val result = analyzer.analyze(
            "this party is awesome and amazing fantastic wonderful",
            "en-US",
        )
        assertEquals(Polarity.POSITIVE, result.sentiment.polarity)
        assertTrue(
            "expected confidence >0.4 got ${result.sentiment.confidence}",
            result.sentiment.confidence > 0.4f,
        )
    }

    @Test
    fun analyze_detectsNegativeSentiment() = runTest {
        val result = analyzer.analyze(
            "this is terrible boring disappointing awful worst",
            "en-US",
        )
        assertEquals(Polarity.NEGATIVE, result.sentiment.polarity)
    }

    @Test
    fun analyze_detectsNegativeSentiment_dutch() = runTest {
        val result = analyzer.analyze(
            "dit is vreselijk saai en verschrikkelijk",
            "nl-NL",
        )
        assertEquals(Polarity.NEGATIVE, result.sentiment.polarity)
    }

    @Test
    fun analyze_recognizesEntitiesCapitalized() = runTest {
        val result = analyzer.analyze(
            "John went to Amsterdam with Sarah for the weekend",
            "en-US",
        )
        val names = result.entities.map { it.text.lowercase() }
        assertTrue(
            "expected Amsterdam among entities, got $names",
            names.any { it.contains("amsterdam") },
        )
        val hasPlace = result.entities.any { it.type == EntityType.PLACE }
        assertTrue("expected at least one PLACE entity", hasPlace)
    }

    @Test
    fun analyze_assignsFoodTopic() = runTest {
        val result = analyzer.analyze("we had pizza and a burger", "en-US")
        assertTrue(
            "expected food in topics, got ${result.topics}",
            result.topics.contains("food"),
        )
    }

    @Test
    fun analyze_assignsPartyTopic_dutch() = runTest {
        val result = analyzer.analyze("we gaan naar een feest dansen en muziek", "nl-NL")
        assertTrue(
            "expected party in topics, got ${result.topics}",
            result.topics.contains("party"),
        )
    }

    @Test
    fun analyze_latencyUnder500ms() = runTest {
        val thirtyWordInput = buildString {
            // 30-word English segment with sentiment / topic / keywords
            append("Last Friday John and Sarah went to Amsterdam where we had amazing pizza ")
            append("and beer at a fantastic party with live music and friends dancing")
        }
        // Warm-up (first call may JIT / init regex caches).
        analyzer.analyze(thirtyWordInput, "en-US")
        val took = measureTimeMillis {
            analyzer.analyze(thirtyWordInput, "en-US")
        }
        assertTrue("expected <500ms, took ${took}ms", took < 500L)
    }

    @Test
    fun analyze_emptyText_returnsEmpty() = runTest {
        val result = analyzer.analyze("", "en-US")
        assertTrue(result.keywords.isEmpty())
        assertTrue(result.topics.isEmpty())
        assertEquals(Polarity.NEUTRAL, result.sentiment.polarity)
    }
}
