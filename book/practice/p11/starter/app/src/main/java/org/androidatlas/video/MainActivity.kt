// JunyoungJung · 2026-12-17
package org.androidatlas.video

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { VideoScreen() } }
    }
}

@Composable
fun VideoScreen() {
    var selected by remember { mutableStateOf(Lesson.A) }
    Column(
        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("영상 실험실", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Lesson.entries.forEach { lesson ->
                FilterChip(selected == lesson, { selected = lesson }, { Text("영상 $lesson") })
            }
        }
        Text(selected.video)
        Text(selected.subtitle)
    }
}
