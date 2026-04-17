package com.soundsnap.feature.recording

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Debug-only event bus for injecting a canned transcript into the
 * recording pipeline without speaking into the emulator mic.
 *
 * The production STT path is entirely unaffected — this object is only
 * emitted to from `MainActivity`'s `BroadcastReceiver` when the app is
 * running as `BuildConfig.DEBUG`, and is consumed by
 * [HomeScreenViewModel] which forwards the payload to
 * [HomeScreenViewModel.debugInjectTranscript].
 *
 * Using a module-singleton `object` here rather than Hilt-scoped is
 * deliberate: the receiver runs at Application scope but the VM lives in
 * the NavGraph, so a process-global `SharedFlow` with `extraBufferCapacity`
 * is the lightest coupling.
 *
 * Do NOT expose this from release builds.
 */
object DebugTranscriptBus {

    private val _events = MutableSharedFlow<String>(
        replay = 0,
        extraBufferCapacity = 16,
    )
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun inject(text: String) {
        _events.tryEmit(text)
    }
}
