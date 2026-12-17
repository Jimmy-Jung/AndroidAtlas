// JunyoungJung · 2026-12-17
package org.androidatlas.video

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ComparisonTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun playPauseSeek() {
        fun expect(text: String) = ui.waitUntil(5_000) {
            ui.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        expect("A · 0초 · 파도")
        ui.onNodeWithText("재생").performClick()
        expect("재생 확인")
        ui.onNodeWithText("일시정지").performClick()
        expect("정지 확인")
        ui.onNodeWithText("30초 이동").performClick()
        expect("탐색 확인")
        expect("A · 30초 · 파도")
        expect("30000 ms · 정지")
    }
}
