package com.example.smarttask.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.smarttask.model.Task
import com.example.smarttask.repo.TaskRepo
import com.example.smarttask.repo.TaskRepoImpl

/** Holds the live task list and exposes add / edit / complete / delete actions. */
class TaskViewModel : ViewModel() {
    private val repo: TaskRepo = TaskRepoImpl()
    private var uid: String? = null
    private var stopListening: (() -> Unit)? = null

    var tasks by mutableStateOf<List<Task>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun start(userId: String) {
        if (uid == userId) return
        stop()
        uid = userId
        loading = true
        stopListening = repo.observeTasks(
            userId,
            onResult = { list -> tasks = list; loading = false },
            onError = { msg -> error = msg; loading = false }
        )
    }

    fun stop() {
        stopListening?.invoke()
        stopListening = null
        uid = null
        tasks = emptyList()
    }

    fun clearError() { error = null }

    fun save(task: Task) {
        val u = uid ?: return
        repo.save(u, task) { ok, msg -> if (!ok) error = msg.ifBlank { "Could not save the task." } }
    }

    fun toggle(task: Task) {
        val u = uid ?: return
        repo.setCompleted(u, task.id, !task.completed) { ok, msg ->
            if (!ok) error = msg.ifBlank { "Could not update the task." }
        }
    }

    fun delete(task: Task) {
        val u = uid ?: return
        repo.delete(u, task.id) { ok, msg ->
            if (!ok) error = msg.ifBlank { "Could not delete the task." }
        }
    }

    override fun onCleared() {
        stop()
        super.onCleared()
    }
}
