// JunyoungJung · 2026-12-17
package org.androidatlas.ledger

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val ledger: Ledger by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xff00685c))) {
                LedgerScreen(ledger)
            }
        }
    }
}

class Ledger(app: Application) : AndroidViewModel(app) {
    private val transfers = androidx.room.Room.databaseBuilder(
        app, TransferDb::class.java, "transfer.db"
    ).build()
    val transferDao = transfers.transfers()
    var showingTransfer by mutableStateOf(false)

    override fun onCleared() {
        transfers.close()
    }

    val book = Expenses(LedgerDb.get(app).expenses())
    var day by mutableStateOf(LocalDate.of(2026, 12, 30))
    var draft by mutableStateOf("")
    var message by mutableStateOf("")
    var busy by mutableStateOf(false)
    var editing by mutableStateOf<Long?>(null)

    fun select(row: Expense) {
        day = LocalDate.parse(row.day)
        editing = row.id
        draft = row.won.toString()
        message = ""
    }

    fun finish(result: String) {
        editing = null
        draft = ""
        message = result
    }

    fun submit() = write {
        val id = editing
        val saved = if (id == null) {
            saveExpense(day.toString(), draft, book::add)
        } else {
            book.edit(id, draft)
        }
        if (saved) finish(if (id == null) "저장했습니다" else "#$id 금액을 수정했습니다")
        else message = "1원 이상을 숫자만 써서 입력하세요"
    }

    fun delete(id: Long) = write {
        book.delete(id)
        message = "#$id 거래를 삭제했습니다"
    }

    private fun write(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "변경 실패 · 거래 내역을 확인하세요"
            } finally {
                busy = false
            }
        }
    }
}

fun money(value: Number) = String.format(Locale.KOREA, "%,d원", value)

@Composable
fun LedgerScreen(ledger: Ledger) {
    val focus = LocalFocusManager.current
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (ledger.showingTransfer) {
            TransferPanel(ledger.transferDao) { ledger.showingTransfer = false }
            return@Column
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("지출 기록", style = MaterialTheme.typography.headlineMedium)
            TextButton(
                onClick = { focus.clearFocus(); ledger.showingTransfer = true },
                enabled = !ledger.busy && ledger.editing == null
            ) { Text("계정 이체") }
        }
        Text("거래일  ${ledger.day}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("2026-12-30", "2026-12-31", "2027-01-01").forEach {
                val date = LocalDate.parse(it)
                FilterChip(
                    selected = date == ledger.day,
                    onClick = { ledger.day = date; ledger.message = "" },
                    enabled = !ledger.busy && ledger.editing == null,
                    label = { Text("${date.monthValue}월 ${date.dayOfMonth}일") }
                )
            }
        }
        OutlinedTextField(
            value = ledger.draft,
            onValueChange = { ledger.draft = it; ledger.message = "" },
            label = { Text("지출액 (원)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !ledger.busy,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Button(
            onClick = { focus.clearFocus(); ledger.submit() },
            enabled = !ledger.busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text(ledger.editing?.let { "#$it 수정 저장" } ?: "지출 저장") }
        if (ledger.editing != null) {
            TextButton(onClick = { ledger.finish("") }, enabled = !ledger.busy) {
                Text("수정 취소")
            }
        }
        if (ledger.message.isNotEmpty()) Text(ledger.message)
        HorizontalDivider()
        Receipts(ledger)
    }
}

@Composable
fun Receipts(ledger: Ledger) {
    val month = YearMonth.from(ledger.day)
    key(month) {
        val query = remember(ledger) { ledger.book.month(month) }
        val rows by query.collectAsStateWithLifecycle(emptyList())
        Text("$month · ${rows.size}건")
        Text("월 합계  ${money(total(rows))}", style = MaterialTheme.typography.headlineSmall)
        rows.forEach { row ->
            key(row.id) { Receipt(row, ledger) }
        }
    }
}

@Composable
fun Receipt(row: Expense, ledger: Ledger) {
    var confirm by remember { mutableStateOf(false) }
    val enabled = !ledger.busy && ledger.editing == null
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text("#${row.id}   ${row.day}")
            Text(money(row.won), style = MaterialTheme.typography.titleMedium)
        }
        TextButton(onClick = { ledger.select(row) }, enabled = enabled && ledger.draft.isEmpty()) {
            Text("수정")
        }
        TextButton(onClick = { confirm = true }, enabled = enabled) { Text("삭제") }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("#${row.id} 거래를 삭제할까요?") },
            text = { Text("${row.day} · ${money(row.won)}") },
            confirmButton = {
                TextButton(onClick = { confirm = false; ledger.delete(row.id) }) { Text("삭제") }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text("취소") }
            }
        )
    }
}
