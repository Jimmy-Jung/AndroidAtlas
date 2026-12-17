// JunyoungJung · 2026-12-17
package org.androidatlas.music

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
            Column(Modifier.safeDrawingPadding().padding(28.dp)) {
                Text("오늘의 두 곡", style = MaterialTheme.typography.headlineMedium)
                songs.forEach { Text("${it.title} · ${it.uri}", Modifier.padding(top = 24.dp)) }
            }
        }
    }
}
