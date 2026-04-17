package com.soundsnap.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.TagsCodec
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.entity.AudioClipEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AudioClipDaoTest {

    private lateinit var db: SoundSnapDatabase
    private lateinit var dao: AudioClipDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SoundSnapDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = db.audioClipDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun clip(
        title: String = "Clip",
        category: String = "SFX",
        tags: List<String> = listOf("applause"),
        popularityScore: Float = 0.5f,
        createdAt: Long = 0L,
    ) = AudioClipEntity(
        id = 0L,
        title = title,
        description = "desc",
        category = category,
        tags = TagsCodec.encode(tags),
        durationMs = 3_000,
        filePath = "/tmp/$title.wav",
        embeddingVector = null,
        popularityScore = popularityScore,
        popularityUpdatedAt = 0L,
        createdAt = createdAt,
        language = "nl_NL",
        isBundled = true,
        checksum = "checksum-$title",
    )

    @Test
    fun insert_and_getById_returns_same_clip() = runTest {
        val inserted = clip(title = "alpha")
        val id = dao.insert(inserted)
        val fetched = dao.getById(id)
        assertNotNull(fetched)
        assertEquals("alpha", fetched!!.title)
        assertEquals(3_000, fetched.durationMs)
    }

    @Test
    fun getById_missing_returns_null() = runTest {
        assertNull(dao.getById(9_999L))
    }

    @Test
    fun searchByTag_matches_clips_with_tag() = runTest {
        dao.insert(clip(title = "a", tags = listOf("applause", "crowd")))
        dao.insert(clip(title = "b", tags = listOf("drums")))
        val hits = dao.searchByTag("applause").first()
        assertEquals(1, hits.size)
        assertEquals("a", hits[0].title)
    }

    @Test
    fun getByCategory_matches_category() = runTest {
        dao.insert(clip(title = "a", category = "SFX"))
        dao.insert(clip(title = "b", category = "MUSIC"))
        val hits = dao.getByCategory("MUSIC").first()
        assertEquals(1, hits.size)
        assertEquals("b", hits[0].title)
    }

    @Test
    fun deleteById_removes_clip() = runTest {
        val id = dao.insert(clip(title = "gone"))
        dao.deleteById(id)
        assertNull(dao.getById(id))
    }

    @Test
    fun getAll_returns_inserted_clips() = runTest {
        dao.insert(clip(title = "a"))
        dao.insert(clip(title = "b"))
        val all = dao.getAll().first()
        assertEquals(2, all.size)
        assertTrue(all.any { it.title == "a" })
        assertTrue(all.any { it.title == "b" })
    }

    @Test
    fun getPopular_returnsByPopularityDesc() = runTest {
        dao.insert(clip(title = "low", popularityScore = 0.1f))
        dao.insert(clip(title = "high", popularityScore = 0.9f))
        dao.insert(clip(title = "mid", popularityScore = 0.5f))
        val top = dao.getPopular(3).first()
        assertEquals(listOf("high", "mid", "low"), top.map { it.title })
    }
}
