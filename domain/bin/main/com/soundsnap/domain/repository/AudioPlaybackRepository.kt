package com.soundsnap.domain.repository

import com.soundsnap.domain.model.AudioPlayback
import kotlinx.coroutines.flow.Flow

/**
 * Sprint-1 scope: log a playback, list by session, list the most-recent.
 */
interface AudioPlaybackRepository {
    suspend fun insert(playback: AudioPlayback): Long
    fun getForSession(sessionId: Long): Flow<List<AudioPlayback>>
    fun recent(limit: Int): Flow<List<AudioPlayback>>
}
