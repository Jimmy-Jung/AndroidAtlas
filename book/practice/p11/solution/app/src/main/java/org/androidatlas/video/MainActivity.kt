// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.os.Bundle
import android.view.View
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.media3.common.Player
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@androidx.annotation.OptIn(UnstableApi::class)
class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        setContent { MaterialTheme { VideoScreen(player) } }
    }

    override fun onStop() {
        player.pause()
        super.onStop()
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoScreen(player: ExoPlayer) {
    var selected by remember { mutableStateOf(Lesson.A) }
    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("영상 실험실", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Lesson.entries.forEach { lesson ->
                FilterChip(selected == lesson, { selected = lesson }, { Text("영상 $lesson") })
            }
        }
        LaunchedEffect(selected) {
            player.pause()
            player.setMediaItem(selected.item())
            player.prepare()
        }
        PlaybackPanel(player, selected)
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PlaybackPanel(player: ExoPlayer, selected: Lesson) {
    var playback by remember(player) { mutableStateOf(player.readPlayback()) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                playback = player.readPlayback()
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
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
            update = { it.player = player },
            onRelease = { it.player = null }
        )
        if (player.currentMediaItem?.mediaId == selected.name && playback.caption.isNotEmpty()) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                color = Color.Black.copy(alpha = 0.72f), contentColor = Color.White
            ) {
                Text(playback.caption, Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
            }
        }
    }
    Text(playback.state, style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = {
            if (playback.wantsPlay) player.pause() else player.play()
        }, enabled = playback.ready) {
            Text(if (playback.wantsPlay) "일시정지" else "재생")
        }
        OutlinedButton(onClick = {
            player.pause()
            player.seekTo(30_000L)
        }) {
            Text("30초 이동")
        }
    }
}
