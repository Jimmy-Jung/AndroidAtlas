// JunyoungJung · 2026-12-17
package org.androidatlas.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val model: TaskModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("TaskPair", "onCreate restored=${savedInstanceState != null}")
        enableEdgeToEdge()
        setContent { Tasks(model) }
    }
}

@Composable
fun Tasks(model: TaskModel) {
    val board by model.board.collectAsStateWithLifecycle()
    val panel = board.panel
    val detail = board.detail
    Page {
        if (detail == null) {
            Title(board.left)
            Editor(panel.draft, model::edit, model::add)
            Filters(panel.pending, model::filter, panel.reject, model::arm)
            TaskList(board.visible, model::check, model::open)
        } else {
            BackHandler { model.close() }
            Detail(detail, model::close)
        }
    }
}
