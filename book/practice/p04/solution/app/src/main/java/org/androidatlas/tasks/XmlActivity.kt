// JunyoungJung · 2026-12-17
package org.androidatlas.tasks

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.core.view.*
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.*
import androidx.recyclerview.widget.*
import kotlinx.coroutines.launch
import org.androidatlas.tasks.databinding.*

class XmlActivity : ComponentActivity() {
    private val model: TaskModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = TaskScreenBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ViewCompat.setOnApplyWindowInsetsListener(ui.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        val adapter = TaskAdapter(model::check, model::open)
        ui.rows.layoutManager = LinearLayoutManager(this)
        ui.rows.adapter = adapter
        ui.draft.doAfterTextChanged { model.edit(it.toString()) }
        ui.water.setOnClickListener { model.edit("물 주기") }
        ui.read.setOnClickListener { model.edit("책 읽기") }
        ui.add.setOnClickListener { model.add() }
        ui.all.setOnClickListener { model.filter(false) }
        ui.pending.setOnClickListener { model.filter(true) }
        ui.reject.setOnClickListener { model.arm() }
        ui.back.setOnClickListener { model.close() }
        val back = onBackPressedDispatcher.addCallback(this, false) { model.close() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.board.collect { board ->
                    val panel = board.panel
                    val detail = board.detail
                    back.isEnabled = detail != null
                    ui.listPane.isVisible = detail == null
                    ui.details.isVisible = detail != null
                    if (detail != null) {
                        ui.description.text = "할 일 상세  #${detail.id}\n${detail.title}\n" +
                            if (detail.done) "완료" else "미완료"
                    }
                    ui.summary.text = "오늘 할 일   ·   남은 일 ${board.left}개"
                    if (ui.draft.text.toString() != panel.draft) {
                        ui.draft.setText(panel.draft)
                        ui.draft.setSelection(panel.draft.length)
                    }
                    ui.add.isEnabled = panel.draft.isNotBlank()
                    ui.all.isEnabled = panel.pending
                    ui.pending.isEnabled = !panel.pending
                    ui.reject.isChecked = panel.reject
                    val visible = board.visible
                    ui.empty.isVisible = visible.isEmpty()
                    adapter.submitList(visible)
                }
            }
        }
    }
}

object TaskDiff : DiffUtil.ItemCallback<Task>() {
    override fun areItemsTheSame(old: Task, new: Task) = old.id == new.id
    override fun areContentsTheSame(old: Task, new: Task) = old == new
}

class TaskAdapter(
    private val check: (Task) -> Unit,
    private val open: (Long) -> Unit
) : ListAdapter<Task, TaskAdapter.Holder>(TaskDiff) {
    class Holder(val row: TaskRowBinding) : RecyclerView.ViewHolder(row.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(TaskRowBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val task = getItem(position)
        with(holder.row) {
            title.text = "${task.title}\n#${task.id}  ·  " + if (task.done) "완료" else "미완료"
            done.contentDescription = "#${task.id} 완료"
            done.isChecked = task.done
            done.setOnClickListener {
                // CheckBox가 먼저 바꾼 표시를 되돌리고 승인된 목록을 기다린다.
                done.isChecked = task.done
                check(task)
            }
            open.setOnClickListener { this@TaskAdapter.open(task.id) }
            title.setOnClickListener { this@TaskAdapter.open(task.id) }
        }
    }
}
