package com.soundsnap.data.library

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.embedding.HashBucketTextEmbedder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test for the first-launch library seeder.
 *
 * Exercises the real `assets/library/seed_clips.json` manifest, the real
 * `AudioClipDao`, and a fresh in-memory Room database.
 */
@RunWith(AndroidJUnit4::class)
class LibrarySeederTest {

    private lateinit var db: SoundSnapDatabase
    private lateinit var dao: AudioClipDao
    private lateinit var seeder: LibrarySeeder

    @Before
    fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, SoundSnapDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.audioClipDao()
        seeder = LibrarySeeder(ctx, dao, HashBucketTextEmbedder())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seed_populatesAtLeast15Clips() = runTest {
        val inserted = seeder.seed()
        assertTrue("expected >= 15 clips inserted, got $inserted", inserted >= 15)
        val all = dao.getAll().first()
        assertTrue("DB should contain >= 15 clips after seed", all.size >= 15)
    }

    @Test
    fun seed_isIdempotentOnSecondInvocationViaSeedIfNeeded() = runTest {
        val inserted1 = seeder.seed()
        assertTrue(inserted1 >= 15)
        val inserted2 = seeder.seedIfNeeded()
        // Flag persists across invocations so no new rows should appear.
        val countAfter = dao.getAll().first().size
        assertTrue("second call should insert 0 via seedIfNeeded, got $inserted2", inserted2 == 0)
        assertTrue("row count stable", countAfter >= 15)
    }

    @Test
    fun seed_populatesEmbeddingVectorForEveryClip() = runTest {
        seeder.seed()
        val all = dao.getAll().first()
        assertTrue("expected >= 15 clips, got ${all.size}", all.size >= 15)
        for (row in all) {
            assertNotNull("clip ${row.title} is missing embedding_vector", row.embeddingVector)
            assertEquals(
                "clip ${row.title} embedding bytes should be 384*4=1536",
                1536,
                row.embeddingVector!!.size,
            )
        }
    }
}
