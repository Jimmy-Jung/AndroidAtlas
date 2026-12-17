// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.os.Bundle
import android.os.SystemClock
import kotlinx.coroutines.delay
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
        setContent { MaterialTheme { VideoScreen(player, ::recreate) } }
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
fun VideoScreen(player: ExoPlayer, restart: () -> Unit) {
    LaunchedEffect(player) {
        player.setMediaItem(Lesson.A.item())
        player.prepare()
    }
    var frame by remember { mutableIntStateOf(0) }
    var playback by remember { mutableStateOf(player.readPlayback()) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() { frame++ }
            override fun onEvents(player: Player, events: Player.Events) {
                playback = player.readPlayback()
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Media3 · 영상 A", style = MaterialTheme.typography.headlineMedium)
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
            if (playback.caption.isNotEmpty()) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
                    color = Color.Black.copy(alpha = 0.72f), contentColor = Color.White
                ) {
                    Text(playback.caption, Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
            }
        }
        Text(playback.state)
        val labels = listOf("재생", "정지", "탐색")
        var start by remember { mutableLongStateOf(0) }
        var pending by remember { mutableStateOf(false) }
        var position by remember { mutableLongStateOf(0) }
        var priorFrame by remember { mutableIntStateOf(0) }
        val rows = remember { mutableStateListOf<String>() }
        val step = rows.size / 2

        fun now() = SystemClock.elapsedRealtime()
        fun record(phase: String, time: Long) {
            val state = when {
                player.isPlaying -> "재생"
                player.playbackState == Player.STATE_BUFFERING -> "버퍼링"
                player.playWhenReady -> "대기"
                else -> "정지"
            }
            rows.add("${labels[step]} $phase  +${time - start}  │  ${player.currentPosition} ms · $state")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("재생", "일시정지", "30초 이동").forEachIndexed { index, title ->
                Button(
                    enabled = step == index && !pending && playback.ready && frame > 0 &&
                        playback.caption.isNotEmpty(),
                    onClick = {
                        position = player.currentPosition
                        priorFrame = frame
                        val time = now()
                        if (step == 0) start = time
                        when (step) {
                            0 -> player.play()
                            1 -> player.pause()
                            2 -> player.seekTo(30_000)
                        }
                        record("요청", time)
                        pending = true
                    }
                ) { Text(title) }
            }
        }
        LaunchedEffect(pending) {
            if (!pending) return@LaunchedEffect
            var pausedAt = player.currentPosition
            var since = now()
            while (true) {
                delay(20)
                if (step == 1 && player.currentPosition != pausedAt) {
                    pausedAt = player.currentPosition
                    since = now()
                }
                val done = when (step) {
                    0 -> player.isPlaying && player.currentPosition > position
                    1 -> !player.isPlaying && !player.playWhenReady &&
                        now() - since >= 150
                    else -> frame > priorFrame && playback.ready && !player.playWhenReady &&
                        player.currentPosition == 30_000L && playback.caption == "A · 30초 · 파도"
                }
                if (done) {
                    record("확인", now())
                    pending = false
                    break
                }
            }
        }
        Text("경과 시간(ms)   │   영상 위치와 상태", style = MaterialTheme.typography.titleMedium)
        rows.forEach { Text(it) }
        if (pending) Text("확인 중")
        TextButton(onClick = restart) { Text("다시 시작") }
    }
}
