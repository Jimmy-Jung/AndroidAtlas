// JunyoungJung · 2026-12-17
package org.androidatlas.books

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp

@Composable
fun BookPage(
    busy: Boolean,
    onSearch: (String) -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    var query by rememberSaveable { mutableStateOf("Kotlin") }
    val focus = LocalFocusManager.current
    MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xff176758))) {
        Surface(Modifier.fillMaxSize(), color = Color(0xfff8faf7)) {
            Column(
                Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("도서 검색", style = MaterialTheme.typography.headlineMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        label = { Text("검색어") }, modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = query.isNotBlank() && !busy,
                        onClick = {
                            focus.clearFocus()
                            onSearch(query.trim())
                        }
                    ) { Text("검색") }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (word in listOf("Kotlin", "empty", "drop", "error", "A", "B")) {
                        FilterChip(selected = query == word, onClick = { query = word }, label = { Text(word) })
                    }
                }
                HorizontalDivider()
                content()
            }
        }
    }
}
