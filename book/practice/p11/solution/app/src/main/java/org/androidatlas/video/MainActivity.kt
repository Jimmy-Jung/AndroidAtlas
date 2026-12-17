// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.app.PictureInPictureParams
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.widget.Toast
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.saveable.rememberSaveable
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@androidx.annotation.OptIn(UnstableApi::class)
class MainActivity : ComponentActivity() {
    private lateinit var player: ExoPlayer

    private var small by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        val supported = Build.VERSION.SDK_INT >= 26 &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        small = isInPictureInPictureMode
        setContent {
            MaterialTheme { VideoScreen(player, small, supported, ::openPip) }
        }
    }

    private fun openPip() {
        if (Build.VERSION.SDK_INT < 26) return
        val params = PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build()
        if (!enterPictureInPictureMode(params)) {
            Toast.makeText(this, "설정에서 화면 속 화면을 허용하세요", Toast.LENGTH_LONG).show()
        }
    }

    override fun onPictureInPictureModeChanged(active: Boolean, config: Configuration) {
        super.onPictureInPictureModeChanged(active, config)
        small = active
    }

    override fun onStop() {
        player.pause()
        savePosition(player)
        super.onStop()
    }

    override fun onDestroy() {
        player.release()
        super.onDestroy()
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoScreen(player: ExoPlayer, small: Boolean, supported: Boolean, openPip: () -> Unit) {
    val context = LocalContext.current
    var selected by rememberSaveable { mutableStateOf(Lesson.A) }
    LaunchedEffect(selected) {
        player.pause()
        context.savePosition(player)
        withContext(Dispatchers.Main.immediate) {
            val startMs = context.readPosition(selected)
            player.setMediaItem(selected.item(), startMs)
            player.prepare()
        }
    }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val layout = if (small) Modifier.fillMaxSize() else Modifier.fillMaxSize()
        .safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp)
    Column(
        layout,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!small && !landscape) Text("영상 실험실", style = MaterialTheme.typography.headlineMedium)
        val frame = if (small) Modifier.fillMaxSize() else
            Modifier.widthIn(max = if (landscape) 390.dp else 620.dp).fillMaxWidth().aspectRatio(16f / 9f)
        PlaybackPanel(player, selected, frame, small, supported, openPip)
        if (!small) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Lesson.entries.forEach { lesson ->
                    FilterChip(selected == lesson, { selected = lesson }, { Text("영상 $lesson") })
                }
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PlaybackPanel(
    player: ExoPlayer, selected: Lesson, frame: Modifier,
    small: Boolean, supported: Boolean, openPip: () -> Unit
) {
    val context = LocalContext.current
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

    Box(frame) {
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
                Text(
                    playback.caption, Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = if (small) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
    var delayed by remember(selected) { mutableStateOf(false) }
    if (small) return
    Text(playback.state, style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = {
            if (playback.wantsPlay) {
                player.pause()
                context.savePosition(player)
            } else player.play()
        }, enabled = playback.canToggle) {
            Text(if (playback.wantsPlay) "일시정지" else "재생")
        }
        OutlinedButton(enabled = player.currentMediaItem?.mediaId == selected.name, onClick = {
            player.pause()
            player.seekTo(30_000L)
            context.savePosition(player)
        }) {
            Text("30초 이동")
        }
    }
    OutlinedButton(
        enabled = player.currentMediaItem?.mediaId == selected.name,
        onClick = {
            delayed = !delayed
            player.pause()
            player.setMediaItem(selected.item(delayed), player.currentPosition)
            player.prepare()
            if (delayed) player.play()
        }
    ) { Text(if (delayed) "로컬 복귀" else "지연 재생") }
    if (supported) OutlinedButton(onClick = openPip) { Text("화면 속 화면") }
    else Text("이 기기에서는 화면 속 화면을 지원하지 않습니다")
}
