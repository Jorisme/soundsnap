package com.soundsnap.domain.model

/**
 * Output of the NLP context analyzer (FR-002). Runs fully on-device; the
 * `embedding` field is null in Sprint 2 and populated by a later sprint
 * when on-device embedding models are wired in.
 */
data class ContextAnalysis(
    val keywords: List<String>,
    val entities: List<Entity>,
    val sentiment: Sentiment,
    val topics: List<String>,
    val embedding: FloatArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ContextAnalysis) return false
        if (keywords != other.keywords) return false
        if (entities != other.entities) return false
        if (sentiment != other.sentiment) return false
        if (topics != other.topics) return false
        if (embedding == null && other.embedding == null) return true
        if (embedding == null || other.embedding == null) return false
        return embedding.contentEquals(other.embedding)
    }

    override fun hashCode(): Int {
        var result = keywords.hashCode()
        result = 31 * result + entities.hashCode()
        result = 31 * result + sentiment.hashCode()
        result = 31 * result + topics.hashCode()
        result = 31 * result + (embedding?.contentHashCode() ?: 0)
        return result
    }

    companion object {
        val EMPTY = ContextAnalysis(
            keywords = emptyList(),
            entities = emptyList(),
            sentiment = Sentiment(Polarity.NEUTRAL, 0f),
            topics = emptyList(),
            embedding = null,
        )
    }
}

data class Entity(
    val text: String,
    val type: EntityType,
)

enum class EntityType { PERSON, PLACE, ORG, OTHER }

data class Sentiment(
    val polarity: Polarity,
    val confidence: Float,
)

enum class Polarity { POSITIVE, NEGATIVE, NEUTRAL }
