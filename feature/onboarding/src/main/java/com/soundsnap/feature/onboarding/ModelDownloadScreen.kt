package com.soundsnap.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soundsnap.data.ml.ModelState

/**
 * Sprint 5 item 5.2 — first-launch download screen.
 *
 * Flow:
 *   - On first composition, kicks off [ModelDownloadViewModel.start] with
 *     the GitHub-release manifest URL + HuggingFace mirror.
 *   - While downloading, shows a progress bar and byte counter.
 *   - On hash verify, shows a spinner with "Verifying..." label.
 *   - On success, calls [onReady] so the nav graph advances.
 *   - On error, shows the error, a "Retry" button, and a "Use lite matching"
 *     skip button that calls [onSkipOffline]. The app still works on the
 *     HashBucket stopgap; the user gets worse suggestions but no blocker.
 */
@Composable
fun ModelDownloadScreen(
    manifestUrl: String,
    mirrorUrls: List<String> = emptyList(),
    onReady: () -> Unit,
    onSkipOffline: () -> Unit,
    viewModel: ModelDownloadViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(manifestUrl) {
        if (state is ModelState.NotDownloaded || state is ModelState.Error) {
            viewModel.start(manifestUrl, mirrorUrls)
        }
    }

    LaunchedEffect(state) {
        if (state is ModelState.Ready) onReady()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .semantics { testTag = "model_download_screen" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.onb_model_title),
            style = MaterialTheme.typography.headlineLarge,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onb_model_body),
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(24.dp))

        when (val current = state) {
            is ModelState.NotDownloaded -> {
                Text(stringResource(R.string.onb_model_preparing))
            }
            is ModelState.Downloading -> {
                val fraction = current.fraction
                if (fraction != null) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(
                        R.string.onb_model_progress,
                        humanBytes(current.bytesDownloaded),
                        if (current.totalBytes > 0) humanBytes(current.totalBytes) else "?",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            is ModelState.Verifying -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.onb_model_verifying))
            }
            is ModelState.Ready -> {
                Text(stringResource(R.string.onb_model_ready))
            }
            is ModelState.Error -> {
                Text(
                    text = stringResource(R.string.onb_model_error, current.message),
                    color = MaterialTheme.colorScheme.error,
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.start(manifestUrl, mirrorUrls) },
                    modifier = Modifier.semantics { testTag = "model_retry" },
                ) {
                    Text(stringResource(R.string.onb_model_retry))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSkipOffline,
                    modifier = Modifier.semantics { testTag = "model_skip" },
                ) {
                    Text(stringResource(R.string.onb_model_skip_offline))
                }
            }
        }
    }
}

private fun humanBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes.toDouble() / 1024.0
    if (kb < 1024.0) return "${"%.1f".format(kb)} KB"
    val mb = kb / 1024.0
    return "${"%.1f".format(mb)} MB"
}
