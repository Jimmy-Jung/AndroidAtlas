// JunyoungJung · 2026-12-17
package org.androidatlas.music

import android.app.PendingIntent
import android.content.Intent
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
        val openScreen = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE
        )
        session = MediaSession.Builder(this, player)
            .setSessionActivity(openScreen)
            .setId(key)
            .setSessionExtras(Bundle().apply { putString("key", key) })
            .build()
        Log.i("MusicLab", "create $key player=${System.identityHashCode(player)}")
        player.addListener(object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS) {
                    Log.i("MusicLab", "focus loss $key ready=$playWhenReady")
                }
            }

            override fun onEvents(player: Player, events: Player.Events) {
                if (events.containsAny(Player.EVENT_MEDIA_ITEM_TRANSITION, Player.EVENT_IS_PLAYING_CHANGED)) {
                    Log.i("MusicLab", "change $key ${player.currentMediaItem?.mediaId} playing=${player.isPlaying}")
                }
            }
        })
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo) = session

    override fun onDestroy() {
        val key = session.id
        val player = session.player
        player.release()
        Log.i("MusicLab", "release player $key player=${System.identityHashCode(player)}")
        session.release()
        Log.i("MusicLab", "release session $key")
        super.onDestroy()
    }
}
