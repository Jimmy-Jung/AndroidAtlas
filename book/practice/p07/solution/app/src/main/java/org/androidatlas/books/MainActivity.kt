// JunyoungJung · 2026-12-17
package org.androidatlas.books

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val model by viewModels<RxSearchModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            SearchScreen(state, model::submit, model::cancel, model::retry)
        }
    }
}

@Composable
fun SearchScreen(
    state: SearchState,
    submit: (String) -> Unit,
    cancel: () -> Unit,
    retry: () -> Unit
) {
    BookPage(submit) {
        if (state.id == 0) {
            Text("검색어를 골라 보세요.")
        } else {
            Text("요청 #${state.id} · ${state.query}", color = MaterialTheme.colorScheme.primary)
            if (state.cancelled) Text("사용자가 검색을 취소했습니다.")
            else Results(state.result)
            if (state.loading) OutlinedButton(onClick = cancel) { Text("취소") }
            if (state.canRetry) Button(onClick = retry) { Text("${state.query} 재시도") }
            HorizontalDivider()
            Text("최근 기록", style = MaterialTheme.typography.titleMedium)
            Text(state.events.joinToString("\n"))
        }
    }
}

@Composable
fun Results(result: Outcome?) {
    when (result) {
        null -> Text("서버 응답을 기다리는 중…")
        is Outcome.Found -> {
            Text("검색 결과 ${result.titles.size}권", style = MaterialTheme.typography.titleMedium)
            result.titles.forEachIndexed { index, title ->
                Text("${index + 1}. $title", style = MaterialTheme.typography.titleLarge)
                HorizontalDivider()
            }
        }
        Outcome.Empty -> Text("검색 결과가 없습니다. 다른 검색어를 입력해 보세요.")
        Outcome.Disconnected -> Text("통신 실패 · 서버 연결을 확인하세요.")
        is Outcome.Http -> Text("서버 오류 · HTTP ${result.status}")
        Outcome.Invalid -> Text("응답 형식을 확인하세요.")
    }
}
