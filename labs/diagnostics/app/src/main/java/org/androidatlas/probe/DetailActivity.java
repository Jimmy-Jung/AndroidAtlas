// 정준영 · 2026-12-21
package org.androidatlas.probe;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class DetailActivity extends Activity {
    // 화면마다 1 MiB를 할당한다. 두 실험에서 달라지는 것은 참조를 남기는 한 줄뿐이다.
    final byte[] preview = new byte[1024 * 1024];
    static final DetailActivity[] kept = new DetailActivity[5];

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        int index = getIntent().getIntExtra("index", 0);
        if (getIntent().getBooleanExtra("retain", false)) kept[index] = this;
        TextView view = new TextView(this);
        view.setText("상세 화면 " + (index + 1));
        view.setGravity(android.view.Gravity.CENTER);
        setContentView(view);
        view.postDelayed(this::finish, 250);
    }
}
