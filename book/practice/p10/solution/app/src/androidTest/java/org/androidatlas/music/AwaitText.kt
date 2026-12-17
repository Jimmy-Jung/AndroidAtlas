// JunyoungJung · 2026-12-17
package org.androidatlas.music

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText

internal fun ComposeTestRule.awaitText(label: String) = waitUntil(8_000) {
    onAllNodesWithText(label, substring = true).fetchSemanticsNodes().isNotEmpty()
}
