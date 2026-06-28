package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicCoral
import com.example.ui.theme.CosmicTeal
import com.example.ui.viewmodel.OfficeViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficeTrackerScreen(
    viewModel: OfficeViewModel,
    onMenuClick: () -> Unit
) {
    val attendance by viewModel.attendanceLogs.collectAsState()
    val stats = viewModel.getCurrentWeekStats()
    var targetInput by remember { mutableStateOf(viewModel.getRequiredDays().toString()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Office Hybrid Work Attendance", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats Panel
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Weekly Attendance Status",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            OfficeStatValue(label = "Required", value = stats.requiredDays.toString())
                            OfficeStatValue(label = "Completed", value = stats.completedDays.toString(), color = CosmicTeal)
                            OfficeStatValue(label = "Remaining", value = stats.remainingDays.toString(), color = if (stats.isAtRisk) CosmicCoral else CosmicAmber)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Weekly Completion Progress: ${stats.completionPercent}%",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { stats.completionPercent / 100f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = CosmicTeal,
                            trackColor = MaterialTheme.colorScheme.outline
                        )

                        if (stats.isAtRisk) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CosmicCoral.copy(alpha = 0.2f))
                                    .padding(8.dp)
                            ) {
                                Icon(Icons.Default.Warning, null, tint = CosmicCoral, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Target looks at risk! Reschedule check-ins immediately.",
                                    fontSize = 12.sp,
                                    color = CosmicCoral,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions: check-in / check-out
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active Logs Workspace", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { viewModel.checkInToday() },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicTeal),
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Login, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check In", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { viewModel.checkOutToday() },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicAmber),
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Logout, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Check Out", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Target Settings Configuration
            item {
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
                        Column {
                            Text("Target Requirement", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Configure mandatory weekly days in office", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            IconButton(onClick = {
                                val current = viewModel.getRequiredDays()
                                if (current > 1) {
                                    viewModel.setRequiredDays(current - 1)
                                    targetInput = (current - 1).toString()
                                }
                            }) { Icon(Icons.Default.Remove, null) }
                            Text(viewModel.getRequiredDays().toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            IconButton(onClick = {
                                val current = viewModel.getRequiredDays()
                                if (current < 7) {
                                    viewModel.setRequiredDays(current + 1)
                                    targetInput = (current + 1).toString()
                                }
                            }) { Icon(Icons.Default.Add, null) }
                        }
                    }
                }
            }

            // Attendance history title
            item {
                Text(
                    text = "Weekly History Log",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (attendance.isEmpty()) {
                item {
                    Text(
                        "No office checks recorded for this month.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            } else {
                items(attendance, key = { it.date }) { log ->
                    AttendanceHistoryRow(log = log, onDelete = { viewModel.deleteAttendance(log.date) })
                }
            }
        }
    }
}

@Composable
fun OfficeStatValue(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AttendanceHistoryRow(log: com.example.data.model.OfficeAttendance, onDelete: () -> Unit) {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    val inStr = log.checkInTime?.let { sdf.format(Date(it)) } ?: "--:--"
    val outStr = log.checkOutTime?.let { sdf.format(Date(it)) } ?: "--:--"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(log.date, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("In: $inStr • Out: $outStr", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Cancel check", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
