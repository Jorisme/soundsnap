package com.soundsnap.feature.recording

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soundsnap.domain.model.Polarity

/** Sprint-3 debug-only intent action. Gated by `FLAG_DEBUGGABLE` in the app info. */
private const val DEBUG_INJECT_ACTION = "com.soundsnap.DEBUG_INJECT_TRANSCRIPT"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit = {},
    viewModel: HomeScreenViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // FR-009 Sprint 5 item 5.3b — one-shot warning toast + "Continue?" dialog.
    val autoStopWarning = stringResource(R.string.rec_autostop_warning)
    LaunchedEffect(state.autoStopWarningPending) {
        if (state.autoStopWarningPending) {
            Toast.makeText(context, autoStopWarning, Toast.LENGTH_LONG).show()
            viewModel.onAutoStopWarningShown()
        }
    }

    // FR-013 Sprint 5 item 5.5 — runtime permission + rationale modal.
    //
    // State lives in the Composable (not the VM) because all three read paths —
    // `checkSelfPermission`, `shouldShowRequestPermissionRationale`, and the
    // system settings deep-link Intent — are Activity-bound, not domain logic.
    // The VM already exposes `permissionDenied` via [onPermissionResult] and
    // that's enough for the error banner below the record button.
    var rationaleVisible by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }
    var hasAttempted by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onPermissionResult(granted)
        hasAttempted = true
        if (granted) {
            rationaleVisible = false
            permanentlyDenied = false
            viewModel.onRecordTap()
        } else {
            val activity = context as? Activity
            val canAskAgain = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.RECORD_AUDIO)
            } ?: true
            // First deny → canAskAgain == true (rationale should be shown).
            // User checked "Don't ask again" → canAskAgain == false AFTER at
            // least one attempt. Before the first attempt, canAskAgain is also
            // false on some devices — that's why we gate on `hasAttempted`.
            permanentlyDenied = !canAskAgain
            rationaleVisible = true
        }
    }

    // Sprint-3 debug hook. Enabled only when the app was built with
    // `debuggable=true` (ApplicationInfo.FLAG_DEBUGGABLE). Listens for
    //   adb shell am broadcast -a com.soundsnap.DEBUG_INJECT_TRANSCRIPT --es text "..."
    // so end-to-end verification can script transcripts without speaking
    // into the emulator microphone.
    val isDebuggable = remember(context) {
        (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
    if (isDebuggable) {
        DisposableEffect(viewModel) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context, intent: Intent) {
                    if (intent.action != DEBUG_INJECT_ACTION) return
                    val text = intent.getStringExtra("text")?.takeIf { it.isNotBlank() } ?: return
                    val language = intent.getStringExtra("language") ?: "nl-NL"
                    viewModel.debugInjectTranscript(text, language)
                }
            }
            val filter = IntentFilter(DEBUG_INJECT_ACTION)
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                context.registerReceiver(receiver, filter)
            }
            onDispose { runCatching { context.unregisterReceiver(receiver) } }
        }
    }

    fun requestOrRecord() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.onPermissionResult(true)
            viewModel.onRecordTap()
        } else {
            // FR-013: show rationale modal BEFORE the system prompt. The
            // modal's "Allow access" button launches the system prompt; on
            // deny the modal stays up with "Try again" (or swaps to "Open
            // system settings" if permanently denied).
            rationaleVisible = true
        }
    }

    fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.rec_home_title)) }) },
    ) { padding: PaddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
                .semantics { testTag = "home_screen" },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            TranscriptPanel(state)
            Spacer(Modifier.height(24.dp))
            RecordButton(
                isRecording = state.isRecording,
                onTap = ::requestOrRecord,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (state.isRecording) {
                    stringResource(R.string.rec_tap_to_stop)
                } else {
                    stringResource(R.string.rec_tap_to_record)
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            state.error?.let { err ->
                Spacer(Modifier.height(12.dp))
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { testTag = "home_error" },
                )
            }
            Spacer(Modifier.height(24.dp))
            ContextChips(state)
            Spacer(Modifier.height(16.dp))
            SuggestionList(
                state = state,
                onPlay = viewModel::onPlaySuggestion,
                onBookmark = viewModel::onBookmarkSuggestion,
            )
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FloatingActionButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier.semantics { testTag = "fab_search" },
                ) { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.rec_fab_search)) }
                FloatingActionButton(
                    onClick = onNavigateToFavorites,
                    modifier = Modifier.semantics { testTag = "fab_favorites" },
                ) { Icon(Icons.Filled.Favorite, contentDescription = stringResource(R.string.rec_fab_favorites)) }
                FloatingActionButton(
                    onClick = onNavigateToHistory,
                    modifier = Modifier.semantics { testTag = "fab_history" },
                ) { Icon(Icons.Filled.History, contentDescription = stringResource(R.string.rec_fab_history)) }
                FloatingActionButton(
                    onClick = onNavigateToSettings,
                    modifier = Modifier.semantics { testTag = "fab_settings" },
                ) { Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.rec_fab_settings)) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (state.autoStopPromptVisible) {
        AlertDialog(
            onDismissRequest = { /* non-dismissable — user must pick Extend or Stop */ },
            title = { Text(stringResource(R.string.rec_autostop_prompt_title)) },
            text = { Text(stringResource(R.string.rec_autostop_prompt_body)) },
            confirmButton = {
                TextButton(onClick = { viewModel.onAutoStopExtend() }) {
                    Text(stringResource(R.string.rec_autostop_extend))
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onAutoStopPromptStop() }) {
                    Text(stringResource(R.string.rec_autostop_stop))
                }
            },
        )
    }

    // FR-013 Sprint 5 item 5.5 — permission rationale modal.
    if (rationaleVisible) {
        AlertDialog(
            onDismissRequest = { rationaleVisible = false },
            title = { Text(stringResource(R.string.rec_perm_title)) },
            text = {
                Text(
                    if (permanentlyDenied) {
                        stringResource(R.string.rec_perm_permanent_body)
                    } else {
                        stringResource(R.string.rec_perm_body)
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (permanentlyDenied) {
                            rationaleVisible = false
                            openAppSettings()
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.semantics { testTag = "perm_primary" },
                ) {
                    Text(
                        stringResource(
                            when {
                                permanentlyDenied -> R.string.rec_perm_open_settings
                                hasAttempted -> R.string.rec_perm_try_again
                                else -> R.string.rec_perm_allow
                            },
                        ),
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { rationaleVisible = false }) {
                    Text(stringResource(R.string.rec_perm_not_now))
                }
            },
        )
    }
}

@Composable
private fun TranscriptPanel(state: HomeUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = "transcript_panel" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            !state.isRecording && state.liveTranscript.isBlank() -> {
                Text(
                    text = stringResource(R.string.rec_waiting_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.rec_waiting_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            else -> {
                val listening = stringResource(R.string.rec_listening)
                val shown = buildString {
                    append(state.liveTranscript)
                    if (state.currentPartial.isNotBlank()) {
                        if (isNotEmpty() && !endsWith(" ")) append(' ')
                        append(state.currentPartial)
                    }
                }.ifBlank { listening }
                Text(
                    text = shown,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.semantics { testTag = "transcript_text" },
                )
            }
        }
    }
}

@Composable
private fun SuggestionList(
    state: HomeUiState,
    onPlay: (SuggestionCardUi) -> Unit,
    onBookmark: (SuggestionCardUi) -> Unit,
) {
    if (state.suggestions.isEmpty()) return
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .semantics { testTag = "suggestion_list" },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items(
            items = state.suggestions.take(5),
            key = { it.suggestionId.takeIf { id -> id != 0L } ?: it.clipId },
        ) { card ->
            val isPlaying = state.playingClipId == card.clipId
            SuggestionCard(
                state = card,
                onPlay = onPlay,
                onBookmark = onBookmark,
                isPlaying = isPlaying,
                progress = if (isPlaying) state.playbackProgress else 0f,
            )
        }
    }
}

@Composable
private fun ContextChips(state: HomeUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = "context_chips" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.sentiment != null) {
            AssistChip(
                onClick = {},
                label = { Text(state.sentiment.chipLabel()) },
                modifier = Modifier.semantics { testTag = "sentiment_chip" },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = state.sentiment.chipColor(),
                ),
            )
        }
        if (state.detectedKeywords.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.detectedKeywords.take(5).forEach { keyword ->
                    AssistChip(
                        onClick = {},
                        label = { Text(keyword) },
                        modifier = Modifier.semantics { testTag = "keyword_chip_$keyword" },
                    )
                }
            }
        }
        if (state.topics.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.topics.take(3).forEach { topic ->
                    AssistChip(
                        onClick = {},
                        label = { Text("#$topic") },
                        modifier = Modifier.semantics { testTag = "topic_chip_$topic" },
                    )
                }
            }
        }
    }
}

@Composable
private fun Polarity.chipLabel(): String = stringResource(
    when (this) {
        Polarity.POSITIVE -> R.string.rec_polarity_positive
        Polarity.NEGATIVE -> R.string.rec_polarity_negative
        Polarity.NEUTRAL -> R.string.rec_polarity_neutral
    },
)

@Composable
private fun Polarity.chipColor(): Color = when (this) {
    Polarity.POSITIVE -> Color(0xFFB9F6CA)
    Polarity.NEGATIVE -> Color(0xFFFFCDD2)
    Polarity.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant
}

@Composable
private fun RecordButton(isRecording: Boolean, onTap: () -> Unit) {
    val pulseScale: Float = if (isRecording) {
        val transition = rememberInfiniteTransition(label = "rec_pulse")
        val raw by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "rec_pulse_scale",
        )
        raw
    } else {
        1f
    }
    val bg = if (isRecording) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary
    val fg = if (isRecording) Color.White else MaterialTheme.colorScheme.onPrimary
    Surface(
        modifier = Modifier
            .size(96.dp)
            .scale(pulseScale)
            .clip(CircleShape)
            .clickable(onClick = onTap)
            .semantics { role = Role.Button; testTag = "record_button" },
        color = bg,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                contentDescription = if (isRecording) {
                    stringResource(R.string.rec_stop_recording)
                } else {
                    stringResource(R.string.rec_start_recording)
                },
                tint = fg,
            )
        }
    }
}
