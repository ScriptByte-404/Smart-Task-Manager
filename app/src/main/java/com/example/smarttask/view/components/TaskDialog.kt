package com.example.smarttask.view.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smarttask.model.Task
import com.example.smarttask.util.Constants
import com.example.smarttask.util.DateUtils

/** Add / edit dialog. Pass [initial] = null for a new task. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    initial: Task?,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    var priority by remember { mutableIntStateOf(initial?.priority ?: 1) }
    var category by remember { mutableStateOf(initial?.category ?: "General") }
    var due by remember { mutableStateOf(initial?.dueDate) }
    var showPicker by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme

    @Composable
    fun chip(selected: Boolean, label: String, onClick: () -> Unit) {
        FilterChip(
            selected = selected,
            onClick = onClick,
            label = { Text(label) },
            shape = RoundedCornerShape(12.dp),
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = scheme.primary,
                selectedLabelColor = scheme.onPrimary
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = scheme.surface,
        title = { Text(if (initial == null) "New task" else "Edit task") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppTextField(
                    value = title,
                    onValueChange = { title = it; titleError = false },
                    label = "Title",
                    icon = Icons.Default.Edit,
                    isError = titleError
                )
                AppTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = "Description (optional)",
                    singleLine = false
                )
                Text("Priority", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Constants.priorityNames.forEachIndexed { i, name ->
                        chip(priority == i, name) { priority = i }
                    }
                }
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Constants.categories.forEach { c ->
                        chip(category == c, c) { category = c }
                    }
                }
                Text("Due date", style = MaterialTheme.typography.labelLarge)
                Row {
                    OutlinedButton(
                        onClick = { showPicker = true },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.DateRange, null)
                        Spacer(Modifier.width(8.dp))
                        Text(due?.let { DateUtils.formatDue(it) } ?: "Pick a date")
                    }
                    if (due != null) {
                        TextButton(onClick = { due = null }) { Text("Clear") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isBlank()) {
                    titleError = true
                    return@TextButton
                }
                val base = initial ?: Task()
                onSave(
                    base.copy(
                        title = title.trim(),
                        description = desc.trim(),
                        priority = priority,
                        category = category,
                        dueDate = due
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = due)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    due = state.selectedDateMillis
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }
}
