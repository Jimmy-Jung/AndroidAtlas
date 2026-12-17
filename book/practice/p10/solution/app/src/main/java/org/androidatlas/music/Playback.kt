// JunyoungJung · 2026-12-17
package org.androidatlas.music

import android.content.Context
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
    return ExoPlayer.Builder(context).build().apply {
        setMediaItems(items)
        prepare()
    }
}
