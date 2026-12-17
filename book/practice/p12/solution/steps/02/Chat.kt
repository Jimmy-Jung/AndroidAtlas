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
    private var gap = false
    private var submitted = false
    private var confirmed = false

    fun ask(experiment: Boolean) {
        answer = Answer(System.currentTimeMillis())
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

    suspend fun receive() {
        if (attempt == 0 || confirmed || retry) return
        val turn = answer.turn
        try {
            if (!submitted) {
                status = "질문 접수 중"
                Server.submit(turn, lesson)
                submitted = true
            }
            if (!answer.done) {
                val after = answer.seq
                record("턴 $turn · after=$after")
                status = "응답 대기"
                Server.events(turn, after, gap).collect { event ->
                    val previous = answer.seq
                    answer = answer.accept(event)
                    if (event.turn != turn) return@collect
                    if (event.seq <= previous) {
                        record("${event.seq}번 중복 · 제외")
                        return@collect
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
            }
            if (!answer.done) throw IOException("수신 중단")
            Server.confirm(answer, "complete", "completed")
            confirmed = true
            status = "답변 완료"
            record("완료 확인 · ${answer.seq}번")
        } catch (cancel: CancellationException) {
            record("구독 종료 · ${answer.seq}번까지")
            throw cancel
        } catch (error: IOException) {
            if (!retry) status = "연결 확인 후 이어 받기"
            retry = true
        } catch (error: JSONException) {
            status = "응답 형식 확인"
            retry = true
        }
    }
}
