package com.example.smarttask.view.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.smarttask.model.Task
import com.example.smarttask.util.Constants
import com.example.smarttask.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: Task,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val priorityColor = Constants.priorityColors[task.priority.coerceIn(0, 2)]
    val overdue = task.overdue()

    Surface(
        onClick = onEdit,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = scheme.surface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        shadowElevation = 1.dp
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // priority stripe
            Box(
                Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(if (task.completed) scheme.outlineVariant else priorityColor)
            )
            Row(
                Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = task.completed, onCheckedChange = { onToggle() })
                Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                    Text(
                        task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (task.completed) scheme.onSurfaceVariant else scheme.onSurface,
                        textDecoration = if (task.completed) TextDecoration.LineThrough else null,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (task.description.isNotBlank()) {
                        Text(
                            task.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            task.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onPrimaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(scheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                        task.dueDate?.let { due ->
                            val tint = if (overdue) scheme.error else scheme.onSurfaceVariant
                            Icon(
                                Icons.Default.DateRange, null,
                                tint = tint, modifier = Modifier.size(14.dp)
                            )
                            Text(
                                if (overdue) "Overdue • ${DateUtils.formatDue(due)}"
                                else DateUtils.formatDue(due),
                                style = MaterialTheme.typography.labelSmall,
                                color = tint
                            )
                        }
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete task",
                        tint = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
