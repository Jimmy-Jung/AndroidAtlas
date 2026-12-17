// JunyoungJung · 2026-12-17
package org.androidatlas.length

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme { Converter() } }
    }
}

@Composable
fun Converter() {
    var raw by rememberSaveable { mutableStateOf("100") }
    LengthPage {
        LengthField(raw) { raw = it }
        Answer("입력 원문", Readout(raw))
    }
}
