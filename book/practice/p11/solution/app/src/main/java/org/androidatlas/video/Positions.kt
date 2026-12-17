// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.content.Context
import android.widget.Toast
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.media3.common.Player
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal val Context.positions by preferencesDataStore(name = "positions")
private val writes = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
internal val positionLock = Mutex()

private fun key(id: String) = longPreferencesKey("position_ms_$id")

fun Context.savePosition(player: Player) {
    val id = player.currentMediaItem?.mediaId ?: return
    val ms = if (player.playbackState == Player.STATE_ENDED) 0L else player.currentPosition
    val app = applicationContext
    writes.launch {
        try {
            positionLock.withLock { app.positions.edit { it[key(id)] = ms } }
        } catch (_: IOException) {
            Toast.makeText(app, "위치를 저장하지 못했습니다", Toast.LENGTH_SHORT).show()
        }
    }
}

suspend fun Context.readPosition(lesson: Lesson): Long = try {
    positionLock.withLock { positions.data.first()[key(lesson.name)] ?: 0L }
} catch (_: IOException) {
    Toast.makeText(this, "위치를 읽지 못해 처음부터 엽니다", Toast.LENGTH_SHORT).show()
    0L
}
