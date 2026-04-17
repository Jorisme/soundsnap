package com.soundsnap.data.embedding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

class HashBucketTextEmbedderTest {

    private val embedder = HashBucketTextEmbedder()

    @Test
    fun embed_isDeterministic() {
        val a = embedder.embed("we had pizza at the party")
        val b = embedder.embed("we had pizza at the party")
        assertEquals(a.size, b.size)
        for (i in a.indices) {
            assertEquals("index $i diverged", a[i], b[i], 0f)
        }
    }

    @Test
    fun embed_vectorIsL2Normalized() {
        val vec = embedder.embed("the quick brown fox")
        val norm = l2(vec)
        assertEquals(1.0, norm, 0.01)
    }

    @Test
    fun embed_emptyString_returnsZeroVector() {
        val vec = embedder.embed("")
        assertEquals(HashBucketTextEmbedder.DIM, vec.size)
        for (v in vec) assertEquals(0f, v, 0f)
    }

    @Test
    fun embed_whitespaceOnly_returnsZeroVector() {
        val vec = embedder.embed("   \n\t  ")
        for (v in vec) assertEquals(0f, v, 0f)
    }

    @Test
    fun embed_differentTextsDiverge() {
        val a = embedder.embed("pizza beer party")
        val b = embedder.embed("accounting quarterly report")
        val cos = cosineSimilarity(a, b)
        assertTrue("expected cosine < 0.8 between unrelated texts, got $cos", cos < 0.8f)
    }

    @Test
    fun dimensionAndVersion_matchContract() {
        assertEquals(384, embedder.dimension)
        assertEquals("hash-bucket-v1-placeholder", embedder.modelVersion)
    }

    private fun l2(v: FloatArray): Double {
        var s = 0.0
        for (f in v) s += (f * f).toDouble()
        return sqrt(s)
    }
}
