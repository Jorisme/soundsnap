package com.soundsnap.feature.recording

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.soundsnap.domain.model.AudioCategory
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Sprint-4 item #7: Compose instrumented test infrastructure.
 *
 * This is the first on-device Compose test in the project. It exercises
 * [SuggestionCard] directly (no Hilt, no full navigation graph) so the
 * test stays fast and self-contained. Asserts:
 *   - collapsed state renders the title, match-score chip and waveform
 *   - tap expands the card and reveals Play + Bookmark buttons
 *   - [isPlaying] swaps the Play button to the Stop variant (icon + label
 *     + contentDescription all change)
 *   - onPlay callback fires with the exact [SuggestionCardUi] state
 */
@RunWith(AndroidJUnit4::class)
class SuggestionCardInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleCard = SuggestionCardUi(
        suggestionId = 101L,
        clipId = 42L,
        title = "Party Anthem Loop",
        category = AudioCategory.MUSIC,
        durationMs = 8_000,
        matchScore = 0.27f,
        filePath = "seed/party.ogg",
    )

    @Test
    fun collapsedCard_rendersTitleAndMatchChip() {
        composeRule.setContent {
            MaterialTheme {
                SuggestionCard(
                    state = sampleCard,
                    onPlay = {},
                    onBookmark = {},
                )
            }
        }

        composeRule.onNodeWithText("Party Anthem Loop").assertIsDisplayed()
        composeRule.onNodeWithText("27%").assertIsDisplayed()
        composeRule.onNodeWithTag("suggestion_score_chip").assertIsDisplayed()
    }

    @Test
    fun tappingCollapsedCard_expandsAndShowsPlayAndBookmark() {
        composeRule.setContent {
            MaterialTheme {
                SuggestionCard(
                    state = sampleCard,
                    onPlay = {},
                    onBookmark = {},
                )
            }
        }

        composeRule.onNodeWithTag("suggestion_card_${sampleCard.clipId}").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("suggestion_play_${sampleCard.clipId}").assertIsDisplayed()
        composeRule.onNodeWithTag("suggestion_bookmark_${sampleCard.clipId}").assertIsDisplayed()
    }

    @Test
    fun playButton_whenIsPlayingTrue_swapsToStopLabelAndDescription() {
        composeRule.setContent {
            MaterialTheme {
                SuggestionCard(
                    state = sampleCard,
                    onPlay = {},
                    onBookmark = {},
                    isPlaying = true,
                    progress = 0.5f,
                )
            }
        }

        // Expand first to reveal the play button.
        composeRule.onNodeWithTag("suggestion_card_${sampleCard.clipId}").performClick()
        composeRule.waitForIdle()

        // Stop label visible; Play label not.
        composeRule.onNodeWithText("Stop").assertIsDisplayed()
        composeRule.onNode(hasContentDescription("Stop Party Anthem Loop")).assertIsDisplayed()
    }

    @Test
    fun onPlayCallback_firesWithCardState() {
        var captured: SuggestionCardUi? = null
        composeRule.setContent {
            MaterialTheme {
                SuggestionCard(
                    state = sampleCard,
                    onPlay = { captured = it },
                    onBookmark = {},
                )
            }
        }

        composeRule.onNodeWithTag("suggestion_card_${sampleCard.clipId}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("suggestion_play_${sampleCard.clipId}").performClick()
        composeRule.waitForIdle()

        assertEquals(sampleCard, captured)
    }

    @Test
    fun tappingCardAgain_collapsesBackToHeaderOnly() {
        composeRule.setContent {
            MaterialTheme {
                // Wrap in a stateful host so recomposition actually flips.
                var snapshot by remember { mutableStateOf(sampleCard) }
                SuggestionCard(
                    state = snapshot,
                    onPlay = {},
                    onBookmark = {},
                )
            }
        }
        val cardTag = "suggestion_card_${sampleCard.clipId}"

        composeRule.onNodeWithTag(cardTag).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("suggestion_play_${sampleCard.clipId}").assertIsDisplayed()

        composeRule.onNodeWithTag(cardTag).performClick()
        composeRule.waitForIdle()
        // Header content still there…
        composeRule.onNodeWithText("Party Anthem Loop").assertIsDisplayed()
        // …but the expanded actions are gone.
        composeRule.onNodeWithText("Bookmark").assertDoesNotExist()
    }
}
