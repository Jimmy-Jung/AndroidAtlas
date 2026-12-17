// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun TransferPanel(dao: TransferDao, close: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val query = remember(dao, refresh) { dao.history() }
    val history by query.collectAsStateWithLifecycle(null)
    val rows = history ?: return
    val current = balances(rows)

    fun send(duplicate: Boolean) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                dao.transfer(duplicate)
                message = "500원을 이체했습니다"
            } catch (e: SQLiteConstraintException) {
                message = "입금 실패 · 중복 번호로 이체 취소"
            } catch (e: SQLiteException) {
                message = "이체 실패 · 기록을 확인하세요"
            } finally {
                refresh++
                busy = false
            }
        }
    }

    Text("계정 이체", style = MaterialTheme.typography.headlineMedium)
    Text("생활비에서 저축으로 500원씩 옮깁니다.")
    ElevatedCard(Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = { Text("생활비") },
            trailingContent = { Text(money(current.spending), style = MaterialTheme.typography.titleLarge) }
        )
        ListItem(
            headlineContent = { Text("저축") },
            trailingContent = { Text(money(current.savings), style = MaterialTheme.typography.titleLarge) }
        )
    }
    Button(onClick = { send(false) }, enabled = !busy && current.spending >= 500, modifier = Modifier.fillMaxWidth()) {
        Text("500원 이체")
    }
    OutlinedButton(onClick = { send(true) }, enabled = !busy && current.spending >= 500, modifier = Modifier.fillMaxWidth()) {
        Text("입금 실패 재현")
    }
    if (message.isNotEmpty()) Text(message, color = MaterialTheme.colorScheme.primary)
    HorizontalDivider()
    Text("이체 기록 · ${rows.size}건", style = MaterialTheme.typography.titleMedium)
    rows.forEach { entry ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("#${entry.id}   ${entry.account}")
            Text(if (entry.delta > 0) "+${money(entry.delta)}" else money(entry.delta))
        }
    }
    TextButton(onClick = close, enabled = !busy) { Text("지출 기록으로 돌아가기") }
}
