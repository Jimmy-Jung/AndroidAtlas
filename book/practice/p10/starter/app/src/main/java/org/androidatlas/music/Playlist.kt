// JunyoungJung · 2026-12-17
package org.androidatlas.music

data class Song(val id: String, val title: String) {
    val uri get() = "asset:///$id.m4a"
}

val songs = listOf(Song("pier", "새벽 부두"), Song("hill", "여름 언덕"))
