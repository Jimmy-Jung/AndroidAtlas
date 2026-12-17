// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player

fun Lesson.item(delayed: Boolean = false): MediaItem {
    val track = MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitle))
        .setMimeType(MimeTypes.TEXT_VTT)
        .setLanguage("ko")
        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
        .build()
    return MediaItem.Builder()
        .setMediaId(name)
        .setUri(if (delayed) "http://127.0.0.1:18116/$stem.mp4" else video)
        .setSubtitleConfigurations(listOf(track))
        .build()
}

data class Playback(
    val state: String,
    val caption: String,
    val wantsPlay: Boolean,
    val canToggle: Boolean
)

fun describe(state: Int, wantsPlay: Boolean, playing: Boolean): String = when {
    state == Player.STATE_ENDED -> "재생 완료"
    state == Player.STATE_BUFFERING ->
        if (wantsPlay) "버퍼링 중 · 재생 요청" else "버퍼링 중 · 일시정지 요청"
    state != Player.STATE_READY -> "준비 중"
    playing -> "재생 중"
    wantsPlay -> "재생 대기 중"
    else -> "일시정지 상태"
}

fun Player.readPlayback(): Playback {
    val state = if (playerError != null) "파일을 열 수 없습니다"
        else describe(playbackState, playWhenReady, isPlaying)
    val caption = currentCues.cues.joinToString("\n") { it.text.toString() }
    val canToggle = playbackState == Player.STATE_READY || playbackState == Player.STATE_BUFFERING
    return Playback(state, caption, playWhenReady, canToggle)
}
