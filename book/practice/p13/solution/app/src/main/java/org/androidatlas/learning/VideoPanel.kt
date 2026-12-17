// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.view.View
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoPanel(player: LecturePlayer) {
    val video = player.video
    var playing by remember(video) { mutableStateOf(video.playWhenReady) }
    var caption by remember(video) { mutableStateOf("") }
    var failed by remember(video) { mutableStateOf(false) }
    DisposableEffect(video) {
        fun rewind() = player.pauseAt(0L)
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                playing = player.playWhenReady && player.playbackState != Player.STATE_ENDED
                caption = player.currentCues.cues.joinToString("\n") { it.text.toString() }
                failed = player.playerError != null
                if (player.playbackState == Player.STATE_ENDED) rewind()
            }
        }
        video.addListener(listener)
        onDispose { video.removeListener(listener) }
    }
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
        AndroidView(
            factory = { context ->
                PlayerView(context).apply {
                    useController = false
                    subtitleView?.visibility = View.GONE
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { it.player = video },
            onRelease = { it.player = null },
        )
        if (caption.isNotEmpty()) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                color = Color.Black.copy(alpha = 0.75f), contentColor = Color.White,
            ) {
                Text(caption, Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
            }
        }
    }
    val record = player.savedMs?.let { "${it / 1000}초" } ?: "없음"
    Text(if (failed) "영상 파일을 확인하세요." else "재생 기록  ·  $record")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !failed, onClick = {
            if (playing) player.pauseAt() else video.play()
        }) { Text(if (playing) "일시정지" else "재생") }
        for (second in listOf(30, 50)) {
            OutlinedButton(enabled = !failed, onClick = {
                player.pauseAt(second * 1000L)
            }) { Text("${second}초") }
        }
    }
}
