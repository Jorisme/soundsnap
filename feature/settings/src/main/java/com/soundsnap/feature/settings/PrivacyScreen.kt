package com.soundsnap.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

/**
 * FR-014 Sprint 5 item 5.6 — renders the boilerplate privacy policy from
 * `assets/privacy-policy-{en,nl}.md`. The markdown is displayed as plain
 * text with minimal heading styling; we intentionally avoid a full markdown
 * renderer because the source is authored, short, and changes rarely. A
 * yellow banner tags the draft as lawyer-unreviewed per the Sprint 5
 * kickoff decision.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales.get(0) ?: Locale.getDefault()
    val assetName = if (locale.language.startsWith("nl")) "privacy-policy-nl.md" else "privacy-policy-en.md"

    var body by remember { mutableStateOf("") }
    LaunchedEffect(assetName) {
        body = runCatching {
            context.assets.open(assetName).use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
            }
        }.getOrElse { "" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.set_privacy_policy)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.set_privacy_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Boilerplate warning banner — visible until legal review.
            Surface(
                color = Color(0xFFFFF59D), // Material yellow 200
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.set_privacy_boilerplate_warning),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF5D4037),
                    )
                }
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
