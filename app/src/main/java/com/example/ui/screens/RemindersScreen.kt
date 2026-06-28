package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalItem
import com.example.receiver.TaskAlarmScheduler
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    taskViewModel: TaskViewModel,
    onMenuClick: () -> Unit
) {
    val items by taskViewModel.allItems.collectAsState()
    val context = LocalContext.current
    val scheduler = remember { TaskAlarmScheduler(context) }

    val reminders = items.filter { it.reminderTime != null }

    var showInputDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Alarms & Reminders", fontWeight = FontWeight.Bold) },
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
                onClick = { showInputDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create Reminder")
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
            if (reminders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No active alarms or timers scheduled.",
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
                    items(reminders, key = { it.id }) { reminder ->
                        ReminderCard(
                            reminder = reminder,
                            onCancel = {
                                scheduler.cancelAlarm(reminder.id)
                                taskViewModel.updateItemStatus(reminder, "Cancelled")
                                // Delete appointment or edit reminderTime
                                taskViewModel.deleteItem(reminder)
                            }
                        )
                    }
                }
            }
        }

        if (showInputDialog) {
            var title by remember { mutableStateOf("") }
            var description by remember { mutableStateOf("") }
            var selectedCalendar by remember { mutableStateOf(Calendar.getInstance()) }
            var pattern by remember { mutableStateOf("One Time") }

            AlertDialog(
                onDismissRequest = { showInputDialog = false },
                title = { Text("Set New Trigger Action") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Header") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Summary detail") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Select Date button
                        Button(
                            onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        selectedCalendar.set(Calendar.YEAR, year)
                                        selectedCalendar.set(Calendar.MONTH, month)
                                        selectedCalendar.set(Calendar.DAY_OF_MONTH, day)
                                    },
                                    selectedCalendar.get(Calendar.YEAR),
                                    selectedCalendar.get(Calendar.MONTH),
                                    selectedCalendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val format = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                            Text("Set Date: ${format.format(selectedCalendar.time)}")
                        }

                        // Select Time button
                        Button(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, hour, minute ->
                                        selectedCalendar.set(Calendar.HOUR_OF_DAY, hour)
                                        selectedCalendar.set(Calendar.MINUTE, minute)
                                        selectedCalendar.set(Calendar.SECOND, 0)
                                    },
                                    selectedCalendar.get(Calendar.HOUR_OF_DAY),
                                    selectedCalendar.get(Calendar.MINUTE),
                                    true
                                ).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
                            Text("Set Time: ${format.format(selectedCalendar.time)}")
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                val triggerMs = selectedCalendar.timeInMillis
                                taskViewModel.addItem(
                                    title = title,
                                    description = description,
                                    category = "Reminder",
                                    priority = "Medium",
                                    type = "Task",
                                    recurrence = pattern,
                                    dueDate = triggerMs,
                                    reminderTime = triggerMs,
                                    notes = "Alarm configuration action"
                                )
                                // Schedule alarm
                                scheduler.scheduleAlarm(
                                    itemId = System.currentTimeMillis().toInt().coerceIn(1, 999999),
                                    title = title,
                                    message = description,
                                    timeMs = triggerMs
                                )
                                showInputDialog = false
                            }
                        }
                    ) {
                        Text("Register")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showInputDialog = false }) {
                        Text("Dismiss")
                    }
                }
            )
        }
    }
}

@Composable
fun ReminderCard(reminder: GoalItem, onCancel: () -> Unit) {
    val dateString = reminder.reminderTime?.let {
        SimpleDateFormat("EEE, MMM dd 'at' HH:mm", Locale.getDefault()).format(Date(it))
    } ?: "Unscheduled"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = reminder.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = reminder.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateString,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            IconButton(onClick = onCancel) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Cancel Alarm", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
