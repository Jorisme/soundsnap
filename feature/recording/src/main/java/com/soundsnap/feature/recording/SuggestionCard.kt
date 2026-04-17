package com.soundsnap.feature.recording

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import com.soundsnap.domain.model.AudioCategory

/**
 * FR-005 suggestion card.
 *
 * Rendering contract:
 *   - Collapsed row: category icon, title, duration, match-score chip.
 *   - Expanded tap: reveals ▶ Play and ♡ Bookmark (both ≥48dp touch targets).
 *   - Tiny 8-bar waveform placeholder (real waveform arrives with
 *     FR-006 playback in Sprint 4).
 *   - TalkBack: every tappable surface has `contentDescription`.
 */
@Composable
fun SuggestionCard(
    state: SuggestionCardUi,
    onPlay: (SuggestionCardUi) -> Unit,
    onBookmark: (SuggestionCardUi) -> Unit,
    onExpand: (SuggestionCardUi) -> Unit = {},
    isPlaying: Boolean = false,
    progress: Float = 0f,
    modifier: Modifier = Modifier,
) {
    var expanded by remember(state.suggestionId) { mutableStateOf(false) }
    val icon: ImageVector = when (state.category) {
        AudioCategory.MUSIC -> Icons.Filled.MusicNote
        AudioCategory.QUOTE -> Icons.Filled.FormatQuote
        AudioCategory.SFX -> Icons.AutoMirrored.Filled.VolumeUp
        AudioCategory.MEME -> Icons.Filled.EmojiEmotions
    }
    val matchPct = (state.matchScore * 100f).toInt().coerceIn(0, 100)
    val cardDesc = stringResource(
        R.string.rec_card_accessibility,
        state.title,
        state.category.name.lowercase(),
        matchPct,
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .defaultMinSize(minHeight = 56.dp)
            .semantics {
                testTag = "suggestion_card_${state.clipId}"
                contentDescription = cardDesc
            },
        onClick = {
            expanded = !expanded
            onExpand(state)
        },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { testTag = "suggestion_title" },
                )
                Waveform(
                    progress = if (isPlaying) progress else 0f,
                    active = isPlaying,
                    modifier = Modifier.size(width = 40.dp, height = 20.dp),
                )
                Text(
                    text = formatDuration(state.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                )
                AssistChip(
                    onClick = {},
                    label = { Text("$matchPct%") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                    modifier = Modifier.semantics {
                        testTag = "suggestion_score_chip"
                    },
                )
            }
            AnimatedVisibility(visible = expanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val playDesc = if (isPlaying) {
                        stringResource(R.string.rec_card_stop_desc, state.title)
                    } else {
                        stringResource(R.string.rec_card_play_desc, state.title)
                    }
                    OutlinedButton(
                        onClick = { onPlay(state) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics {
                                testTag = "suggestion_play_${state.clipId}"
                                contentDescription = playDesc
                            },
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                isPlaying -> stringResource(R.string.rec_card_stop)
                                state.wasPlayed -> stringResource(R.string.rec_card_played)
                                else -> stringResource(R.string.rec_card_play)
                            },
                        )
                    }
                    val bookmarkLabel = if (state.isBookmarked) {
                        stringResource(R.string.rec_card_bookmarked)
                    } else {
                        stringResource(R.string.rec_card_bookmark)
                    }
                    val bookmarkIcon = if (state.isBookmarked) {
                        Icons.Filled.Bookmark
                    } else {
                        Icons.Filled.BookmarkBorder
                    }
                    val bookmarkDescription = if (state.isBookmarked) {
                        stringResource(R.string.rec_card_unbookmark_desc, state.title)
                    } else {
                        stringResource(R.string.rec_card_bookmark_desc, state.title)
                    }
                    TextButton(
                        onClick = { onBookmark(state) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics {
                                testTag = "suggestion_bookmark_${state.clipId}"
                                contentDescription = bookmarkDescription
                            },
                    ) {
                        Icon(bookmarkIcon, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(bookmarkLabel)
                    }
                }
            }
        }
    }
}

/**
 * FR-006 waveform: 8 fixed-height bars that light up in sync with the
 * [progress] (0f..1f) of the currently playing clip. When [active] is
 * false every bar renders in the dimmed 'idle' tint. Once amplitude
 * extraction from the Media3 renderer lands, the `heights` list becomes
 * per-clip sampled data; for now it's a deterministic pattern so the UI
 * looks alive without needing real audio analysis.
 */
@Composable
private fun Waveform(
    progress: Float,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val heights = listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.6f, 0.8f, 0.3f, 0.5f)
    val clampedProgress = progress.coerceIn(0f, 1f)
    val activeColor = MaterialTheme.colorScheme.primary
    val dimColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        heights.forEachIndexed { index, frac ->
            val barEdge = (index + 1).toFloat() / heights.size.toFloat()
            val lit = active && clampedProgress >= (index.toFloat() / heights.size.toFloat())
            val bar = if (lit) activeColor else dimColor
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height((20f * frac).dp.coerceAtLeast(3.dp))
                    .clip(RoundedCornerShape(1.dp))
                    .background(bar),
            )
            // Suppress unused-variable lint — `barEdge` reserved for future
            // fractional-fill rendering when progress falls mid-bar.
            @Suppress("UNUSED_EXPRESSION") barEdge
        }
    }
}

private fun formatDuration(ms: Int): String {
    if (ms <= 0) return "0:00"
    val totalSec = ms / 1_000
    val minutes = totalSec / 60
    val seconds = totalSec % 60
    return "%d:%02d".format(minutes, seconds)
}

@Suppress("unused")
private val _ColorSentinel: Color = Color.Unspecified
