// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.os.Bundle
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
        AndroidView(
            factory = { context ->
                PlayerView(context).apply { useController = false }
            },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            update = { it.player = player },
            onRelease = { it.player = null }
        )
        Text(selected.video)
    }
}
