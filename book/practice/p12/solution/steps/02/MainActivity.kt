// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    private val chat by viewModels<Chat>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LaunchedEffect(chat.attempt) { chat.receive() }
            Page(lesson, chat.answer, chat.status, chat.history) {
                if (chat.retry) {
                    Button(onClick = chat::reconnect) { Text("이어 받기") }
                } else {
                    Button(onClick = { chat.ask(false) }, enabled = chat.attempt == 0) {
                        Text("질문 보내기")
                    }
                    OutlinedButton(onClick = { chat.ask(true) }, enabled = chat.attempt == 0) {
                        Text("누락 실험")
                    }
                }
            }
        }
    }
}
