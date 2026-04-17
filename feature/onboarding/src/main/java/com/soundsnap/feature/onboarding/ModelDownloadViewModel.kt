package com.soundsnap.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.data.ml.ModelDownloader
import com.soundsnap.data.ml.ModelState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Sprint 5 item 5.2 — drives `ModelDownloadScreen`. Wraps the
 * singleton [ModelDownloader] so the UI observes the same state flow
 * regardless of which screen launched the download.
 *
 * The manifest + mirror URLs are passed in from the screen rather than
 * hard-coded here so UI tests can point at a fake MockWebServer.
 */
@HiltViewModel
class ModelDownloadViewModel @Inject constructor(
    private val downloader: ModelDownloader,
) : ViewModel() {

    val state: StateFlow<ModelState> = downloader.state

    /**
     * Triggers the download. Safe to call while a download is already in
     * flight — [ModelDownloader.ensureModel] collapses concurrent callers
     * via a Mutex.
     */
    fun start(manifestUrl: String, mirrorUrls: List<String> = emptyList()) {
        viewModelScope.launch { downloader.ensureModel(manifestUrl, mirrorUrls) }
    }
}
