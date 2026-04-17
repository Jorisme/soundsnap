package com.soundsnap.data.nlp

import com.soundsnap.domain.analysis.ContextAnalyzer
import com.soundsnap.domain.model.ContextAnalysis
import com.soundsnap.domain.model.Entity
import com.soundsnap.domain.model.EntityType
import com.soundsnap.domain.model.Polarity
import com.soundsnap.domain.model.Sentiment
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue

/**
 * FR-002 Sprint-2 implementation: pure-Kotlin heuristic NLP.
 *
 * TensorFlow-based semantic embedding + ML sentiment/NER are deferred to a
 * later sprint. This implementation is deterministic, has no remote calls,
 * and runs in <500ms for a 30-word segment on the emulator (measured by
 * `analyze_latencyUnder500ms` in the unit-test suite).
 *
 * Lexicons default to [DefaultNlpResources] compiled-in constants so the
 * class is trivially constructible in tests. Tests inject smaller fixtures
 * by constructing the analyzer with overridden sets.
 */
@Singleton
class HeuristicContextAnalyzer(
    private val stopwordsNl: Set<String>,
    private val stopwordsEn: Set<String>,
    private val posNl: Set<String>,
    private val negNl: Set<String>,
    private val posEn: Set<String>,
    private val negEn: Set<String>,
    private val topics: Map<String, Set<String>>,
    private val placesNl: Set<String>,
    private val placesEn: Set<String>,
) : ContextAnalyzer {

    /** Production constructor — uses the compiled-in [DefaultNlpResources]. */
    @Inject
    constructor() : this(
        stopwordsNl = DefaultNlpResources.STOPWORDS_NL,
        stopwordsEn = DefaultNlpResources.STOPWORDS_EN,
        posNl = DefaultNlpResources.POS_NL,
        negNl = DefaultNlpResources.NEG_NL,
        posEn = DefaultNlpResources.POS_EN,
        negEn = DefaultNlpResources.NEG_EN,
        topics = DefaultNlpResources.TOPIC_KEYWORDS,
        placesNl = DefaultNlpResources.PLACES_NL,
        placesEn = DefaultNlpResources.PLACES_EN,
    )

    override suspend fun analyze(text: String, language: String): ContextAnalysis {
        if (text.isBlank()) return ContextAnalysis.EMPTY

        val isDutch = language.startsWith("nl", ignoreCase = true)
        val stopwords = if (isDutch) stopwordsNl else stopwordsEn
        val pos = if (isDutch) posNl else posEn
        val neg = if (isDutch) negNl else negEn
        // Place names are language-independent (Amsterdam, Paris, London).
        val places = placesNl + placesEn

        val rawTokens = tokenize(text)
        val lowerTokens = rawTokens.map { it.lowercase() }
        val contentTokens = lowerTokens.filter { it.length >= 2 && it !in stopwords }

        val keywords = extractKeywords(contentTokens)
        val entities = extractEntities(text, rawTokens, places)
        val sentiment = scoreSentiment(contentTokens, pos, neg)
        val matchedTopics = matchTopics(contentTokens)

        return ContextAnalysis(
            keywords = keywords,
            entities = entities,
            sentiment = sentiment,
            topics = matchedTopics,
            embedding = null,
        )
    }

    // ---- helpers ----

    private val splitRegex = Regex("[^\\p{L}\\p{N}]+")

    private fun tokenize(text: String): List<String> =
        splitRegex.split(text).filter { it.isNotBlank() }

    private fun extractKeywords(contentTokens: List<String>): List<String> {
        if (contentTokens.isEmpty()) return emptyList()
        val freq = HashMap<String, Int>(contentTokens.size)
        for (tok in contentTokens) freq[tok] = (freq[tok] ?: 0) + 1
        // Sort by freq desc, then alphabetically for determinism. Take top 8.
        return freq.entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(8)
            .map { it.key }
    }

    private fun extractEntities(
        originalText: String,
        rawTokens: List<String>,
        places: Set<String>,
    ): List<Entity> {
        val out = LinkedHashMap<String, Entity>()

        // 1. Places via lexicon — multi-word phrases honored by checking the text itself.
        for (place in places) {
            if (originalText.contains(place, ignoreCase = true)) {
                val key = place.lowercase()
                out.putIfAbsent(key, Entity(place, EntityType.PLACE))
            }
        }

        // 2. Capitalized token runs (PROPER_NOUN candidates). Skip sentence-starters
        //    that are also stopwords (rare — e.g. "The") and anything already matched as a place.
        val capitalizedRuns = collectCapitalizedRuns(rawTokens)
        for (phrase in capitalizedRuns) {
            val lc = phrase.lowercase()
            if (out.containsKey(lc)) continue
            // If it's a known place we missed case-insensitively, classify as PLACE.
            val matchedPlace = places.firstOrNull { it.equals(phrase, ignoreCase = true) }
            val entityType = when {
                matchedPlace != null -> EntityType.PLACE
                phrase.length > 1 && phrase.all { it.isUpperCase() } -> EntityType.ORG
                else -> EntityType.PERSON
            }
            out.putIfAbsent(lc, Entity(matchedPlace ?: phrase, entityType))
        }

        return out.values.toList()
    }

    private fun collectCapitalizedRuns(tokens: List<String>): List<String> {
        if (tokens.isEmpty()) return emptyList()
        val out = mutableListOf<String>()
        val run = mutableListOf<String>()
        fun flush() {
            if (run.isNotEmpty()) {
                out += run.joinToString(" ")
                run.clear()
            }
        }
        for (tok in tokens) {
            val starts = tok.firstOrNull()?.isUpperCase() == true
            if (starts) run += tok else flush()
        }
        flush()
        return out
    }

    private fun scoreSentiment(
        contentTokens: List<String>,
        pos: Set<String>,
        neg: Set<String>,
    ): Sentiment {
        var p = 0
        var n = 0
        for (tok in contentTokens) {
            if (tok in pos) p++
            if (tok in neg) n++
        }
        if (p == 0 && n == 0) return Sentiment(Polarity.NEUTRAL, 0f)
        val raw = (p - n).toFloat() / (p + n + 1f)
        val polarity = when {
            raw > 0.2f -> Polarity.POSITIVE
            raw < -0.2f -> Polarity.NEGATIVE
            else -> Polarity.NEUTRAL
        }
        return Sentiment(polarity, raw.absoluteValue.coerceIn(0f, 1f))
    }

    private fun matchTopics(contentTokens: List<String>): List<String> {
        if (contentTokens.isEmpty()) return emptyList()
        val tokenSet = contentTokens.toSet()
        val scored = topics.mapNotNull { (topic, kws) ->
            val hits = kws.count { it in tokenSet }
            if (hits > 0) topic to hits else null
        }
        return scored
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
            .take(3)
            .map { it.first }
    }
}
