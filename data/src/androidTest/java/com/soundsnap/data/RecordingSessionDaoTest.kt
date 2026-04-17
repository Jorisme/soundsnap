package com.soundsnap.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.dao.RecordingSessionDao
import com.soundsnap.data.db.entity.RecordingSessionEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordingSessionDaoTest {

    private lateinit var db: SoundSnapDatabase
    private lateinit var dao: RecordingSessionDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SoundSnapDatabase::class.java,
        ).allowMainThreadQueries().build()
        dao = db.recordingSessionDao()
    }

    @After
    fun tearDown() = db.close()

    private fun session() = RecordingSessionEntity(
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
    )

    @Test
    fun insert_then_getById_returns_session() = runTest {
        val id = dao.insert(session())
        val fetched = dao.getById(id)
        assertNotNull(fetched)
        assertEquals(1_000L, fetched!!.startTime)
        assertEquals("nl_NL", fetched.language)
    }

    @Test
    fun deleteById_removes_session() = runTest {
        val id = dao.insert(session())
        dao.deleteById(id)
        assertNull(dao.getById(id))
    }

    @Test
    fun updateTranscript_persists_transcript() = runTest {
        val id = dao.insert(session())
        dao.updateTranscript(id, "hello world")
        assertEquals("hello world", dao.getById(id)!!.transcript)
    }

    @Test
    fun finalize_persists_endTime_and_durationMs() = runTest {
        val id = dao.insert(session())
        dao.finalize(id, endTime = 9_999L, durationMs = 8_999L)
        val fetched = dao.getById(id)!!
        assertEquals(9_999L, fetched.endTime)
        assertEquals(8_999L, fetched.durationMs)
    }
}
