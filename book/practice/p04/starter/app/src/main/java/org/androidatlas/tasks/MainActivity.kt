// JunyoungJung · 2026-12-17
package org.androidatlas.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Tasks() }
    }
}

@Composable
fun Tasks() {
    var draft by remember { mutableStateOf("") }
    Page {
        Title(0)
        Editor(draft, { draft = it })
        TaskList(emptyList())
    }
}
