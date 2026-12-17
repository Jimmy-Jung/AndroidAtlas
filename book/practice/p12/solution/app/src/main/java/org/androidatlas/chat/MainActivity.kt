// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

class MainActivity : ComponentActivity() {
    private val chat by viewModels<Chat>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val owner = LocalLifecycleOwner.current
            LaunchedEffect(owner, chat.attempt) {
                owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    chat.receive()
                }
            }
            Page(chat.question, chat.answer, chat.status, chat.history) {
                val answer = chat.answer
                if (chat.retry) {
                    Button(onClick = chat::reconnect) {
                        Text(if (answer.stopped) "취소 다시 요청" else "이어 받기")
                    }
                }
                if (answer.seq > 0 && !answer.done && !answer.stopped) {
                    OutlinedButton(onClick = chat::stop) { Text("중지") }
                }
                if (chat.confirmed) {
                    Button(onClick = { chat.ask(false) }) {
                        Text(if (chat.question == lesson && answer.stopped) "다음 질문 · 안녕" else "교재 질문")
                    }
                } else if (chat.attempt == 0) {
                    Button(onClick = { chat.ask(false) }) {
                        Text("질문 보내기")
                    }
                    OutlinedButton(onClick = { chat.ask(true) }) {
                        Text("누락 실험")
                    }
                }
            }
        }
    }
}
