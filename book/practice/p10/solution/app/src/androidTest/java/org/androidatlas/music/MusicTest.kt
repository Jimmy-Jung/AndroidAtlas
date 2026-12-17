// JunyoungJung · 2026-12-17
package org.androidatlas.music

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class MusicTest {
    @get:Rule val screen = createAndroidComposeRule<MainActivity>()

    private fun awaitText(label: String) = screen.waitUntil(8_000) {
        screen.onAllNodesWithText(label, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    @Test fun switchTracks() {
        awaitText("01   새벽 부두")
        screen.onNodeWithText("01   새벽 부두").performClick()
        awaitText("00:01 / 00:36")
        screen.onNodeWithText("02   여름 언덕").performClick()
        awaitText("00:01 / 01:00")
        screen.onNodeWithText("여름 언덕").assertIsDisplayed()
        screen.onNodeWithText("일시정지").performClick()
    }
}
