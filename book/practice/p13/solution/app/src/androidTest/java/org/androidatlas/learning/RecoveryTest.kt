// JunyoungJung · 2026-12-17
package org.androidatlas.learning

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecoveryTest {
    @get:Rule val ui = createComposeRule()

    @Test fun locateFirstMismatchAndResumeTheSameTurn() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        LocalStores(context).use { local ->
            val stores = local.stores
            val record = replay(stores)
            assertEquals(record, replay(fakeStores()))
            val disk = stores.questions
            val gate = WriteGate(disk)
            val desk = QuestionDesk(gate)
            desk.change { receive(samplePiece(history("A").single())) }
            desk.change { reconnect("A") }
            val row = desk.log.history("A").single()
            assertEquals(Turn("A", 1, "목록의 키는 ", 2, Status.REPLAY), row)
            val selected = requireNotNull(record.shelf.selectedId)
            val panel = mutableStateOf(selected)
            val report = mutableStateOf("두 저장소 비교 중")
            ui.setContent { Monitor(record, report.value, panel.value, desk) }

            fun verify(expected: String, response: Piece?) {
                val saved = disk.read().history("A").single()
                val emptyB = ui.onAllNodesWithText("B 강의에 질문이 없습니다.")
                    .fetchSemanticsNodes().size == 1
                val result = diagnose(response, saved, emptyB)
                assertEquals(expected, result)
                report.value = result
                ui.onNodeWithText(result).assertIsDisplayed()
                if (InstrumentationRegistry.getArguments().getString("watch") == "true") {
                    Thread.sleep(3500)
                }
            }

            val late = withTimeoutOrNull(100) {
                delay(1000)
                samplePiece(row)
            }
            verify("통신 · 응답 시간 초과", late)
            assertEquals(row, disk.read().history("A").single())
            val next = samplePiece(row)
            gate.blocked = true
            desk.change { receive(next) }
            ui.onNodeWithText("다시 읽기").assertIsDisplayed()
            verify("저장 · 기록은 아직 2번", next)
            assertEquals(row, disk.read().history("A").single())

            gate.blocked = false
            desk.change { receive(next) }
            panel.value = "A"
            ui.onNodeWithText("목록의 키는 항목을 ").assertIsDisplayed()
            verify("화면 · B에 A의 답이 보임", next)
            panel.value = selected
            ui.onNodeWithText("B 강의에 질문이 없습니다.").assertIsDisplayed()
            verify("복구 · A는 3번, B는 빈칸", next)
            assertEquals(Turn("A", 1, "목록의 키는 항목을 ", 3, Status.REPLAY), disk.read().turns.single())
            ui.onNodeWithText("목록의 키는 항목을 ").assertDoesNotExist()
        }
    }
}
