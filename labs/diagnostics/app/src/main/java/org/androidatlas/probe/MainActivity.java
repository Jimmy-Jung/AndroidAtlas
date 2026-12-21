// 정준영 · 2026-12-21
package org.androidatlas.probe;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.os.Trace;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Arrays;

public class MainActivity extends Activity {
    private TextView label;
    private LinearLayout panel;
    private int opened;
    private boolean retain;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(48, 200, 48, 60);
        label = new TextView(this);
        label.setTextSize(18);
        panel.addView(label);
        button("참조 유지 5회", () -> startCycle(true));
        button("참조 해제 5회", () -> startCycle(false));
        button("메인에서 대기", () -> runTask(false));
        button("작업 스레드에서 대기", () -> runTask(true));
        setContentView(panel);
        report("시작");
    }

    private void button(String name, Runnable action) {
        Button button = new Button(this);
        button.setText(name);
        button.setOnClickListener(view -> action.run());
        panel.addView(button);
    }

    private void enable(boolean enabled) {
        for (int i = 1; i < panel.getChildCount(); i++) panel.getChildAt(i).setEnabled(enabled);
    }

    private void startCycle(boolean leak) {
        enable(false);
        Arrays.fill(DetailActivity.kept, null);
        retain = leak;
        opened = 0;
        next();
    }

    private void next() {
        if (opened == 5) {
            report("상세 5회 종료");
            enable(true);
            return;
        }
        Intent show = new Intent(this, DetailActivity.class)
                .putExtra("index", opened++)
                .putExtra("retain", retain);
        startActivityForResult(show, 1);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code == 1 && opened > 0) panel.postDelayed(this::next, 300);
    }

    private void report(String text) {
        int count = 0;
        for (DetailActivity item : DetailActivity.kept) if (item != null) count++;
        String row = text + " · 정적 배열 참조 " + count;
        label.setText(row);
        Log.i("ScreenProbe", row);
    }

    private void runTask(boolean background) {
        enable(false);
        long start = SystemClock.uptimeMillis();
        panel.post(() -> Log.i("ScreenProbe", "queueMs=" + (SystemClock.uptimeMillis() - start)));
        Thread main = Looper.getMainLooper().getThread();
        new Thread(() -> {
            SystemClock.sleep(150);
            for (StackTraceElement row : main.getStackTrace()) {
                Log.i("ScreenProbe", "main: " + row);
                if (row.getClassName().equals(MainActivity.class.getName())) break;
            }
        }, "SampleMain").start();
        if (background) new Thread(this::waitForResult, "LoadWorker").start();
        else waitForResult();
    }

    private void waitForResult() {
        Trace.beginSection("ProbeWait");
        try {
            SystemClock.sleep(600);
        } finally {
            Trace.endSection();
        }
        runOnUiThread(() -> {
            report("대기 완료");
            enable(true);
        });
    }
}
