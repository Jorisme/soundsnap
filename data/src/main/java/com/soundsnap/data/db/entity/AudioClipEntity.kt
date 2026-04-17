package com.soundsnap.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room entity for `audio_clips` (blueprint §7.1).
 *
 * Tags are stored as a CSV string for substring-search; `embedding_vector` is
 * a little-endian float32 array (384-dim, ~1.5 KB) — see `Converters`.
 */
@Entity(
    tableName = "audio_clips",
    indices = [
        Index(value = ["title"]),
        Index(value = ["category"]),
        Index(value = ["tags"]),
        Index(value = ["popularity_score"], orders = [Index.Order.DESC]),
        Index(value = ["created_at"], orders = [Index.Order.DESC]),
        Index(value = ["is_bundled"]),
    ],
)
data class AudioClipEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "tags")
    val tags: String,

    @ColumnInfo(name = "duration_ms")
    val durationMs: Int,

    @ColumnInfo(name = "file_path")
    val filePath: String,

    @ColumnInfo(name = "embedding_vector")
    val embeddingVector: ByteArray?,

    /**
     * Sprint 5 item 5.1 — opaque id of the embedder that produced
     * [embeddingVector]. `"hash-bucket-v1-placeholder"` marks rows that
     * predate the TFLite embedder; callers detect the mismatch and
     * re-embed on the next library sync. Defaulting to the stopgap
     * value keeps existing Sprint-1..4 rows valid after the schema bump.
     */
    @ColumnInfo(name = "embedding_model_version", defaultValue = "hash-bucket-v1-placeholder")
    val embeddingModelVersion: String = "hash-bucket-v1-placeholder",

    @ColumnInfo(name = "popularity_score", defaultValue = "0.5")
    val popularityScore: Float = 0.5f,

    @ColumnInfo(name = "popularity_updated_at")
    val popularityUpdatedAt: Long,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "language")
    val language: String,

    @ColumnInfo(name = "is_bundled")
    val isBundled: Boolean,

    @ColumnInfo(name = "checksum")
    val checksum: String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AudioClipEntity) return false
        return id == other.id &&
            title == other.title &&
            description == other.description &&
            category == other.category &&
            tags == other.tags &&
            durationMs == other.durationMs &&
            filePath == other.filePath &&
            (embeddingVector?.contentEquals(other.embeddingVector) ?: (other.embeddingVector == null)) &&
            embeddingModelVersion == other.embeddingModelVersion &&
            popularityScore == other.popularityScore &&
            popularityUpdatedAt == other.popularityUpdatedAt &&
            createdAt == other.createdAt &&
            language == other.language &&
            isBundled == other.isBundled &&
            checksum == other.checksum
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + (description?.hashCode() ?: 0)
        result = 31 * result + category.hashCode()
        result = 31 * result + tags.hashCode()
        result = 31 * result + durationMs
        result = 31 * result + filePath.hashCode()
        result = 31 * result + (embeddingVector?.contentHashCode() ?: 0)
        result = 31 * result + embeddingModelVersion.hashCode()
        result = 31 * result + popularityScore.hashCode()
        result = 31 * result + popularityUpdatedAt.hashCode()
        result = 31 * result + createdAt.hashCode()
        result = 31 * result + language.hashCode()
        result = 31 * result + isBundled.hashCode()
        result = 31 * result + checksum.hashCode()
        return result
    }
}
