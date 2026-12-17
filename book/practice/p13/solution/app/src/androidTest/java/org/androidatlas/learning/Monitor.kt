// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.io.IOException

class WriteGate(private val disk: QuestionStore) : QuestionStore by disk {
    var blocked = false
    override fun write(value: Dialogue) {
        if (blocked) throw IOException("쓰기 실패 주입")
        disk.write(value)
    }
}

fun diagnose(response: Piece?, saved: Turn, emptyB: Boolean) = when {
    response == null -> "통신 · 응답 시간 초과"
    saved.last != response.seq -> "저장 · 기록은 아직 ${saved.last}번"
    !emptyB -> "화면 · B에 A의 답이 보임"
    else -> "복구 · A는 ${saved.last}번, B는 빈칸"
}

@Composable
fun Monitor(record: Record, report: String, panel: String, desk: QuestionDesk) {
    val brand = Color(0xff006859)
    MaterialTheme(lightColorScheme(primary = brand)) {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("학습 기록 회귀 검사", style = MaterialTheme.typography.headlineSmall)
                Text("로컬과 가짜 저장소 일치", color = brand, style = MaterialTheme.typography.titleMedium)
                val lectures = record.shelf.lectures.mapIndexed { i, lecture ->
                    "${lecture.id}  ${record.positions[i]?.div(1000)}초"
                }
                Text(lectures.joinToString("   /   ") + "   ·   선택 ${record.shelf.selectedId}")
                val note = record.notes.single()
                val turn = record.log.turns.single()
                Text("필기 ${note.lectureId}  ‘${note.memo}’   ·   질문 ${turn.key}  ${turn.last}번에서 재개")
                val recovered = report.startsWith("복구")
                Surface(
                    Modifier.fillMaxWidth(),
                    color = if (recovered) Color(0xffc8f5e5) else Color(0xffffe6cc),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text(report, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
                }
                QuestionPanel(panel, desk) {}
            }
        }
    }
}
