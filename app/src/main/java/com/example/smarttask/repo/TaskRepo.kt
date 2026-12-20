package com.example.smarttask.repo

import com.example.smarttask.model.Task

interface TaskRepo {
    /** Live updates. Returns a function that stops listening. */
    fun observeTasks(
        uid: String,
        onResult: (List<Task>) -> Unit,
        onError: (String) -> Unit
    ): () -> Unit

    fun save(uid: String, task: Task, callback: (Boolean, String) -> Unit)
    fun setCompleted(uid: String, taskId: String, done: Boolean, callback: (Boolean, String) -> Unit)
    fun delete(uid: String, taskId: String, callback: (Boolean, String) -> Unit)
}
