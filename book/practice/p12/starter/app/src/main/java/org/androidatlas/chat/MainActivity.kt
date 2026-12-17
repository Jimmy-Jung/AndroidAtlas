// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var answer by remember { mutableStateOf(Answer(17)) }
            Page(lesson, answer, "서버 없는 연습", listOf("1 자막 조회 → 2 교재 검색 → 3 첫 문구")) {
                Button(onClick = {
                    answer = Answer(17)
                        .accept(Event(17, 1, "progress"))
                        .accept(Event(17, 2, "progress"))
                        .accept(Event(17, 3, "delta", "교재 42쪽을 "))
                }) { Text("세 사건 표시") }
            }
        }
    }
}
