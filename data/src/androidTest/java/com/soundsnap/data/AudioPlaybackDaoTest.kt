package com.soundsnap.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.TagsCodec
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.dao.AudioPlaybackDao
import com.soundsnap.data.db.dao.RecordingSessionDao
import com.soundsnap.data.db.entity.AudioClipEntity
import com.soundsnap.data.db.entity.AudioPlaybackEntity
import com.soundsnap.data.db.entity.RecordingSessionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AudioPlaybackDaoTest {

    private lateinit var db: SoundSnapDatabase
    private lateinit var playbackDao: AudioPlaybackDao
    private lateinit var clipDao: AudioClipDao
    private lateinit var sessionDao: RecordingSessionDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SoundSnapDatabase::class.java,
        ).allowMainThreadQueries().build()
        playbackDao = db.audioPlaybackDao()
        clipDao = db.audioClipDao()
        sessionDao = db.recordingSessionDao()
    }

    @After
    fun tearDown() = db.close()

    private suspend fun insertClip(title: String = "t"): Long = clipDao.insert(
        AudioClipEntity(
            id = 0L,
            title = title,
            description = null,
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

    private suspend fun insertSession(): Long = sessionDao.insert(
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

    private fun playback(
        clipId: Long,
        sessionId: Long?,
        playedAt: Long,
        source: String = "AUTO_SUGGESTION",
    ) = AudioPlaybackEntity(
        id = 0L,
        audioClipId = clipId,
        sessionId = sessionId,
        playedAt = playedAt,
        durationPlayedMs = 2_000,
        wasCompleted = true,
        userRating = 0,
        playbackSource = source,
    )

    @Test
    fun insert_and_getForSession_returns_playbacks_in_order() = runTest {
        val clipId = insertClip()
        val sessionId = insertSession()
        playbackDao.insert(playback(clipId, sessionId, playedAt = 100L))
        playbackDao.insert(playback(clipId, sessionId, playedAt = 200L))
        val forSession = playbackDao.getForSession(sessionId).first()
        assertEquals(2, forSession.size)
        assertEquals(listOf(100L, 200L), forSession.map { it.playedAt })
    }

    @Test
    fun recent_returnsNewestFirst_limited() = runTest {
        val clipId = insertClip()
        playbackDao.insert(playback(clipId, null, playedAt = 100L, source = "MANUAL_SEARCH"))
        playbackDao.insert(playback(clipId, null, playedAt = 300L, source = "FAVORITE"))
        playbackDao.insert(playback(clipId, null, playedAt = 200L, source = "HISTORY"))
        val recent = playbackDao.recent(limit = 2).first()
        assertEquals(listOf(300L, 200L), recent.map { it.playedAt })
    }
}
