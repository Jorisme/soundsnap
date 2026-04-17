package com.soundsnap.domain.repository

import com.soundsnap.domain.model.YourDataStats
import kotlinx.coroutines.flow.Flow

/**
 * FR-014 Sprint 5 item 5.6 — source of truth for the "Your data" privacy
 * panel. Implementations must be side-effect free on read and only mutate
 * state when [clearTranscripts] / [resetApp] are called.
 */
interface PrivacyRepository {
    /**
     * Streams the current on-device data footprint. Re-emits whenever any
     * underlying table count changes so the panel stays live.
     */
    fun observeStats(): Flow<YourDataStats>

    /**
     * "Clear transcripts" action. Removes every recording_sessions row; the
     * FK cascade also removes the derived suggestions. Favorites and cached
     * clips are preserved.
     */
    suspend fun clearTranscripts()

    /**
     * "Reset app" action. Clears every table, re-seeds the audio-clip
     * library, and wipes the library-seeded flag so the next launch lands
     * on a factory-fresh database. Callers should also navigate back to
     * onboarding after this returns.
     */
    suspend fun resetApp()
}
