// JunyoungJung · 2026-12-17
package org.androidatlas.video

import androidx.media3.common.Player
import org.junit.Assert.assertEquals
import org.junit.Test

class StateTest {
    @Test fun bufferKeepsPlayIntentSeparateFromProgress() {
        assertEquals("버퍼링 중 · 재생 요청", describe(Player.STATE_BUFFERING, true, false))
        assertEquals("버퍼링 중 · 일시정지 요청", describe(Player.STATE_BUFFERING, false, false))
        assertEquals("일시정지 상태", describe(Player.STATE_READY, false, false))
        assertEquals("재생 대기 중", describe(Player.STATE_READY, true, false))
        assertEquals("재생 중", describe(Player.STATE_READY, true, true))
    }
}
