// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

const val lesson = "방금 그 과정을 교재와 함께 설명해 줘."

@Composable
fun Page(question: String, answer: Answer, status: String, history: List<String>,
         controls: @Composable RowScope.() -> Unit) {
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("광합성 수업", style = MaterialTheme.typography.headlineMedium)
                Text(question, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = controls)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(status, style = MaterialTheme.typography.titleMedium)
                        Text(answer.text.ifEmpty {
                            if (answer.stopped) "표시한 문구가 없습니다." else "첫 문구를 기다립니다."
                        },
                            style = MaterialTheme.typography.bodyLarge)
                        HorizontalDivider()
                        Text("턴 ${answer.turn}   ·   마지막 연속 번호 ${answer.seq}")
                    }
                }
                Text("연결 기록", style = MaterialTheme.typography.titleMedium)
                history.forEach { Text(it) }
            }
        }
    }
}
