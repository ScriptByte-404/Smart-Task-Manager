package com.example.smarttask.repo

import com.example.smarttask.model.Task
import com.google.firebase.firestore.FirebaseFirestore

class TaskRepoImpl : TaskRepo {
    private val db = FirebaseFirestore.getInstance()

    private fun col(uid: String) =
        db.collection("users").document(uid).collection("tasks")

    override fun observeTasks(
        uid: String,
        onResult: (List<Task>) -> Unit,
        onError: (String) -> Unit
    ): () -> Unit {
        val registration = col(uid).addSnapshotListener { snap, err ->
            if (err != null) {
                onError(err.localizedMessage ?: "Could not load tasks.")
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { d ->
                d.toObject(Task::class.java)?.also { it.id = d.id }
            } ?: emptyList()
            onResult(list)
        }
        return { registration.remove() }
    }

    override fun save(uid: String, task: Task, callback: (Boolean, String) -> Unit) {
        val ref = if (task.id.isBlank()) col(uid).document() else col(uid).document(task.id)
        ref.set(task.copy(id = ref.id)).addOnCompleteListener { t ->
            callback(t.isSuccessful, t.exception?.localizedMessage ?: "")
        }
    }

    override fun setCompleted(
        uid: String, taskId: String, done: Boolean, callback: (Boolean, String) -> Unit
    ) {
        col(uid).document(taskId).update("completed", done).addOnCompleteListener { t ->
            callback(t.isSuccessful, t.exception?.localizedMessage ?: "")
        }
    }

    override fun delete(uid: String, taskId: String, callback: (Boolean, String) -> Unit) {
        col(uid).document(taskId).delete().addOnCompleteListener { t ->
            callback(t.isSuccessful, t.exception?.localizedMessage ?: "")
        }
    }
}
