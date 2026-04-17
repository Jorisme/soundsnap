package com.soundsnap.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.TagsCodec
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.dao.FavoriteDao
import com.soundsnap.data.db.entity.AudioClipEntity
import com.soundsnap.data.db.entity.FavoriteEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoriteDaoTest {

    private lateinit var db: SoundSnapDatabase
    private lateinit var favoriteDao: FavoriteDao
    private lateinit var audioClipDao: AudioClipDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SoundSnapDatabase::class.java,
        ).allowMainThreadQueries().build()
        favoriteDao = db.favoriteDao()
        audioClipDao = db.audioClipDao()
    }

    @After
    fun tearDown() = db.close()

    private suspend fun insertClip(title: String = "t"): Long = audioClipDao.insert(
        AudioClipEntity(
            id = 0L,
            title = title,
            description = "d",
            category = "SFX",
            tags = TagsCodec.encode(listOf("tag")),
            durationMs = 1_000,
            filePath = "/$title",
            embeddingVector = null,
            popularityScore = 0.5f,
            popularityUpdatedAt = 0L,
            createdAt = 0L,
            language = "nl_NL",
            isBundled = true,
            checksum = "x",
        ),
    )

    @Test
    fun addFavorite_makes_isFavorited_true() = runTest {
        val clipId = insertClip()
        favoriteDao.addFavorite(
            FavoriteEntity(audioClipId = clipId, addedAt = 1L, userNotes = null),
        )
        assertTrue(favoriteDao.isFavorited(clipId))
    }

    @Test
    fun removeFavorite_makes_isFavorited_false() = runTest {
        val clipId = insertClip()
        favoriteDao.addFavorite(
            FavoriteEntity(audioClipId = clipId, addedAt = 1L, userNotes = null),
        )
        favoriteDao.removeFavorite(clipId)
        assertFalse(favoriteDao.isFavorited(clipId))
    }

    @Test
    fun getAll_returns_inserted_favorites() = runTest {
        val c1 = insertClip("c1")
        val c2 = insertClip("c2")
        favoriteDao.addFavorite(FavoriteEntity(audioClipId = c1, addedAt = 1L, userNotes = null))
        favoriteDao.addFavorite(FavoriteEntity(audioClipId = c2, addedAt = 2L, userNotes = null))
        val all = favoriteDao.getAll().first()
        assertEquals(2, all.size)
    }
}
