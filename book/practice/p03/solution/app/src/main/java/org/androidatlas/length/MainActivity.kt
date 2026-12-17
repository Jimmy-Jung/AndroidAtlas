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
    var from by rememberSaveable { mutableStateOf(LengthUnit.CM) }
    var to by rememberSaveable { mutableStateOf(LengthUnit.M) }
    LengthPage {
        LengthField(raw) { raw = it }
        UnitRow("입력 단위", from) { from = it }
        UnitRow("결과 단위", to) { to = it }
        Answer("변환 결과", readLength(raw, from, to))
    }
}
