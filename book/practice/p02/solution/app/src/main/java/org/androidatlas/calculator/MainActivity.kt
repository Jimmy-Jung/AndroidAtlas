// JunyoungJung · 2026-12-17
package org.androidatlas.calculator

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("KeyCalc", "onCreate restored=" + (savedInstanceState != null))
        enableEdgeToEdge()
        setContent { Calculator() }
    }
}

@Composable
fun Calculator() {
    var display by rememberSaveable { mutableStateOf("0") }
    Keypad(display) { key ->
        display = press(display, key)
    }
}
