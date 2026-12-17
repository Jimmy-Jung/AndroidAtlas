// JunyoungJung · 2026-12-17
package org.androidatlas.music

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import java.util.Locale
import kotlinx.coroutines.delay

private fun clock(ms: Long): String {
    if (ms < 0) return "--:--"
    return String.format(Locale.ROOT, "%02d:%02d", ms / 60_000, ms / 1_000 % 60)
}

private class Reading(player: Player) {
    val title = player.currentMediaItem?.mediaMetadata?.title?.toString() ?: "선택 중"
    val position = player.currentPosition
    val duration = player.duration
    val status = when {
        player.playerError != null -> "오류 · ${player.playerError?.errorCodeName}"
        player.isPlaying -> "재생 중"
        player.playbackState == Player.STATE_ENDED -> "재생 완료"
        player.playbackState == Player.STATE_BUFFERING -> "준비 중"
        else -> "정지 상태"
    }
    val button = if (player.playWhenReady && player.playbackState != Player.STATE_ENDED)
        "일시정지" else "재생"
}

@Composable
fun MusicScreen(player: Player, owner: String, end: () -> Unit) {
    var now by remember(player) { mutableStateOf(Reading(player)) }
    LaunchedEffect(player) {
        while (true) {
            now = Reading(player)
            delay(250)
        }
    }
    val ink = Color(0xff132e42)
    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Color(0xfff6f5ed), contentColor = ink) {
            Column(
                Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("오늘의 두 곡", style = MaterialTheme.typography.headlineMedium)
                Card(colors = CardDefaults.cardColors(containerColor = ink, contentColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(owner, color = Color(0xff97e4cf))
                        Text(now.title, style = MaterialTheme.typography.headlineLarge)
                        LinearProgressIndicator(
                            progress = { now.position.toFloat() / now.duration.coerceAtLeast(1) },
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xff97e4cf)
                        )
                        Text("${clock(now.position)} / ${clock(now.duration)}")
                        Text(now.status)
                    }
                }
                Button(onClick = {
                    when {
                        player.playbackState == Player.STATE_ENDED -> {
                            player.seekToDefaultPosition(0)
                            player.play()
                        }
                        player.playWhenReady -> player.pause()
                        else -> player.play()
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(now.button) }
                Text("재생 목록 · 곡을 누르면 처음부터 재생합니다")
                songs.forEachIndexed { index, song ->
                    OutlinedButton(onClick = {
                        player.seekToDefaultPosition(index)
                        player.play()
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("0${index + 1}   ${song.title}")
                    }
                }
                TextButton(onClick = end, modifier = Modifier.fillMaxWidth()) {
                    Text("재생 종료")
                }
            }
        }
    }
}
