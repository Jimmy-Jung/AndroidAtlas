// JunyoungJung · 2026-12-17
package org.androidatlas.video

import androidx.media3.common.MediaItem

fun Lesson.item(): MediaItem = MediaItem.Builder()
    .setMediaId(name)
    .setUri(video)
    .build()
