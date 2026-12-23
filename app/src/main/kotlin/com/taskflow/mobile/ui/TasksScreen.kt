package com.taskflow.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.mobile.MainActivity
import com.taskflow.mobile.data.TaskPriority

@Composable
fun TasksScreen(activity: MainActivity) {
    var showCreateDialog by remember { mutableStateOf(false) }
    val missingA11y = "missing-a11y-id" in activity.activeBugModes
    val smallScreenClip = "small-screen-clip" in activity.activeBugModes
    val visibleTasks = activity.tasks.filterNot { it.archived }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tasks",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TaskFlowColors.Text,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { activity.refreshTasks() },
                modifier = Modifier.testTag("refresh-tasks-btn")
            ) {
                Text("Refresh", fontSize = 13.sp)
            }
            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier.testTag("open-create-task")
            ) {
                Text("+ New Task", fontSize = 13.sp)
            }
        }

        activity.toastMessage?.let { toast ->
            Text(
                text = toast,
                color = TaskFlowColors.ToastGreenText,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .background(TaskFlowColors.ToastGreenBg, RoundedCornerShape(8.dp))
                    .padding(12.dp)
                    .testTag("status-toast")
            )
        }

        if (activity.isLoadingTasks) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(top = 36.dp)
                        .testTag("tasks-loading")
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tasks-scroll-list")
            ) {
                items(visibleTasks, key = { it.id }) { item ->
                    val cardModifier = Modifier
                        .fillMaxWidth()
                        .let { base ->
                            if (missingA11y) base else base.testTag("task-card-${item.id}")
                        }
                        .semantics(mergeDescendants = true) {}

                    Surface(
                        color = TaskFlowColors.Surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TaskFlowColors.Border),
                        modifier = cardModifier
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = item.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TaskFlowColors.Text,
                                modifier = if (missingA11y) {
                                    Modifier
                                } else {
                                    Modifier.testTag("task-title-${item.id}")
                                }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                PriorityBadge(id = item.id, priority = item.priority)
                                OutlinedButton(
                                    onClick = { activity.archiveTask(item.id) },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = TaskFlowColors.DangerSoft,
                                        contentColor = TaskFlowColors.Danger
                                    ),
                                    modifier = Modifier.testTag("task-archive-${item.id}")
                                ) {
                                    Text("Archive", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateTaskDialog(
            smallScreenClip = smallScreenClip,
            onDismiss = { showCreateDialog = false },
            onSave = { title, priority ->
                activity.createTask(title, priority)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun PriorityBadge(id: String, priority: TaskPriority) {
    val (bg, fg) = when (priority) {
        TaskPriority.HIGH -> TaskFlowColors.DangerSoft to TaskFlowColors.Danger
        TaskPriority.MEDIUM -> TaskFlowColors.WarnSoft to TaskFlowColors.Warn
        TaskPriority.LOW -> Color(0xFFEFF6FF) to Color(0xFF1D4ED8)
    }
    Text(
        text = "$id • ${priority.wireName}",
        fontFamily = FontFamily.Monospace,
        fontSize = 12.sp,
        color = fg,
        modifier = Modifier
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun CreateTaskDialog(
    smallScreenClip: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, TaskPriority) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var menuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Task") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task-title-input")
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("task-priority-picker")
                    ) {
                        Text("Priority: ${priority.wireName}")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        TaskPriority.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.wireName) },
                                onClick = {
                                    priority = option
                                    menuExpanded = false
                                },
                                modifier = Modifier.testTag("priority-option-${option.wireName}")
                            )
                        }
                    }
                }

                if (smallScreenClip) {
                    Spacer(modifier = Modifier.height(640.dp))
                }

                Button(
                    onClick = { onSave(title, priority) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save-task-btn")
                ) {
                    Text("Save Task")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
