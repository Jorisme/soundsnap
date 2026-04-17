package com.soundsnap.data.library

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "LibraryInitializer"

/**
 * Kicks off the first-launch seed of the bundled audio library on a
 * background scope. Injected into `SoundSnapApplication.onCreate` so the
 * user's HomeScreen never blocks on DB IO.
 */
@Singleton
class LibraryInitializer @Inject constructor(
    private val seeder: LibrarySeeder,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun initializeAsync() {
        scope.launch {
            try {
                val inserted = seeder.seedIfNeeded()
                Log.i(TAG, "library_seed complete inserted=$inserted")
            } catch (t: Throwable) {
                Log.e(TAG, "library_seed failed", t)
            }
        }
    }
}
