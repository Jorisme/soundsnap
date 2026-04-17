package com.soundsnap.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.TagsCodec
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.dao.RecordingSessionDao
import com.soundsnap.data.db.dao.SuggestionDao
import com.soundsnap.data.db.entity.AudioClipEntity
import com.soundsnap.data.db.entity.RecordingSessionEntity
import com.soundsnap.data.db.entity.SuggestionEntity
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
class SuggestionDaoTest {

    private lateinit var db: SoundSnapDatabase
    private lateinit var suggestionDao: SuggestionDao
    private lateinit var clipDao: AudioClipDao
    private lateinit var sessionDao: RecordingSessionDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SoundSnapDatabase::class.java,
        ).allowMainThreadQueries().build()
        suggestionDao = db.suggestionDao()
        clipDao = db.audioClipDao()
        sessionDao = db.recordingSessionDao()
    }

    @After
    fun tearDown() = db.close()

    private suspend fun seedParents(): Pair<Long, Long> {
        val clipId = clipDao.insert(
            AudioClipEntity(
                id = 0L,
                title = "t",
                description = null,
                category = "SFX",
                tags = TagsCodec.encode(listOf("tag")),
                durationMs = 1_000,
                filePath = "/t",
                embeddingVector = null,
                popularityScore = 0.5f,
                popularityUpdatedAt = 0L,
                createdAt = 0L,
                language = "nl_NL",
                isBundled = true,
                checksum = "x",
            ),
        )
        val sessionId = sessionDao.insert(
            RecordingSessionEntity(
                id = 0L,
                startTime = 1_000L,
                endTime = null,
                durationMs = 0L,
                transcript = null,
                transcriptSegments = null,
                suggestionCount = 0,
                playbackCount = 0,
                notes = null,
                language = "nl_NL",
                micSensitivity = "MEDIUM",
                exported = false,
            ),
        )
        return clipId to sessionId
    }

    private fun suggestion(sessionId: Long, clipId: Long, rank: Int = 1, score: Float = 0.8f) =
        SuggestionEntity(
            id = 0L,
            sessionId = sessionId,
            audioClipId = clipId,
            rank = rank,
            suggestedAt = 1_000L * rank,
            matchScore = score,
            matchMethod = "SEMANTIC",
            wasPlayed = false,
            dismissalReason = null,
        )

    @Test
    fun insert_and_getForSession_returns_inserted_suggestions() = runTest {
        val (clipId, sessionId) = seedParents()
        suggestionDao.insert(suggestion(sessionId, clipId, rank = 1))
        suggestionDao.insert(suggestion(sessionId, clipId, rank = 2))
        val forSession = suggestionDao.getForSession(sessionId).first()
        assertEquals(2, forSession.size)
        assertEquals(listOf(1, 2), forSession.map { it.rank })
    }

    @Test
    fun markPlayed_sets_wasPlayed_true() = runTest {
        val (clipId, sessionId) = seedParents()
        val id = suggestionDao.insert(suggestion(sessionId, clipId))
        assertFalse(suggestionDao.getForSession(sessionId).first().first().wasPlayed)
        suggestionDao.markPlayed(id)
        assertTrue(suggestionDao.getForSession(sessionId).first().first().wasPlayed)
    }

    @Test
    fun dismiss_persists_dismissal_reason() = runTest {
        val (clipId, sessionId) = seedParents()
        val id = suggestionDao.insert(suggestion(sessionId, clipId))
        suggestionDao.dismiss(id, "IRRELEVANT")
        val fetched = suggestionDao.getForSession(sessionId).first().first()
        assertEquals("IRRELEVANT", fetched.dismissalReason)
    }

    @Test
    fun insert_fiveSuggestions_returnsInRankOrder_and_markPlayed_flipsWasPlayed() = runTest {
        val (clipId, sessionId) = seedParents()
        val ids = (1..5).map { rank ->
            suggestionDao.insert(suggestion(sessionId, clipId, rank = rank, score = 0.9f - 0.1f * rank))
        }
        val all = suggestionDao.getForSession(sessionId).first()
        assertEquals(5, all.size)
        assertEquals(listOf(1, 2, 3, 4, 5), all.map { it.rank })

        suggestionDao.markPlayed(ids[2])
        val afterPlay = suggestionDao.getForSession(sessionId).first()
        assertTrue(afterPlay.first { it.id == ids[2] }.wasPlayed)
        assertFalse(afterPlay.first { it.id == ids[0] }.wasPlayed)
    }
}
