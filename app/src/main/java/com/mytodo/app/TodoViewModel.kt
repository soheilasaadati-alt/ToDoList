package com.mytodo.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mytodo.app.data.AppDatabase
import com.mytodo.app.data.Status
import com.mytodo.app.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Filter(val label: String) {
    ALL("همه"),
    PENDING("در انتظار"),
    DONE("انجام شد"),
    NOT_DONE("انجام نشد")
}

class TodoViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).taskDao()

    val filter = MutableStateFlow(Filter.ALL)
    val query = MutableStateFlow("")

    val all: StateFlow<List<Task>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visible: StateFlow<List<Task>> = combine(all, filter, query) { list, f, q ->
        list.filter { t ->
            val okFilter = when (f) {
                Filter.ALL -> true
                Filter.PENDING -> t.status == Status.PENDING
                Filter.DONE -> t.status == Status.DONE
                Filter.NOT_DONE -> t.status == Status.NOT_DONE
            }
            val text = q.trim()
            val okQuery = text.isEmpty() ||
                t.title.contains(text, true) ||
                t.details.contains(text, true) ||
                t.resultNote.contains(text, true)
            okFilter && okQuery
        }.sortedWith(
            compareBy<Task> {
                when (it.status) {
                    Status.PENDING -> 0
                    Status.NOT_DONE -> 1
                    else -> 2
                }
            }.thenBy { it.dueEpochDay ?: Long.MAX_VALUE }
                .thenByDescending { it.priority }
                .thenByDescending { it.createdAt }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(task: Task) = viewModelScope.launch { dao.upsert(task) }

    fun delete(task: Task) = viewModelScope.launch { dao.delete(task) }

    fun setStatus(task: Task, status: Int, note: String) = viewModelScope.launch {
        dao.upsert(
            task.copy(
                status = status,
                resultNote = note.trim(),
                finishedAt = if (status == Status.PENDING) null else System.currentTimeMillis()
            )
        )
    }

    fun clearDone() = viewModelScope.launch { dao.deleteDone() }
}
