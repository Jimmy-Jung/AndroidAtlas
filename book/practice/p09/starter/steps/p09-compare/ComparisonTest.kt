// JunyoungJung · 2026-12-17
package org.androidatlas.diary

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ComparisonTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun compareTwoSizes() {
        fun tap(label: String) = app.onNodeWithText(label).performClick()
        fun expect(label: String) = app.onNodeWithText(label).assertIsDisplayed()
        tap("획 비교")
        for (tool in listOf("Custom View", "Compose Canvas")) {
            tap(tool)
            tap("기준 획")
            tap("기준 획")
            expect("2획 · 원본 시작 (184, 180)")
            tap("되돌리기")
            expect("1획 · 원본 시작 (184, 180)")
            tap("축소")
            expect("1획 · 원본 시작 (184, 180)")
            expect("확대")
            tap("되돌리기")
            app.onNodeWithText("되돌리기").assertIsNotEnabled()
            tap("확대")
        }
    }
}
