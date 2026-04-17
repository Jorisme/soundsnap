package com.soundsnap

import android.app.Application
import com.soundsnap.data.library.LibraryInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class SoundSnapApplication : Application() {

    @Inject
    lateinit var libraryInitializer: LibraryInitializer

    override fun onCreate() {
        super.onCreate()
        libraryInitializer.initializeAsync()
    }
}
