// JunyoungJung · 2026-12-17
package org.androidatlas.chat

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import java.io.IOException
import kotlinx.coroutines.CancellationException
import org.json.JSONException

class Chat : ViewModel() {
    var answer by mutableStateOf(Answer(0))
        private set
    var status by mutableStateOf("질문을 보내세요.")
        private set
    var history by mutableStateOf(emptyList<String>())
        private set
    var attempt by mutableIntStateOf(0)
        private set
    var retry by mutableStateOf(false)
        private set
    var question by mutableStateOf(lesson)
        private set
    private var late: Event? = null
    private var gap = false
    private var submitted = false
    var confirmed by mutableStateOf(false)
        private set

    fun stop() {
        if (answer.seq == 0 || answer.done || answer.stopped) return
        answer = answer.stop()
        status = "표시 중지 · 서버 확인 중"
        record("표시 중지 · ${answer.seq}번")
        reconnect()
    }

    fun ask(experiment: Boolean) {
        if (attempt != 0 && !confirmed) return
        val greeting = question == lesson && answer.stopped
        late = if (greeting && answer.seq == 3) {
            // 취소된 서버가 보내지 않는 4번을 실습용으로 한 번 재현한다.
            Event(answer.turn, 4, "delta", "보면 뿌리는 물")
        } else null
        question = if (greeting) "안녕" else lesson
        answer = Answer(maxOf(System.currentTimeMillis(), answer.turn + 1))
        history = emptyList()
        gap = experiment
        submitted = false
        confirmed = false
        reconnect()
    }

    fun reconnect() {
        retry = false
        attempt++
    }

    private fun record(line: String) {
        history = (history + line).takeLast(6)
    }

    private fun display(event: Event) {
        val previous = answer.seq
        answer = answer.accept(event)
        if (event.turn != answer.turn) {
            record("다른 턴 ${event.turn} · ${event.seq}번 제외")
            return
        }
        if (event.seq <= previous) {
            record("${event.seq}번 중복 · 제외")
            return
        }
        if (event.seq > previous + 1) {
            record("${event.seq}번 도착 · ${previous + 1}번 누락")
            status = "${previous + 1}번부터 다시 받으세요."
            retry = true
            throw IOException("순번 누락")
        }
        if (answer.seq <= 4) record("${answer.seq}번 반영")
        status = when (event.type) {
            "progress" -> if (event.text == "caption") "자막 조회" else "교재 검색"
            "delta" -> "답변 수신 중"
            else -> "완료 확인 중"
        }
    }

    suspend fun receive() {
        if (attempt == 0 || confirmed || retry) return
        val turn = answer.turn
        val request = attempt
        try {
            if (answer.stopped) {
                status = "표시 중지 · 서버 확인 중"
                Server.confirm(answer, "cancel", "cancelled")
                confirmed = true
                status = "중지 확인"
                record("서버 취소 확인 · ${answer.seq}번")
                return
            }
            if (!submitted) {
                status = "질문 접수 중"
                Server.submit(turn, question)
                submitted = true
            }
            if (!answer.done) {
                val after = answer.seq
                record("턴 $turn · after=$after")
                status = "응답 대기"
                Server.events(turn, after, gap).collect { event ->
                    if (request != attempt) return@collect
                    display(event)
                    if (answer.seq == 3) {
                        late?.let { display(it) }
                        late = null
                    }
                }
            }
            if (request != attempt) return
            if (!answer.done) throw IOException("수신 중단")
            Server.confirm(answer, "complete", "completed")
            confirmed = true
            status = "답변 완료"
            record("완료 확인 · ${answer.seq}번")
        } catch (cancel: CancellationException) {
            if (request == attempt) record("구독 종료 · ${answer.seq}번까지")
            throw cancel
        } catch (error: IOException) {
            if (request != attempt) return
            if (answer.stopped) status = "표시 중지 · 서버 취소 미확인"
            else if (!retry) status = "연결 확인 후 이어 받기"
            retry = true
        } catch (error: JSONException) {
            if (request != attempt) return
            status = "응답 형식 확인"
            retry = true
        }
    }
}
