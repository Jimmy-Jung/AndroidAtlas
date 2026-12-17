// JunyoungJung · 2026-12-17
package org.androidatlas.music

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ReconnectTest {
    @get:Rule val screen = createAndroidComposeRule<MainActivity>()

    private fun awaitText(label: String) = screen.waitUntil(8_000) {
        screen.onAllNodesWithText(label, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    @Test fun resumeSecondSongAfterScreenStops() {
        awaitText("세션 ")
        screen.onNodeWithText("02   여름 언덕").performClick()
        awaitText("00:01 / 01:00")
        val owner = screen.onNodeWithText("세션 ", substring = true)
            .fetchSemanticsNode().config[SemanticsProperties.Text].single().text
        val scenario = screen.activityRule.scenario
        scenario.moveToState(Lifecycle.State.CREATED)
        Thread.sleep(3500) // 화면을 멈춘 동안에도 곡의 시계는 계속 가야 한다.
        scenario.moveToState(Lifecycle.State.RESUMED)
        awaitText(owner)
        screen.onNodeWithText("여름 언덕").assertIsDisplayed()
        screen.onNodeWithText("재생 중").assertIsDisplayed()
        val time = screen.onNodeWithText("/ 01:00", substring = true)
            .fetchSemanticsNode().config[SemanticsProperties.Text].single().text
        assertTrue("홈에 머문 시간 포함", time.substring(3, 5).toInt() >= 4)
        screen.onNodeWithText("일시정지").performClick()
    }
}
