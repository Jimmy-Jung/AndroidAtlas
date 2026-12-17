// JunyoungJung · 2026-12-17
package org.androidatlas.video

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.datastore.preferences.core.edit
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.withLock
import org.junit.rules.ExternalResource
import org.junit.Rule
import org.junit.Test

class SeekTest {
    @get:Rule(order = 0)
    val reset: ExternalResource = object : ExternalResource() {
        override fun before() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            runBlocking { positionLock.withLock { context.positions.edit { it.clear() } } }
        }
    }

    @get:Rule(order = 1) val screen = createAndroidComposeRule<MainActivity>()

    private fun awaitText(label: String) {
        screen.waitUntil(10_000) {
            screen.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun pauseSeekThenSwitch() {
        awaitText("A · 0초 · 파도")
        screen.onNodeWithText("재생").performClick()
        awaitText("재생 중")
        screen.onNodeWithText("일시정지").performClick()
        awaitText("일시정지 상태")
        screen.onNodeWithText("30초 이동").performClick()
        awaitText("A · 30초 · 파도")
        awaitText("일시정지 상태")
        screen.onNodeWithText("영상 B").performClick()
        awaitText("B · 0초 · 노을")
        screen.onNodeWithText("A · 30초 · 파도").assertDoesNotExist()
        screen.onNodeWithText("30초 이동").performClick()
        awaitText("B · 30초 · 노을")
        awaitText("일시정지 상태")
    }

    @Test fun rotateAtThirtySeconds() {
        awaitText("A · 0초 · 파도")
        screen.onNodeWithText("30초 이동").performClick()
        awaitText("A · 30초 · 파도")
        screen.runOnUiThread {
            screen.activity.requestedOrientation =
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        screen.waitUntil(10_000) {
            screen.activity.resources.configuration.orientation ==
                android.content.res.Configuration.ORIENTATION_LANDSCAPE
        }
        awaitText("A · 30초 · 파도")
        awaitText("일시정지 상태")
    }

    @Test fun eachVideoKeepsItsOwnPosition() {
        awaitText("A · 0초 · 파도")
        screen.onNodeWithText("30초 이동").performClick()
        awaitText("A · 30초 · 파도")
        screen.onNodeWithText("영상 B").performClick()
        awaitText("B · 0초 · 노을")
        screen.onNodeWithText("영상 A").performClick()
        awaitText("A · 30초 · 파도")
        awaitText("일시정지 상태")
        screen.activityRule.scenario.recreate()
        awaitText("A · 30초 · 파도")
    }
}
