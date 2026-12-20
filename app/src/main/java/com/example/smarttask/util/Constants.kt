package com.example.smarttask.util

import com.example.smarttask.ui.theme.PriorityHigh
import com.example.smarttask.ui.theme.PriorityLow
import com.example.smarttask.ui.theme.PriorityMedium

object Constants {
    val categories = listOf("General", "Study", "Work", "Personal", "Health")
    val priorityNames = listOf("Low", "Medium", "High")
    val priorityColors = listOf(PriorityLow, PriorityMedium, PriorityHigh)
    val filters = listOf("All", "Today", "Overdue", "Done")
}
