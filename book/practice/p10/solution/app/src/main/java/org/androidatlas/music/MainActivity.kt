// JunyoungJung · 2026-12-17
package org.androidatlas.music

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.ExecutionException

class MainActivity : ComponentActivity() {
    private var pending: ListenableFuture<MediaController>? = null
    private var controller by mutableStateOf<MediaController?>(null)
    private var message by mutableStateOf("연결 중")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val connected = controller
            if (connected == null) Text(message, Modifier.safeDrawingPadding())
            else MusicScreen(connected, "세션 ${connected.sessionExtras.getString("key")}") {
                connected.stop()
                connected.clearMediaItems()
                stopService(Intent(this, MusicService::class.java))
                finishAndRemoveTask()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        message = "연결 중"
        val token = SessionToken(this, ComponentName(this, MusicService::class.java))
        val request = MediaController.Builder(this, token).buildAsync()
        pending = request
        request.addListener({
            if (request === pending) {
                try {
                    controller = request.get().also { it.record("attach") }
                } catch (error: ExecutionException) {
                    message = "연결 실패 · 서비스를 확인하고 다시 열어 주세요"
                    Log.e("MusicLab", message, error)
                }
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onStop() {
        controller?.record("detach")
        controller = null
        val request = pending
        pending = null
        if (request != null) MediaController.releaseFuture(request)
        super.onStop()
    }

    private fun MediaController.record(event: String) {
        val key = sessionExtras.getString("key")
        Log.i("MusicLab", "$event $key ${currentMediaItem?.mediaId} ${currentPosition}ms playing=$isPlaying")
    }
}
