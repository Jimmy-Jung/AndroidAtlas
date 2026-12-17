// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private val questionLock = Mutex()

class QuestionDesk(private val store: QuestionStore) {
    var log by mutableStateOf(Dialogue())
        private set
    var failed by mutableStateOf(false)
        private set

    suspend fun change(action: Dialogue.() -> Dialogue) = questionLock.withLock {
        try {
            log = withContext(Dispatchers.IO) {
                val current = store.read()
                val next = current.action()
                if (next != current) store.write(next)
                next
            }
            failed = false
        } catch (_: IOException) {
            failed = true
        }
    }
}

@Composable
fun ReceiveQuestions(id: String?, desk: QuestionDesk) {
    LaunchedEffect(id, desk) {
        if (id != null) desk.change { show(id) }
    }
    if (desk.failed) return
    for (row in desk.log.turns.filter { it.receiving }) {
        key(row.id, row.number) {
            LaunchedEffect(row) {
                val piece = delayedPiece(row)
                desk.change { receive(piece) }
            }
        }
    }
}

@Composable
fun QuestionPanel(id: String, desk: QuestionDesk, switchTo: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val rows = desk.log.history(id)
    val active = rows.lastOrNull()?.takeIf { it.open }
    val other = if (id == "A") "B" else "A"
    HorizontalDivider()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("강의 $id  ·  질문", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = { switchTo(other) }) { Text("$other 강의로") }
    }
    if (desk.failed) {
        Text("기록을 확인할 수 없습니다. 다시 읽고 마지막 동작을 확인하세요.")
        Button(onClick = { scope.launch { desk.change { show(id) } } }) { Text("다시 읽기") }
        return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (active == null) {
            Button(onClick = { scope.launch { desk.change { ask(id) } } }) { Text("핵심은?  ·  질문하기") }
        } else {
            if (active.status == Status.GAP) {
                Button(onClick = { scope.launch { desk.change { reconnect(id) } } }) {
                    Text("재연결")
                }
            }
            OutlinedButton(onClick = { scope.launch { desk.change { stop(id) } } }) { Text("중지") }
        }
    }
    Column(Modifier.heightIn(min = 72.dp)) {
        if (rows.isEmpty()) Text("$id 강의에 질문이 없습니다.")
        for (row in rows.asReversed()) {
            val state = when (row.status) {
                Status.LIVE -> "수신 중"
                Status.GAP -> "누락"
                Status.REPLAY -> "이어 받는 중"
                Status.DONE -> "완료"
                Status.STOPPED -> "중지됨"
            }
            Text("${row.key}  핵심은?  ·  ${row.last}/4  $state", color = MaterialTheme.colorScheme.primary)
            Text(row.text.ifEmpty { "첫 조각 대기" }, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
        }
    }
    Text("두 강의의 이벤트  ·  최근 12건", style = MaterialTheme.typography.titleMedium)
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
        Text(
            desk.log.events.takeLast(12).joinToString("\n"),
            Modifier.fillMaxWidth().padding(12.dp).heightIn(min = 240.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
