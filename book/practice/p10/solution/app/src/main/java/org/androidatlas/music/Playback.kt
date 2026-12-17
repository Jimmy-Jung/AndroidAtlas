// JunyoungJung · 2026-12-17
package org.androidatlas.music

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer

fun newPlayer(context: Context): ExoPlayer {
    val items = songs.map { song ->
        MediaItem.Builder()
            .setMediaId(song.id)
            .setUri(song.uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(song.title).build())
            .build()
    }
    val music = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .build()
    return ExoPlayer.Builder(context).setAudioAttributes(music, true).build().apply {
        setMediaItems(items)
        prepare()
    }
}
