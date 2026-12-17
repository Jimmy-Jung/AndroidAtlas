// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Column(
                    Modifier.safeDrawingPadding().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("가상 서버 미리보기", style = MaterialTheme.typography.headlineMedium)
                    sampleLectures().forEach { lecture ->
                        Text("강의 ${lecture.id}  ·  ${lecture.title}")
                    }
                }
            }
        }
    }
}
