package com.soundsnap.data.mapper

import com.soundsnap.data.db.Converters
import com.soundsnap.data.db.TagsCodec
import com.soundsnap.data.db.entity.AudioClipEntity
import com.soundsnap.data.db.entity.AudioPlaybackEntity
import com.soundsnap.data.db.entity.FavoriteEntity
import com.soundsnap.data.db.entity.RecordingSessionEntity
import com.soundsnap.data.db.entity.SuggestionEntity
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.model.AudioPlayback
import com.soundsnap.domain.model.Favorite
import com.soundsnap.domain.model.MatchMethod
import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.PlaybackSource
import com.soundsnap.domain.model.RecordingSession
import com.soundsnap.domain.model.Suggestion

private val converters = Converters()

// ── AudioClip ────────────────────────────────────────────────────────────────

fun AudioClipEntity.toDomain(): AudioClip = AudioClip(
    id = id,
    title = title,
    description = description,
    category = AudioCategory.fromRaw(category),
    tags = TagsCodec.decode(tags),
    durationMs = durationMs,
    filePath = filePath,
    embeddingVector = converters.bytesToFloatList(embeddingVector),
    popularityScore = popularityScore,
    popularityUpdatedAt = popularityUpdatedAt,
    createdAt = createdAt,
    language = language,
    isBundled = isBundled,
    checksum = checksum,
)

fun AudioClip.toEntity(): AudioClipEntity = AudioClipEntity(
    id = id,
    title = title,
    description = description,
    category = category.name,
    tags = TagsCodec.encode(tags),
    durationMs = durationMs,
    filePath = filePath,
    embeddingVector = converters.floatListToBytes(embeddingVector),
    popularityScore = popularityScore,
    popularityUpdatedAt = popularityUpdatedAt,
    createdAt = createdAt,
    language = language,
    isBundled = isBundled,
    checksum = checksum,
)

// ── RecordingSession ─────────────────────────────────────────────────────────

fun RecordingSessionEntity.toDomain(): RecordingSession = RecordingSession(
    id = id,
    startTime = startTime,
    endTime = endTime,
    durationMs = durationMs,
    transcript = transcript,
    transcriptSegments = transcriptSegments,
    suggestionCount = suggestionCount,
    playbackCount = playbackCount,
    notes = notes,
    language = language,
    micSensitivity = MicSensitivity.fromRaw(micSensitivity),
    exported = exported,
)

fun RecordingSession.toEntity(): RecordingSessionEntity = RecordingSessionEntity(
    id = id,
    startTime = startTime,
    endTime = endTime,
    durationMs = durationMs,
    transcript = transcript,
    transcriptSegments = transcriptSegments,
    suggestionCount = suggestionCount,
    playbackCount = playbackCount,
    notes = notes,
    language = language,
    micSensitivity = micSensitivity.name,
    exported = exported,
)

// ── Favorite ─────────────────────────────────────────────────────────────────

fun FavoriteEntity.toDomain(): Favorite = Favorite(
    id = id,
    audioClipId = audioClipId,
    addedAt = addedAt,
    userNotes = userNotes,
    playbackCount = playbackCount,
)

fun Favorite.toEntity(): FavoriteEntity = FavoriteEntity(
    id = id,
    audioClipId = audioClipId,
    addedAt = addedAt,
    userNotes = userNotes,
    playbackCount = playbackCount,
)

// ── Suggestion ───────────────────────────────────────────────────────────────

fun SuggestionEntity.toDomain(): Suggestion = Suggestion(
    id = id,
    sessionId = sessionId,
    audioClipId = audioClipId,
    rank = rank,
    suggestedAt = suggestedAt,
    matchScore = matchScore,
    matchMethod = MatchMethod.fromRaw(matchMethod),
    wasPlayed = wasPlayed,
    dismissalReason = dismissalReason,
)

fun Suggestion.toEntity(): SuggestionEntity = SuggestionEntity(
    id = id,
    sessionId = sessionId,
    audioClipId = audioClipId,
    rank = rank,
    suggestedAt = suggestedAt,
    matchScore = matchScore,
    matchMethod = matchMethod.name,
    wasPlayed = wasPlayed,
    dismissalReason = dismissalReason,
)

// ── AudioPlayback ────────────────────────────────────────────────────────────

fun AudioPlaybackEntity.toDomain(): AudioPlayback = AudioPlayback(
    id = id,
    audioClipId = audioClipId,
    sessionId = sessionId,
    playedAt = playedAt,
    durationPlayedMs = durationPlayedMs,
    wasCompleted = wasCompleted,
    userRating = userRating,
    playbackSource = PlaybackSource.fromRaw(playbackSource),
)

fun AudioPlayback.toEntity(): AudioPlaybackEntity = AudioPlaybackEntity(
    id = id,
    audioClipId = audioClipId,
    sessionId = sessionId,
    playedAt = playedAt,
    durationPlayedMs = durationPlayedMs,
    wasCompleted = wasCompleted,
    userRating = userRating,
    playbackSource = playbackSource.name,
)
