package com.example.smarttask.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Due dates come from the Material date picker as UTC midnight, so they are formatted in UTC. */
object DateUtils {
    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    fun formatDue(millis: Long): String {
        val f = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        f.timeZone = utc
        return f.format(Date(millis))
    }

    fun isDueToday(millis: Long): Boolean {
        val due = Calendar.getInstance(utc).apply { timeInMillis = millis }
        val now = Calendar.getInstance()
        return due.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                due.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
    }

    fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
