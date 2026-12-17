// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player

fun Lesson.item(): MediaItem {
    val track = MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitle))
        .setMimeType(MimeTypes.TEXT_VTT)
        .setLanguage("ko")
        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
        .build()
    return MediaItem.Builder()
        .setMediaId(name)
        .setUri(video)
        .setSubtitleConfigurations(listOf(track))
        .build()
}

data class Playback(
    val state: String,
    val caption: String,
    val wantsPlay: Boolean,
    val ready: Boolean
)

fun Player.readPlayback(): Playback {
    val ready = playbackState == Player.STATE_READY
    val state = when {
        playerError != null -> "파일을 열 수 없습니다"
        playbackState == Player.STATE_ENDED -> "재생 완료"
        playbackState == Player.STATE_BUFFERING -> "버퍼링 중"
        !ready -> "준비 중"
        isPlaying -> "재생 중"
        playWhenReady -> "재생 대기 중"
        else -> "일시정지 상태"
    }
    val caption = currentCues.cues.joinToString("\n") { it.text.toString() }
    return Playback(state, caption, playWhenReady, ready)
}
