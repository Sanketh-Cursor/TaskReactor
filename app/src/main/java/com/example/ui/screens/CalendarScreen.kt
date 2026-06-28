package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalItem
import com.example.data.model.GymSession
import com.example.data.model.OfficeAttendance
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicCoral
import com.example.ui.theme.CosmicTeal
import com.example.ui.viewmodel.GymViewModel
import com.example.ui.viewmodel.OfficeViewModel
import com.example.ui.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    taskViewModel: TaskViewModel,
    gymViewModel: GymViewModel,
    officeViewModel: OfficeViewModel,
    onMenuClick: () -> Unit
) {
    val items by taskViewModel.allItems.collectAsState()
    val gymSessions by gymViewModel.sessions.collectAsState()
    val officeAttendance by officeViewModel.attendanceLogs.collectAsState()

    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    val currentMonthCalendar = remember { Calendar.getInstance() }

    var monthOffset by remember { mutableStateOf(0) }

    val activeMonthCal = remember(monthOffset) {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, monthOffset)
        cal
    }

    // Correlate events for the selected date
    val selectedYear = selectedDate.get(Calendar.YEAR)
    val selectedMonth = selectedDate.get(Calendar.MONTH)
    val selectedDay = selectedDate.get(Calendar.DAY_OF_MONTH)

    val matchingTasks = items.filter {
        val itemCal = Calendar.getInstance().apply { timeInMillis = it.dueDate }
        itemCal.get(Calendar.YEAR) == selectedYear &&
                itemCal.get(Calendar.MONTH) == selectedMonth &&
                itemCal.get(Calendar.DAY_OF_MONTH) == selectedDay
    }

    val matchingGym = gymSessions.filter {
        val gymCal = Calendar.getInstance().apply { timeInMillis = it.date }
        gymCal.get(Calendar.YEAR) == selectedYear &&
                gymCal.get(Calendar.MONTH) == selectedMonth &&
                gymCal.get(Calendar.DAY_OF_MONTH) == selectedDay
    }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val selectedDateStr = sdf.format(selectedDate.time)
    val matchingOffice = officeAttendance.filter { it.date == selectedDateStr }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Unified Life Calendar", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Month Swapper Header Page
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { monthOffset-- }) {
                    Icon(Icons.Default.ChevronLeft, "Prev Month")
                }
                val monthDisplay = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(activeMonthCal.time)
                Text(monthDisplay, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                IconButton(onClick = { monthOffset++ }) {
                    Icon(Icons.Default.ChevronRight, "Next Month")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Calendar Grid Calendar
            MonthGrid(
                activeMonthCal = activeMonthCal,
                selectedDate = selectedDate,
                onDateSelect = { selectedDate = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Event displays header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                val prettyDate = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(selectedDate.time)
                Text("Agenda for: $prettyDate", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            val noEvents = matchingTasks.isEmpty() && matchingGym.isEmpty() && matchingOffice.isEmpty()

            if (noEvents) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No goals, work logs, or exercises scheduled today.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Match tasks
                    items(matchingTasks) { task ->
                        CalendarEventRow(title = task.title, detail = "${task.type} • ${task.status}", color = CosmicTeal, typeText = task.type)
                    }

                    // Match gym sessions
                    items(matchingGym) { gym ->
                        CalendarEventRow(title = gym.workoutName, detail = "Gym tracked • ${gym.durationMinutes} mins done", color = CosmicAmber, typeText = "Gym")
                    }

                    // Match office hybrid
                    items(matchingOffice) { office ->
                        val checkIn = office.checkInTime?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it)) } ?: "--:--"
                        val checkOut = office.checkOutTime?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it)) } ?: "--:--"
                        CalendarEventRow(title = "Office Day", detail = "Checked Attendance: in $checkIn / out $checkOut", color = CosmicCoral, typeText = "Office")
                    }
                }
            }
        }
    }
}

@Composable
fun MonthGrid(
    activeMonthCal: Calendar,
    selectedDate: Calendar,
    onDateSelect: (Calendar) -> Unit
) {
    val tempCal = activeMonthCal.clone() as Calendar
    tempCal.set(Calendar.DAY_OF_MONTH, 1)

    val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday, etc.
    val maxDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Calculate days list
    val daysList = mutableListOf<Calendar?>()

    // Add prefix empty spaces for offset padding
    val prefixCount = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - Calendar.MONDAY
    for (i in 0 until prefixCount) {
        daysList.add(null)
    }

    for (day in 1..maxDays) {
        val dayCal = Calendar.getInstance().apply {
            timeInMillis = tempCal.timeInMillis
            set(Calendar.DAY_OF_MONTH, day)
        }
        daysList.add(dayCal)
    }

    // Grid row layout
    val weekdayHeaders = listOf("M", "T", "W", "T", "F", "S", "S")

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdayHeaders.forEach { text ->
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val rowsCount = (daysList.size + 6) / 7
        for (row in 0 until rowsCount) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                for (col in 0 until 7) {
                    val index = row * 7 + col
                    val dayCal = daysList.getOrNull(index)

                    if (dayCal == null) {
                        Box(modifier = Modifier.weight(1f))
                    } else {
                        val isSelected = selectedDate.get(Calendar.YEAR) == dayCal.get(Calendar.YEAR) &&
                                selectedDate.get(Calendar.MONTH) == dayCal.get(Calendar.MONTH) &&
                                selectedDate.get(Calendar.DAY_OF_MONTH) == dayCal.get(Calendar.DAY_OF_MONTH)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { onDateSelect(dayCal) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayCal.get(Calendar.DAY_OF_MONTH).toString(),
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarEventRow(title: String, detail: String, color: Color, typeText: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(typeText.take(4).uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(detail, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
