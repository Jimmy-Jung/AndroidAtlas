// JunyoungJung · 2026-12-17
package org.androidatlas.music

import android.os.Bundle
import android.util.Log
import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import java.util.UUID

class MusicService : MediaSessionService() {
    private lateinit var session: MediaSession

    override fun onCreate() {
        super.onCreate()
        val key = UUID.randomUUID().toString().take(8)
        val player = newPlayer(this)
        session = MediaSession.Builder(this, player)
            .setId(key)
            .setSessionExtras(Bundle().apply { putString("key", key) })
            .build()
        Log.i("MusicLab", "create $key player=${System.identityHashCode(player)}")
        player.addListener(object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                if (events.containsAny(Player.EVENT_MEDIA_ITEM_TRANSITION, Player.EVENT_IS_PLAYING_CHANGED)) {
                    Log.i("MusicLab", "change $key ${player.currentMediaItem?.mediaId} playing=${player.isPlaying}")
                }
            }
        })
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onDestroy() {
        session.player.release()
        session.release()
        Log.i("MusicLab", "release ${session.id}")
        super.onDestroy()
    }
}
