package com.soundsnap.feature.settings

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soundsnap.domain.model.AudioCategory
import com.soundsnap.domain.repository.SettingsRepository

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    privacyViewModel: PrivacyViewModel = hiltViewModel(),
    onNavigateToPrivacyPolicy: () -> Unit = {},
    onResetComplete: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val privacyStats by privacyViewModel.stats.collectAsStateWithLifecycle()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.set_title), style = MaterialTheme.typography.headlineLarge)

        Text(stringResource(R.string.set_language), style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.language == "nl",
                onClick = { viewModel.setLanguage("nl") },
                label = { Text(stringResource(R.string.set_lang_dutch)) },
            )
            FilterChip(
                selected = state.language == "en",
                onClick = { viewModel.setLanguage("en") },
                label = { Text(stringResource(R.string.set_lang_english)) },
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(stringResource(R.string.set_mic_sensitivity), style = MaterialTheme.typography.titleLarge)
        Slider(
            value = state.micSensitivity,
            onValueChange = viewModel::setMicSensitivity,
            valueRange = 0f..1f,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.set_percent, (state.micSensitivity * 100).toInt()),
            modifier = Modifier.align(Alignment.End),
        )

        Spacer(Modifier.height(8.dp))

        Text(stringResource(R.string.set_playback_volume), style = MaterialTheme.typography.titleLarge)
        Slider(
            value = state.volume,
            onValueChange = viewModel::setVolume,
            valueRange = 0f..1f,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.set_percent, (state.volume * 100).toInt()),
            modifier = Modifier.align(Alignment.End),
        )

        Spacer(Modifier.height(8.dp))

        // FR-011 Sprint 5 item 5.4 — category filter chips. Empty selection
        // means "show all categories" (VM contract: empty set == no filter).
        Text(stringResource(R.string.set_category_filters), style = MaterialTheme.typography.titleLarge)
        Text(
            stringResource(R.string.set_category_filters_hint),
            style = MaterialTheme.typography.bodySmall,
        )
        val categories = remember { AudioCategory.entries.toList() }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            categories.forEach { cat ->
                val selected = cat in state.categoryFilters
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.toggleCategoryFilter(cat) },
                    label = { Text(labelFor(cat)) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // FR-009 Sprint 5 item 5.4 — auto-stop minutes.
        Text(stringResource(R.string.set_auto_stop), style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsRepository.ALLOWED_AUTO_STOP_MINUTES.sorted().forEach { minutes ->
                FilterChip(
                    selected = state.autoStopMinutes == minutes,
                    onClick = { viewModel.setAutoStopMinutes(minutes) },
                    label = { Text(stringResource(R.string.set_auto_stop_minutes, minutes)) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // FR-013 Sprint 5 item 5.5 — mic permission row.
        MicPermissionRow()

        Spacer(Modifier.height(8.dp))

        // FR-014 Sprint 5 item 5.6 — "Your data" privacy panel.
        YourDataSection(
            stats = privacyStats,
            onClearTranscripts = { privacyViewModel.clearTranscripts() },
            onResetApp = { privacyViewModel.resetApp(onResetComplete) },
            onPrivacyPolicy = onNavigateToPrivacyPolicy,
        )
    }
}

@Composable
private fun YourDataSection(
    stats: com.soundsnap.domain.model.YourDataStats,
    onClearTranscripts: () -> Unit,
    onResetApp: () -> Unit,
    onPrivacyPolicy: () -> Unit,
) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    Text(stringResource(R.string.set_your_data), style = MaterialTheme.typography.titleLarge)
    Text(
        stringResource(R.string.set_on_device_notice),
        style = MaterialTheme.typography.bodyMedium,
    )
    Text(stringResource(R.string.set_stat_sessions, stats.sessionCount))
    Text(
        stringResource(
            R.string.set_stat_transcript_size,
            formatBytes(context, stats.transcriptBytes),
        ),
    )
    Text(stringResource(R.string.set_stat_favorites, stats.favoritesCount))
    Text(stringResource(R.string.set_stat_clips, stats.clipsCachedCount))

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { showClearDialog = true }) {
            Text(stringResource(R.string.set_clear_transcripts))
        }
        OutlinedButton(onClick = { showResetDialog = true }) {
            Text(stringResource(R.string.set_reset_app))
        }
    }
    OutlinedButton(onClick = onPrivacyPolicy) {
        Text(stringResource(R.string.set_privacy_policy))
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.set_clear_transcripts_title)) },
            text = { Text(stringResource(R.string.set_clear_transcripts_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showClearDialog = false
                    onClearTranscripts()
                }) {
                    Text(stringResource(R.string.set_clear_transcripts_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.set_cancel))
                }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.set_reset_app_title)) },
            text = { Text(stringResource(R.string.set_reset_app_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetApp()
                }) {
                    Text(stringResource(R.string.set_reset_app_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(stringResource(R.string.set_cancel))
                }
            },
        )
    }
}

/**
 * Settings row that shows the current RECORD_AUDIO status and a button that
 * either launches the system prompt, re-requests after a deny, or deep-links
 * to app settings when the user has permanently denied. The row re-checks
 * its state on lifecycle ON_RESUME so a user who granted via system settings
 * sees the "Granted" label immediately on return.
 */
@Composable
private fun MicPermissionRow() {
    val context = LocalContext.current
    val activity = context as? Activity
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var hasAttempted by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { result ->
        granted = result
        hasAttempted = true
        if (!result && activity != null) {
            val canAskAgain = ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.RECORD_AUDIO,
            )
            permanentlyDenied = !canAskAgain
        } else if (result) {
            permanentlyDenied = false
        }
    }

    // Re-check permission state whenever the screen resumes (e.g. after the
    // user granted via system settings and navigated back).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO,
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) permanentlyDenied = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Text(stringResource(R.string.set_mic_permission), style = MaterialTheme.typography.titleLarge)
    Text(
        stringResource(
            if (granted) R.string.set_mic_perm_granted else R.string.set_mic_perm_denied,
        ),
        style = MaterialTheme.typography.bodyLarge,
    )
    if (!granted) {
        OutlinedButton(
            onClick = {
                if (permanentlyDenied) {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                } else {
                    launcher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
        ) {
            Text(
                stringResource(
                    when {
                        permanentlyDenied -> R.string.set_mic_perm_open_settings
                        hasAttempted -> R.string.set_mic_perm_retry
                        else -> R.string.set_mic_perm_request
                    },
                ),
            )
        }
    }
}

@Composable
private fun labelFor(category: AudioCategory): String = stringResource(
    when (category) {
        AudioCategory.MUSIC -> R.string.set_cat_music
        AudioCategory.QUOTE -> R.string.set_cat_quote
        AudioCategory.SFX -> R.string.set_cat_sfx
        AudioCategory.MEME -> R.string.set_cat_meme
    },
)
