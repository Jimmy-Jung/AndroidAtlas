// 정준영 · 2026-12-21
package org.androidatlas.frame

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Trace
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val slow = intent.getBooleanExtra("slow", false)
        setContent {
            val state = rememberLazyListState()
            Column(Modifier.systemBarsPadding().padding(12.dp)) {
                Row {
                    Button(onClick = { notifyInbox(7) }) { Text("7 보내기") }
                    Button(onClick = { notifyInbox(8) }) { Text("8 보내기") }
                }
                Meter(state.firstVisibleItemScrollOffset, slow)
                LazyColumn(state = state) {
                    items(120) { number ->
                        Text("강의 $number", Modifier.fillMaxWidth().height(64.dp))
                    }
                }
            }
        }
    }

    @Composable
    private fun Meter(offset: Int, slow: Boolean) {
        Text("첫 줄 이동 $offset px")
        SideEffect {
            Trace.beginSection("MeterCommit")
            try {
                if (slow) Thread.sleep(38) // 지연 재현 전용
            } finally {
                Trace.endSection()
            }
        }
    }

    private fun notifyInbox(id: Int) {
        sendBroadcast(Intent("org.androidatlas.frame.UPDATE").apply {
            component = ComponentName("org.androidatlas.inbox", "org.androidatlas.inbox.Notice")
            putExtra("id", id)
        }, "org.androidatlas.frame.SHARE")
    }
}
