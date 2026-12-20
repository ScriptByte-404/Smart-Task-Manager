package com.example.smarttask.model

private const val DAY_MS = 86_400_000L

/** A single task. Stored in Firestore at users/{uid}/tasks/{id}. */
data class Task(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var priority: Int = 1,              // 0 = Low, 1 = Medium, 2 = High
    var category: String = "General",
    var dueDate: Long? = null,          // UTC midnight of the due day (from the date picker)
    var completed: Boolean = false,
    var createdAt: Long = System.currentTimeMillis()
) {
    /** Higher score = more urgent. Drives the "smart" ordering. */
    fun smartScore(now: Long = System.currentTimeMillis()): Double {
        var score = priority * 20.0
        val d = dueDate
        if (d != null) {
            val hoursLeft = (d + DAY_MS - now) / 3_600_000.0
            score += when {
                hoursLeft < 0 -> 100.0
                hoursLeft < 24 -> 60.0
                hoursLeft < 72 -> 30.0
                hoursLeft < 168 -> 10.0
                else -> 0.0
            }
        }
        return score
    }

    /** A task is overdue once the whole due day has passed. */
    fun overdue(now: Long = System.currentTimeMillis()): Boolean {
        val d = dueDate
        return !completed && d != null && d + DAY_MS <= now
    }
}
