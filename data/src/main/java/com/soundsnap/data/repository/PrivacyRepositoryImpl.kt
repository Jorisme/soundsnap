package com.soundsnap.data.repository

import com.soundsnap.data.db.SoundSnapDatabase
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.dao.FavoriteDao
import com.soundsnap.data.db.dao.RecordingSessionDao
import com.soundsnap.data.library.LibrarySeeder
import com.soundsnap.domain.model.YourDataStats
import com.soundsnap.domain.repository.PrivacyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FR-014 Sprint 5 item 5.6 — privacy surface data access. Owns the
 * count/sum Flows for "Your data" plus the destructive clear/reset actions.
 *
 * [clearTranscripts] deletes `recording_sessions`; the entity's foreign
 * keys cascade to `suggestions`, keeping the database consistent. Favorites
 * and cached audio clips are preserved.
 *
 * [resetApp] calls [SoundSnapDatabase.clearAllTables] which respects every
 * foreign key, then wipes the library-seeded DataStore flag so the next
 * [LibrarySeeder.seedIfNeeded] repopulates the catalog from assets.
 */
@Singleton
class PrivacyRepositoryImpl @Inject constructor(
    private val database: SoundSnapDatabase,
    private val recordingSessionDao: RecordingSessionDao,
    private val favoriteDao: FavoriteDao,
    private val audioClipDao: AudioClipDao,
    private val librarySeeder: LibrarySeeder,
) : PrivacyRepository {

    override fun observeStats(): Flow<YourDataStats> = combine(
        recordingSessionDao.observeCount(),
        recordingSessionDao.observeTranscriptBytes(),
        favoriteDao.observeCount(),
        audioClipDao.observeCount(),
    ) { sessions, bytes, favorites, clips ->
        YourDataStats(
            sessionCount = sessions,
            transcriptBytes = bytes,
            favoritesCount = favorites,
            clipsCachedCount = clips,
        )
    }

    override suspend fun clearTranscripts() {
        withContext(Dispatchers.IO) {
            recordingSessionDao.deleteAll()
        }
    }

    override suspend fun resetApp() {
        withContext(Dispatchers.IO) {
            database.clearAllTables()
            librarySeeder.clearSeededFlag()
            librarySeeder.seedIfNeeded()
        }
    }
}
