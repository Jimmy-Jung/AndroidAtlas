// JunyoungJung · 2026-12-17
package org.androidatlas.music

import android.content.ComponentName
import android.media.AudioManager
import android.view.KeyEvent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class SystemControlTest {
    @get:Rule val screen = createAndroidComposeRule<MainActivity>()

    @Test fun systemPauseAndReturnTarget() {
        val activity = screen.activity
        val token = SessionToken(activity, ComponentName(activity, MusicService::class.java))
        val request = screen.runOnUiThread { MediaController.Builder(activity, token).buildAsync() }
        try {
            val observer = request.get(8, TimeUnit.SECONDS)
            screen.waitUntil(8_000) {
                screen.onAllNodesWithText("02   여름 언덕").fetchSemanticsNodes().isNotEmpty()
            }
            screen.onNodeWithText("02   여름 언덕").performClick()
            screen.waitUntil(8_000) { screen.runOnUiThread { observer.isPlaying } }
            screen.waitUntil(8_000) {
                screen.onAllNodesWithText("여름 언덕").fetchSemanticsNodes().isNotEmpty() &&
                    screen.onAllNodesWithText("재생 중").fetchSemanticsNodes().isNotEmpty()
            }
            val audio = activity.getSystemService(AudioManager::class.java)
            for (action in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
                audio.dispatchMediaKeyEvent(KeyEvent(action, KeyEvent.KEYCODE_MEDIA_PAUSE))
            }
            screen.waitUntil(8_000) { screen.runOnUiThread { !observer.playWhenReady } }
            screen.waitUntil(8_000) {
                screen.onAllNodesWithText("정지 상태").fetchSemanticsNodes().isNotEmpty()
            }
            screen.onNodeWithText("여름 언덕").assertIsDisplayed()
            screen.onNodeWithText("재생").assertIsDisplayed()
            assertNotNull("시스템 카드에서 앱을 여는 경로", screen.runOnUiThread { observer.sessionActivity })
        } finally {
            screen.runOnUiThread { MediaController.releaseFuture(request) }
        }
    }
}
