package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalItem
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicTeal
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningTrackerScreen(
    viewModel: TaskViewModel,
    onMenuClick: () -> Unit
) {
    val items by viewModel.allItems.collectAsState()
    val learningGoals = items.filter { it.type == "Learning" }

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modular Learning Planner", fontWeight = FontWeight.Bold) },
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
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Course")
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
            if (learningGoals.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.School, "School", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No learning items registered yet. Expand your limits!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(learningGoals, key = { it.id }) { course ->
                        LearningCourseCard(
                            course = course,
                            onModuleIncrement = {
                                viewModel.updateItemProgress(course, course.progressCurrent + 1)
                            },
                            onModuleDecrement = {
                                viewModel.updateItemProgress(course, course.progressCurrent - 1)
                            },
                            onDelete = {
                                viewModel.deleteItem(course)
                            }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            var topic by remember { mutableStateOf("") }
            var totalModules by remember { mutableStateOf("10") }
            var description by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Log New Learning Goal") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = topic,
                            onValueChange = { topic = it },
                            label = { Text("Topic (e.g. System Design, Java, AI)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = totalModules,
                            onValueChange = { totalModules = it },
                            label = { Text("Total Modules") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Notes / Course Details") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (topic.isNotBlank()) {
                                val total = totalModules.toIntOrNull() ?: 10
                                viewModel.addItem(
                                    title = topic,
                                    description = description,
                                    category = "Study",
                                    priority = "Medium",
                                    type = "Learning",
                                    recurrence = "One Time",
                                    dueDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000L), // default 1 month
                                    progressTarget = total,
                                    notes = "Learning log generated."
                                )
                                showAddDialog = false
                            }
                        }
                    ) {
                        Text("Add Target")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun LearningCourseCard(
    course: GoalItem,
    onModuleIncrement: () -> Unit,
    onModuleDecrement: () -> Unit,
    onDelete: () -> Unit
) {
    val total = course.progressTarget
    val completed = course.progressCurrent
    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(course.dueDate))

    // Select nice icon based on course topic
    val logo = when {
        course.title.contains("Java", ignoreCase = true) || course.title.contains("python", ignoreCase = true) -> Icons.Default.Code
        course.title.contains("design", ignoreCase = true) -> Icons.Default.GridOn
        course.title.contains("AI", ignoreCase = true) || course.title.contains("cloud", ignoreCase = true) -> Icons.Default.Cloud
        else -> Icons.Default.Bookmark
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(logo, null, tint = CosmicTeal, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Target Due: $dateStr", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (course.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(course.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Course Progress Velocity", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$completed of $total Modules completed", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CosmicAmber)
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { course.progressPercent / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = CosmicTeal,
                trackColor = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onModuleDecrement,
                    enabled = completed > 0,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
                ) {
                    Text("- Module")
                }

                Button(
                    onClick = onModuleIncrement,
                    enabled = completed < total,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("+ Mark Module Done")
                }
            }
        }
    }
}
