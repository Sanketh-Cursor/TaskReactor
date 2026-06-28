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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GymExercise
import com.example.data.model.GymSession
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicTeal
import com.example.ui.viewmodel.GymViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymTrackerScreen(
    viewModel: GymViewModel,
    onMenuClick: () -> Unit
) {
    val sessions by viewModel.sessions.collectAsState()
    val personalRecords by viewModel.personalRecords.collectAsState()

    var activeTab by remember { mutableStateOf("History") }
    var showAddWorkout by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gym & Athletic Tracker", fontWeight = FontWeight.Bold) },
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
            if (activeTab == "History") {
                FloatingActionButton(
                    onClick = { showAddWorkout = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Log Session")
                }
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
            // Summary Banner
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryTile(label = "Weekly sessions", count = viewModel.getWeeklyWorkoutCount(), modifier = Modifier.weight(1f))
                SummaryTile(label = "Monthly sessions", count = viewModel.getMonthlyWorkoutCount(), modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation tabs - History vs Records
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabBadge(label = "Workout History", active = activeTab == "History", onClick = { activeTab = "History" }, modifier = Modifier.weight(1f))
                TabBadge(label = "Personal Records", active = activeTab == "Records", onClick = { activeTab = "Records" }, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (activeTab == "History") {
                if (sessions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.FitnessCenter, "Gym", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No workouts recorded yet. Lift heavy today!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(sessions, key = { it.id }) { session ->
                            var expanded by remember { mutableStateOf(false) }
                            var exercisesList by remember { mutableStateOf<List<GymExercise>>(emptyList()) }

                            LaunchedEffect(expanded) {
                                if (expanded && exercisesList.isEmpty()) {
                                    exercisesList = viewModel.getExercisesForSession(session.id)
                                }
                            }

                            WorkoutSessionCard(
                                session = session,
                                exercises = exercisesList,
                                expanded = expanded,
                                onExpandToggle = { expanded = !expanded },
                                onDelete = { viewModel.deleteSession(session.id) }
                            )
                        }
                    }
                }
            } else {
                // Personal Records List
                if (personalRecords.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        Text("Personal Records will generate automatically once sets are saved.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(personalRecords.entries.toList()) { entry ->
                            PrCard(exercise = entry.key, maxWeight = entry.value)
                        }
                    }
                }
            }
        }

        if (showAddWorkout) {
            AddWorkoutBottomSheet(
                onDismiss = { showAddWorkout = false },
                onAddWorkout = { workoutName, duration, exercisesGroup ->
                    viewModel.insertSession(workoutName, duration, exercisesGroup)
                    showAddWorkout = false
                }
            )
        }
    }
}

@Composable
fun SummaryTile(label: String, count: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(count.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CosmicTeal)
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TabBadge(label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun WorkoutSessionCard(
    session: GymSession,
    exercises: List<GymExercise>,
    expanded: Boolean,
    onExpandToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = SimpleDateFormat("EEE, MMM dd 'at' HH:mm", Locale.getDefault()).format(Date(session.date))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .clickable { onExpandToggle() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FitnessCenter, null, tint = CosmicTeal)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.workoutName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("$dateStr • ${session.durationMinutes} mins", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                if (exercises.isEmpty()) {
                    Text("Loading sets...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    exercises.forEach { ex ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(ex.exerciseName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            Text("${ex.sets} sets x ${ex.reps} reps @ ${ex.weight} lbs", fontSize = 13.sp, color = CosmicAmber)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrCard(exercise: String, maxWeight: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Stars, "PR", tint = CosmicAmber)
                Spacer(modifier = Modifier.width(12.dp))
                Text(exercise, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Text("$maxWeight lbs", color = CosmicTeal, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddWorkoutBottomSheet(
    onDismiss: () -> Unit,
    onAddWorkout: (String, Int, List<GymExercise>) -> Unit
) {
    var workoutName by remember { mutableStateOf("") }
    var durationMinutes by remember { mutableStateOf("45") }

    // Exercises dynamic log list
    val loggedExercises = remember { mutableStateListOf<GymExercise>() }

    var itemExerciseName by remember { mutableStateOf("") }
    var itemSets by remember { mutableStateOf("3") }
    var itemReps by remember { mutableStateOf("10") }
    var itemWeight by remember { mutableStateOf("135") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Gym Workout") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = workoutName,
                        onValueChange = { workoutName = it },
                        label = { Text("Workout Name (e.g. Chest/Triceps)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = durationMinutes,
                        onValueChange = { durationMinutes = it },
                        label = { Text("Duration (mins)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Add Exercises to Session", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                item {
                    Column(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = itemExerciseName,
                            onValueChange = { itemExerciseName = it },
                            label = { Text("Exercise Name") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = itemSets,
                                onValueChange = { itemSets = it },
                                label = { Text("Sets") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = itemReps,
                                onValueChange = { itemReps = it },
                                label = { Text("Reps") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = itemWeight,
                                onValueChange = { itemWeight = it },
                                label = { Text("Weight (lbs)") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                if (itemExerciseName.isNotBlank()) {
                                    loggedExercises.add(
                                        GymExercise(
                                            sessionId = 0,
                                            exerciseName = itemExerciseName,
                                            sets = itemSets.toIntOrNull() ?: 3,
                                            reps = itemReps.toIntOrNull() ?: 10,
                                            weight = itemWeight.toFloatOrNull() ?: 135f
                                        )
                                    )
                                    itemExerciseName = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Append Exercise")
                        }
                    }
                }

                item {
                    Text("Session Exercises: (${loggedExercises.size})", fontWeight = FontWeight.Bold)
                }

                items(loggedExercises) { ex ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ex.exerciseName, fontSize = 13.sp)
                        Text("${ex.sets}x${ex.reps} @ ${ex.weight}lbs", fontSize = 12.sp, color = CosmicAmber)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (workoutName.isNotBlank()) {
                        val duration = durationMinutes.toIntOrNull() ?: 45
                        onAddWorkout(workoutName, duration, loggedExercises.toList())
                    }
                },
                enabled = workoutName.isNotBlank() && loggedExercises.isNotEmpty()
            ) {
                Text("Log Workout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
