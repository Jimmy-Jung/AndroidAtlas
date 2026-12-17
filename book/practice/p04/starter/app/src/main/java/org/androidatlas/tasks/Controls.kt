// JunyoungJung · 2026-12-17
package org.androidatlas.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ink = Color(0xFF172E4D)
private val blue = Color(0xFF305BC4)

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(primary = blue)) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFFF2F5FA))
                .safeDrawingPadding().imePadding().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun Title(left: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text("오늘 할 일", Modifier.weight(1f), fontSize = 26.sp,
            fontWeight = FontWeight.Bold, color = ink)
        Text("남은 일 ${left}개", color = blue, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Editor(draft: String, edit: (String) -> Unit, add: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(draft, edit, Modifier.weight(1f), singleLine = true,
            label = { Text("할 일 입력") }, shape = RoundedCornerShape(14.dp))
        if (add != null) Button(onClick = add, enabled = draft.isNotBlank()) { Text("추가") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text("예시", color = ink)
        listOf("물 주기", "책 읽기").forEach { text ->
            SuggestionChip(onClick = { edit(text) }, label = { Text(text) })
        }
    }
}

@Composable
fun Filters(pending: Boolean, pick: (Boolean) -> Unit,
            reject: Boolean = false, arm: (() -> Unit)? = null) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(!pending, { pick(false) }, { Text("전체") })
        FilterChip(pending, { pick(true) }, { Text("미완료") })
        if (arm != null) FilterChip(reject, arm, { Text("한 번 거절") })
    }
}

@Composable
fun TaskList(rows: List<Task>, check: ((Task) -> Unit)? = null,
             open: ((Long) -> Unit)? = null) {
    if (rows.isEmpty()) Text("표시할 항목이 없어요", color = ink)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(rows, key = { it.id }) { task ->
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (check != null) Checkbox(
                        checked = task.done,
                        onCheckedChange = { check(task) },
                        modifier = Modifier.semantics { contentDescription = "#${task.id} 완료" }
                    )
                    val link = if (open == null) Modifier else Modifier.clickable { open(task.id) }
                    Column(Modifier.weight(1f).then(link).padding(12.dp)) {
                        Text(task.title, color = ink, fontWeight = FontWeight.Bold)
                        Text("#${task.id}  ·  " + if (task.done) "완료" else "미완료",
                            color = if (task.done) blue else Color(0xFF59687D), fontSize = 14.sp)
                    }
                    if (open != null) TextButton(onClick = { open(task.id) }) { Text("상세") }
                }
            }
        }
    }
}

@Composable
fun Detail(task: Task, back: () -> Unit) {
    TextButton(onClick = back) { Text("‹  목록") }
    Text("할 일 상세  #${task.id}", color = blue, fontWeight = FontWeight.Bold)
    Text(task.title, color = ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    Text(if (task.done) "완료" else "미완료", color = ink)
}
