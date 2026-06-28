package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalItem
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicCoral
import com.example.ui.theme.CosmicTeal
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsAndTasksScreen(
    viewModel: TaskViewModel,
    onMenuClick: () -> Unit
) {
    val items by viewModel.allItems.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    // Filters state
    var selectedTypeFilter by remember { mutableStateOf("All") }
    var selectedPriorityFilter by remember { mutableStateOf("All") }

    val filteredItems = items.filter {
        (selectedTypeFilter == "All" || it.type == selectedTypeFilter) &&
                (selectedPriorityFilter == "All" || it.priority == selectedPriorityFilter) &&
                (it.type != "Gym" && it.type != "Office") // Dedicated trackers filter
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Goals & Tasks", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_item_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Goal")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Filters row
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Type Filter Filter Dropdown
                FilterBadge(
                    label = "Type: $selectedTypeFilter",
                    active = selectedTypeFilter != "All",
                    onClick = {
                        selectedTypeFilter = when (selectedTypeFilter) {
                            "All" -> "Task"
                            "Task" -> "Habit"
                            "Habit" -> "Learning"
                            else -> "All"
                        }
                    }
                )

                // Priority Filter Badge
                FilterBadge(
                    label = "Priority: $selectedPriorityFilter",
                    active = selectedPriorityFilter != "All",
                    onClick = {
                        selectedPriorityFilter = when (selectedPriorityFilter) {
                            "All" -> "High"
                            "High" -> "Medium"
                            "Medium" -> "Low"
                            else -> "All"
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No active tasks or goals matching criteria.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        GoalItemCard(
                            item = item,
                            onStatusChange = { newStatus ->
                                viewModel.updateItemStatus(item, newStatus)
                            },
                            onProgressChange = { progress ->
                                viewModel.updateItemProgress(item, progress)
                            },
                            onDelete = {
                                viewModel.deleteItem(item)
                            }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddGoalDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { title, desc, cat, prio, type, rec, targetSteps, notes ->
                    viewModel.addItem(
                        title = title,
                        description = desc,
                        category = cat,
                        priority = prio,
                        type = type,
                        recurrence = rec,
                        dueDate = System.currentTimeMillis(),
                        progressTarget = targetSteps,
                        notes = notes
                    )
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun FilterBadge(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun GoalItemCard(
    item: GoalItem,
    onStatusChange: (String) -> Unit,
    onProgressChange: (Int) -> Unit,
    onDelete: () -> Unit
) {
    val completed = item.status == "Completed"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .testTag("goal_item_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (completed) MaterialTheme.colorScheme.surface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority color dot
                val prioColor = when (item.priority) {
                    "High" -> CosmicCoral
                    "Medium" -> CosmicAmber
                    else -> CosmicTeal
                }
                Box(
                    modifier = Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(prioColor)
                )
                Spacer(modifier = Modifier.width(8.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textDecoration = if (completed) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.type} • ${item.category}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Delete button
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Item",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (item.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-metrics / Page Counts or Habit ticks if applicable
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recurrence: ${item.recurrence}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${item.progressCurrent} / ${item.progressTarget}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CosmicTeal
                )
            }

            // Progression linear bar
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { item.progressPercent / 100f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = CosmicTeal,
                trackColor = MaterialTheme.colorScheme.outline
            )

            // Dynamic controller adjustments
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Progress Plus/Minus triggers
                IconButton(
                    onClick = { onProgressChange(item.progressCurrent - 1) },
                    enabled = item.progressCurrent > 0,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).size(36.dp)
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrement", modifier = Modifier.size(16.dp))
                }

                IconButton(
                    onClick = { onProgressChange(item.progressCurrent + 1) },
                    enabled = item.progressCurrent < item.progressTarget,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).size(36.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Increment", modifier = Modifier.size(16.dp))
                }

                Spacer(modifier = Modifier.weight(1f))

                // Completing Toggle Clickers
                Button(
                    onClick = {
                        val nextStatus = if (completed) "Not Started" else "Completed"
                        onStatusChange(nextStatus)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (completed) CosmicAmber else CosmicTeal
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (completed) "Re-open" else "Complete",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, String, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var priority by remember { mutableStateOf("Medium") }
    var type by remember { mutableStateOf("Task") }
    var recurrence by remember { mutableStateOf("One Time") }
    var targetValue by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Goal or Task", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline Title") },
                    modifier = Modifier.fillMaxWidth().testTag("add_title_field")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Type selector
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Goal Type", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.clickable {
                            type = when (type) {
                                "Task" -> "Habit"
                                "Habit" -> "Learning"
                                else -> "Task"
                            }
                        }) {
                            Text(type, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                    }

                    // Priority selector
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Priority", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.clickable {
                            priority = when (priority) {
                                "Low" -> "Medium"
                                "Medium" -> "High"
                                else -> "Low"
                            }
                        }) {
                            Text(priority, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Recurrence
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recurrence", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.clickable {
                            recurrence = when (recurrence) {
                                "One Time" -> "Daily"
                                "Daily" -> "Weekly"
                                "Weekly" -> "Monthly"
                                "Monthly" -> "Yearly"
                                else -> "One Time"
                            }
                        }) {
                            Text(recurrence, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                    }

                    OutlinedTextField(
                        value = targetValue,
                        onValueChange = { targetValue = it },
                        label = { Text("Target Units") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Initial Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val progressTargetInt = targetValue.toIntOrNull() ?: 1
                        onAdd(title, description, category, priority, type, recurrence, progressTargetInt, notes)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
