// 정준영 · 2026-12-21
package org.androidatlas.inbox;

import android.app.Activity;
import android.widget.TextView;

public final class InboxActivity extends Activity {
    @Override protected void onResume() {
        super.onResume();
        TextView view = new TextView(this);
        view.setTextSize(26);
        view.setPadding(50, 200, 20, 20);
        view.setText(getSharedPreferences("state", 0).getString("screen", "수신 대기"));
        setContentView(view);
    }
}
