package com.soundsnap.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onSessionClick: (Long) -> Unit = {},
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var sessionPendingDelete by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.hist_title)) })
        },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .semantics { testTag = "history_screen" },
        ) {
            when {
                state.isLoading -> LoadingBlock()
                state.error != null -> ErrorBanner(state.error!!)
                state.groups.isEmpty() -> EmptyBlock()
                else -> HistoryList(
                    groups = state.groups,
                    onSessionClick = onSessionClick,
                    onDeleteClick = { sessionPendingDelete = it },
                )
            }
        }
    }

    sessionPendingDelete?.let { id ->
        DeleteConfirmDialog(
            onConfirm = {
                viewModel.onDeleteSession(id)
                sessionPendingDelete = null
            },
            onDismiss = { sessionPendingDelete = null },
        )
    }
}

@Composable
private fun LoadingBlock() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyBlock() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .semantics { testTag = "history_empty" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(R.string.hist_empty_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            stringResource(R.string.hist_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Text(
        text = stringResource(R.string.hist_error_load, message),
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .semantics { testTag = "history_error" },
    )
}

@Composable
private fun HistoryList(
    groups: List<HistoryGroup>,
    onSessionClick: (Long) -> Unit,
    onDeleteClick: (Long) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .semantics { testTag = "history_list" },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        groups.forEach { group ->
            item(key = "header_${group.dayStartEpochMs}") {
                DayHeader(group.dayStartEpochMs)
            }
            items(
                items = group.sessions,
                key = { it.id },
            ) { session ->
                SessionRow(session, onSessionClick, onDeleteClick)
            }
        }
    }
}

@Composable
private fun DayHeader(dayStartEpochMs: Long) {
    val formatter = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    Text(
        text = formatter.format(Date(dayStartEpochMs)),
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SessionRow(
    session: SessionSummary,
    onClick: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .semantics { testTag = "history_row_${session.id}" },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        onClick = { onClick(session.id) },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                val timeFormatter = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }
                Text(
                    text = timeFormatter.format(Date(session.startTime)),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = stringResource(
                        R.string.hist_item_subtitle,
                        formatDuration(session.durationMs),
                        session.suggestionCount,
                        session.playbackCount,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                session.transcriptPreview?.let { preview ->
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            val desc = stringResource(R.string.hist_delete)
            IconButton(
                onClick = { onDelete(session.id) },
                modifier = Modifier.semantics {
                    testTag = "history_delete_${session.id}"
                    contentDescription = desc
                },
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
            }
        }
    }
}

@Composable
private fun DeleteConfirmDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.hist_delete_confirm_title)) },
        text = { Text(stringResource(R.string.hist_delete_confirm_body)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.hist_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.hist_cancel))
            }
        },
    )
}

@Composable
private fun formatDuration(durationMs: Long): String {
    val totalSec = (durationMs / 1_000L).toInt()
    return if (totalSec < 60) {
        stringResource(R.string.hist_item_duration_sec, totalSec)
    } else {
        stringResource(R.string.hist_item_duration_min, totalSec / 60, totalSec % 60)
    }
}
