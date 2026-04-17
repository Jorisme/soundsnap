package com.soundsnap.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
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
    }
}
