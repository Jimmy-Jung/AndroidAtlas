// 정준영 · 2026-12-21
package org.androidatlas.inbox;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

public final class Notice extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!"org.androidatlas.frame.UPDATE".equals(intent.getAction())) return;
        int id = intent.getIntExtra("id", -1);
        String screen = "거절";
        if (CardRule.allowed(id)) {
            Uri uri = Uri.parse("content://org.androidatlas.frame.cards/card/7");
            try (Cursor cursor = context.getContentResolver().query(
                    uri, new String[]{"title"}, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    screen = "수신 · " + cursor.getString(0);
                }
            } catch (SecurityException | IllegalArgumentException error) {
                screen = "읽기 실패";
            }
        }
        context.getSharedPreferences("state", 0).edit().putString("screen", screen).apply();
        Log.i("AtlasInbox", screen.startsWith("수신") ? "accepted" : "rejected");
    }
}
