package com.example.smarttask.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smarttask.model.Task
import com.example.smarttask.ui.theme.BrandEnd
import com.example.smarttask.ui.theme.BrandStart
import com.example.smarttask.ui.theme.SmartTaskTheme
import com.example.smarttask.util.Constants
import com.example.smarttask.util.DateUtils
import com.example.smarttask.util.launchAndFinish
import com.example.smarttask.util.launchClearTask
import com.example.smarttask.view.components.AppTextField
import com.example.smarttask.view.components.TaskCard
import com.example.smarttask.view.components.TaskDialog
import com.example.smarttask.viewmodel.TaskViewModel
import com.example.smarttask.viewmodel.UserViewModel

class DashboardActivity : ComponentActivity() {
    private val userVm: UserViewModel by viewModels()
    private val taskVm: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val user = userVm.currentUser()
        if (user == null || !user.verified) {
            launchAndFinish(LoginActivity::class.java)
            return
        }
        taskVm.start(user.uid)

        setContent {
            SmartTaskTheme {
                DashboardScreen(
                    vm = taskVm,
                    userName = user.name,
                    onLogout = {
                        taskVm.stop()
                        userVm.logout()
                        launchClearTask(LoginActivity::class.java)
                    }
                )
            }
        }
    }
}

@Composable
private fun DashboardScreen(vm: TaskViewModel, userName: String, onLogout: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }
    var editing by remember { mutableStateOf<Task?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(vm.error) {
        vm.error?.let {
            snackbar.showSnackbar(it)
            vm.clearError()
        }
    }

    val visible = remember(vm.tasks, query, filter) {
        vm.tasks
            .filter { t ->
                (query.isBlank() ||
                        t.title.contains(query, ignoreCase = true) ||
                        t.description.contains(query, ignoreCase = true)) &&
                        when (filter) {
                            "Today" -> !t.completed && t.dueDate?.let { DateUtils.isDueToday(it) } == true
                            "Overdue" -> t.overdue()
                            "Done" -> t.completed
                            else -> true
                        }
            }
            .sortedWith(
                compareBy<Task> { it.completed }
                    .thenByDescending { it.smartScore() }
                    .thenBy { it.dueDate ?: Long.MAX_VALUE }
            )
    }

    val total = vm.tasks.size
    val done = vm.tasks.count { it.completed }
    val overdue = vm.tasks.count { it.overdue() }

    Scaffold(
        containerColor = scheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editing = null; showDialog = true },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("New task") },
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary
            )
        }
    ) { pad ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp,
                top = pad.calculateTopPadding() + 12.dp,
                bottom = pad.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { GreetingRow(userName, onLogout) }
            item { SummaryCard(done = done, total = total, overdue = overdue) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(
                        value = query, onValueChange = { query = it },
                        label = "Search tasks", icon = Icons.Default.Search
                    )
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Constants.filters.forEach { f ->
                            FilterChip(
                                selected = filter == f,
                                onClick = { filter = f },
                                label = { Text(f) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = scheme.primary,
                                    selectedLabelColor = scheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            when {
                vm.loading -> item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                visible.isEmpty() -> item { EmptyState(hasTasks = total > 0) }
                else -> items(visible, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onToggle = { vm.toggle(task) },
                        onEdit = { editing = task; showDialog = true },
                        onDelete = { vm.delete(task) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        TaskDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { vm.save(it); showDialog = false }
        )
    }
}

@Composable
private fun GreetingRow(userName: String, onLogout: () -> Unit) {
    val firstName = userName.trim().substringBefore(' ').ifBlank { "there" }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                DateUtils.greeting(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(firstName, style = MaterialTheme.typography.headlineSmall)
        }
        FilledTonalIconButton(onClick = onLogout) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Log out")
        }
    }
}

@Composable
private fun SummaryCard(done: Int, total: Int, overdue: Int) {
    val left = total - done
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(BrandStart, BrandEnd)))
            .padding(20.dp)
    ) {
        Text(
            "Your progress",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White.copy(alpha = 0.8f)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "$done of $total tasks done",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(14.dp))
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else done / total.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.25f)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (overdue > 0) "$left to go  •  $overdue overdue" else "$left to go",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@Composable
private fun EmptyState(hasTasks: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.CheckCircle, null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (hasTasks) "No matching tasks" else "No tasks yet",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            if (hasTasks) "Try a different filter or search." else "Tap “New task” to add your first one.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
