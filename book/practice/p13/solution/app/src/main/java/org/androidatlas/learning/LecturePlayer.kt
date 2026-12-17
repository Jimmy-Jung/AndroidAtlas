// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

private fun lectureItem(id: String): MediaItem {
    val path = "asset:///${id.lowercase()}"
    val track = MediaItem.SubtitleConfiguration.Builder(Uri.parse("$path.vtt"))
        .setMimeType(MimeTypes.TEXT_VTT)
        .setLanguage("ko")
        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
        .build()
    return MediaItem.Builder()
        .setMediaId(id)
        .setUri("$path.mp4")
        .setSubtitleConfigurations(listOf(track))
        .build()
}

class LecturePlayer(val video: Player, private val progress: Progress) {
    var savedMs by mutableStateOf(progress.savedMs)
        private set

    fun pauseAt(positionMs: Long? = null) {
        video.pause()
        if (positionMs != null) video.seekTo(positionMs)
        val current = video.currentPosition
        if (current != savedMs && (current > 0 || savedMs != null)) {
            progress.save(current)
            savedMs = progress.savedMs
        }
    }
}

fun localProgress(context: Context, id: String, name: String = "progress"): Progress {
    val prefs = context.getSharedPreferences(name, Context.MODE_PRIVATE)
    return Progress(
        id,
        read = { key -> prefs.getLong(key, -1L).takeIf { it >= 0 } },
        write = { key, ms -> prefs.edit().putLong(key, ms).apply() },
    )
}

@Composable
fun rememberLecturePlayer(id: String): LecturePlayer {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val player = remember(id, context, lifecycle) {
        val progress = localProgress(context, id)
        val video = ExoPlayer.Builder(context).build()
        video.setMediaItem(lectureItem(id), progress.savedMs ?: 0L)
        LecturePlayer(video, progress)
    }
    DisposableEffect(player) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) player.pauseAt()
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            player.pauseAt()
            player.video.release()
        }
    }
    return player
}
