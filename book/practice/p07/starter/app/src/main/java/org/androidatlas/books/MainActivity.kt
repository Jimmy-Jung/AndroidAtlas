// JunyoungJung · 2026-12-17
package org.androidatlas.books

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var preview by remember { mutableStateOf("검색어를 골라 보세요.") }
            BookPage(false, { preview = "고른 검색어 · $it" }) {
                Text(preview)
            }
        }
    }
}
