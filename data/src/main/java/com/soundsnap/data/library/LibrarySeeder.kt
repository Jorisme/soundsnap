package com.soundsnap.data.library

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.soundsnap.data.db.Converters
import com.soundsnap.data.db.TagsCodec
import com.soundsnap.data.db.dao.AudioClipDao
import com.soundsnap.data.db.entity.AudioClipEntity
import com.soundsnap.domain.embedding.TextEmbedder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "LibrarySeeder"
private const val SEED_ASSET = "library/seed_clips.json"

private val Context.librarySeedDataStore by preferencesDataStore(name = "library_seed_flags")

/**
 * FR-003 (partial, Sprint 2): bundle a 15-clip seed manifest and populate
 * the `audio_clips` Room table on first launch.
 *
 * Sprint-3 change: every inserted row also gets an FR-004 embedding
 * computed from `title + description + tags` via the active
 * [TextEmbedder]. Rows that are already in the table without an
 * embedding get a backfill pass on boot.
 *
 * Audio files are NOT bundled in Sprint 2 — only the manifest. Playback is a
 * later sprint. The seeder is idempotent: a DataStore flag `library_seeded`
 * guards re-seeding, and insert uses `REPLACE` on the stable `id` string
 * encoded into the checksum column (Sprint-4 will replace with real hashes).
 */
@Singleton
class LibrarySeeder @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val audioClipDao: AudioClipDao,
    private val embedder: TextEmbedder,
) {

    private val seededKey = booleanPreferencesKey("library_seeded")
    private val converters = Converters()

    /** Returns the number of clips newly inserted (0 if already seeded). */
    suspend fun seedIfNeeded(): Int {
        val alreadySeeded = context.librarySeedDataStore.data
            .map { it[seededKey] ?: false }
            .first()
        if (alreadySeeded) {
            Log.d(TAG, "library_seeded=true — skipping")
            backfillEmbeddingsIfNeeded()
            reembedStaleIfNeeded()
            return 0
        }
        return seed()
    }

    /**
     * Sprint 5 item 5.2 — on the first boot AFTER the TFLite model download
     * completes, the active [TextEmbedder]'s `modelVersion` will differ
     * from every persisted row (all seeded under `hash-bucket-v1-placeholder`
     * or a prior version). Re-embed everything so the vector space stays
     * consistent for the ranking engine. Idempotent: subsequent boots
     * return 0 once all rows carry the current version.
     */
    suspend fun reembedStaleIfNeeded(): Int {
        val current = embedder.modelVersion
        val stale = audioClipDao.getClipsWithStaleEmbedding(current)
        if (stale.isEmpty()) return 0
        val now = System.currentTimeMillis()
        for (row in stale) {
            val vec = embedder.embed(embeddingSource(row))
            val bytes = converters.floatListToBytes(vec.toList()) ?: continue
            audioClipDao.updateEmbeddingWithVersion(row.id, bytes, current, now)
        }
        Log.i(TAG, "library_reembed clips=${stale.size} -> $current")
        return stale.size
    }

    /**
     * FR-014 Sprint 5 item 5.6 — wipes the `library_seeded` flag so that the
     * next call to [seedIfNeeded] re-runs the full seed. Used by the "Reset
     * app" action; safe to call at any time.
     */
    suspend fun clearSeededFlag() {
        context.librarySeedDataStore.edit { it.remove(seededKey) }
    }

    /** Force-seeds regardless of the flag. Used by tests + the initial path. */
    suspend fun seed(): Int {
        val clips = loadManifest()
        if (clips.isEmpty()) {
            Log.w(TAG, "seed manifest yielded zero clips")
            return 0
        }
        val withEmbeddings = clips.map { it.withEmbedding(embedder, converters) }
        audioClipDao.insertAll(withEmbeddings)
        context.librarySeedDataStore.edit { it[seededKey] = true }
        Log.i(TAG, "library_seeded inserted=${withEmbeddings.size}")
        return withEmbeddings.size
    }

    /**
     * Sprint-3 FR-004 carry-forward: if the DB was seeded on an older
     * build that persisted `embedding_vector = NULL`, compute and write
     * the embedding now. Idempotent: clips that already have a vector
     * are skipped.
     */
    suspend fun backfillEmbeddingsIfNeeded(): Int {
        val missing = audioClipDao.getClipsMissingEmbedding()
        if (missing.isEmpty()) return 0
        val now = System.currentTimeMillis()
        val current = embedder.modelVersion
        for (row in missing) {
            val vec = embedder.embed(embeddingSource(row))
            val bytes = converters.floatListToBytes(vec.toList()) ?: continue
            audioClipDao.updateEmbeddingWithVersion(row.id, bytes, current, now)
        }
        Log.i(TAG, "library_backfill embeddings=${missing.size} version=$current")
        return missing.size
    }

    private fun loadManifest(): List<AudioClipEntity> {
        val json = runCatching {
            context.assets.open(SEED_ASSET).use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
            }
        }.getOrElse {
            Log.e(TAG, "failed to read $SEED_ASSET", it)
            return emptyList()
        }
        return parse(json)
    }

    companion object {
        /** Exposed for unit-test coverage (no Android context needed). */
        fun parse(json: String): List<AudioClipEntity> {
            val root = runCatching { JSONObject(json) }.getOrNull() ?: return emptyList()
            val arr = root.optJSONArray("clips") ?: return emptyList()
            val now = System.currentTimeMillis()
            val out = ArrayList<AudioClipEntity>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val entity = AudioClipEntity(
                    id = 0L,
                    title = obj.optString("title"),
                    description = obj.optString("description").takeIf { it.isNotBlank() },
                    category = obj.optString("category", "SFX"),
                    tags = obj.optString("tags"),
                    durationMs = obj.optInt("duration_ms"),
                    filePath = obj.optString("file_path"),
                    embeddingVector = null,
                    popularityScore = 0.5f,
                    popularityUpdatedAt = now,
                    createdAt = now,
                    language = obj.optString("language", "en"),
                    isBundled = obj.optBoolean("is_bundled", true),
                    checksum = obj.optString("checksum"),
                )
                out += entity
            }
            return out
        }

        internal fun embeddingSource(row: AudioClipEntity): String = buildString {
            append(row.title)
            if (!row.description.isNullOrBlank()) {
                append(' ')
                append(row.description)
            }
            val tagList = TagsCodec.decode(row.tags)
            if (tagList.isNotEmpty()) {
                append(' ')
                append(tagList.joinToString(" "))
            }
        }

        private fun AudioClipEntity.withEmbedding(
            embedder: TextEmbedder,
            converters: Converters,
        ): AudioClipEntity {
            val vec = embedder.embed(embeddingSource(this))
            val bytes = converters.floatListToBytes(vec.toList())
            val now = System.currentTimeMillis()
            return copy(
                embeddingVector = bytes,
                embeddingModelVersion = embedder.modelVersion,
                popularityUpdatedAt = now,
            )
        }
    }
}
