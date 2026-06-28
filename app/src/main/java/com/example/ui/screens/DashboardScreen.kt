package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.OfficeViewModel
import com.example.ui.viewmodel.TaskViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    taskViewModel: TaskViewModel,
    officeViewModel: OfficeViewModel,
    onMenuClick: () -> Unit
) {
    val items by taskViewModel.allItems.collectAsState()
    val carryHistory by taskViewModel.carryHistory.collectAsState()
    val officeStats = officeViewModel.getCurrentWeekStats()

    var selectedInterval by remember { mutableStateOf("Weekly") }
    val isDark = isSystemInDarkTheme()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Task Reactor Workspace", fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif, fontWeight = FontWeight.Bold) },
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
            // Hero Welcome Banner (Stylized Large Bento card)
            item {
                HeroBanner(items = items)
            }

            // Today's Focus Header
            item {
                Text(
                    text = "Today's Focus",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = if (isDark) TextMainDark else BentoTextPrimaryLight,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            // High-density Bento Grid section (Due today, office, carried forward)
            item {
                TodayFocusSection(
                    items = items,
                    cargoCount = carryHistory.size,
                    officeStats = officeStats
                )
            }

            // Progress Dashboards Segment Header & Selector Tabs
            item {
                Column {
                    Text(
                        text = "Progress Dashboard",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = if (isDark) TextMainDark else BentoTextPrimaryLight,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // High fidelity segmented control tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) Color(0xFF1C1E22) else Color(0xFFE2E8F0).copy(alpha = 0.6f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val intervals = listOf("Today", "Weekly", "Monthly", "Yearly", "Lifetime")
                        intervals.forEach { interval ->
                            val active = selectedInterval == interval
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (active) {
                                            if (isDark) CosmicIndigo else IndigoLight
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable { selectedInterval = interval }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = interval,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) {
                                        Color.White
                                    } else {
                                        if (isDark) TextMutedDark else BentoTextMutedLight
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Dynamic interval stats Bento card display
            item {
                val stats = taskViewModel.calculateStats(items, selectedInterval)
                ProgressMetricsGrid(stats = stats)
            }

            // Productivity Analytics section
            item {
                Text(
                    text = "Productivity Analytics",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = if (isDark) TextMainDark else BentoTextPrimaryLight,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                AnalyticsSection(items = items, officeWeekStats = officeStats)
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun HeroBanner(items: List<GoalItem>) {
    val completed = items.count { it.status == "Completed" }
    val total = items.size
    val ratio = if (total > 0) (completed.toFloat() / total.toFloat() * 100).toInt() else 0

    val welcomeText = when {
        ratio >= 80 -> "Elite Performance! 🚀"
        ratio >= 50 -> "Amazing momentum! Keep pushing."
        else -> "Initialize your day. One Goal at a time."
    }

    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) BentoBlueCardBgDark else BentoBlueCardBg
    val textColor = if (isDark) BentoBlueCardTextDark else BentoBlueCardText
    val accentColor = if (isDark) BentoBlueCardAccentDark else BentoBlueCardAccent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .padding(24.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LEARNING PROGRESS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = accentColor
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "In Progress",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = welcomeText,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Module Score: $ratio/100 completed",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = textColor.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$ratio% Completed",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = "$total Goals Total",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor.copy(alpha = 0.7f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ratio / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accentColor,
                trackColor = textColor.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
fun TodayFocusSection(
    items: List<GoalItem>,
    cargoCount: Int,
    officeStats: com.example.ui.viewmodel.OfficeWeekStats
) {
    val todayMidnight = Calendar.getInstance().apply {
         set(Calendar.HOUR_OF_DAY, 0)
         set(Calendar.MINUTE, 0)
         set(Calendar.SECOND, 0)
         set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val todayEnd = todayMidnight + (24 * 60 * 60 * 1000L)

    val todayItems = items.filter { it.dueDate in todayMidnight until todayEnd }
    val pendingToday = todayItems.count { it.status == "Not Started" || it.status == "In Progress" }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BentoDueTodayCard(
                pendingToday = pendingToday,
                modifier = Modifier.weight(1f)
            )
            BentoOfficeTrackerCard(
                officeStats = officeStats,
                modifier = Modifier.weight(1f)
            )
        }
        BentoCarriedForwardCard(
            cargoCount = cargoCount
        )
    }
}

@Composable
fun BentoDueTodayCard(
    pendingToday: Int,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) BentoPeachCardBgDark else BentoPeachCardBg
    val textColor = if (isDark) BentoPeachCardTextDark else BentoPeachCardText
    val accentColor = if (isDark) BentoPeachCardAccentDark else BentoPeachCardAccent
    val cardIconBg = if (isDark) Color(0xFF2E1A17) else Color.White

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .padding(16.dp)
            .height(170.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(cardIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = "DUE TODAY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (pendingToday > 0) "$pendingToday Goals" else "All Done!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor
                )
                Text(
                    text = if (pendingToday > 0) "Pending actualization" else "No backlogs left",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = textColor.copy(alpha = 0.7f)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isDark) Color(0xFF3F2522) else Color.White.copy(alpha = 0.4f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "3:00 PM Focus",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
    }
}

@Composable
fun BentoOfficeTrackerCard(
    officeStats: com.example.ui.viewmodel.OfficeWeekStats,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) BentoOliveCardBgDark else BentoOliveCardBg
    val textColor = if (isDark) BentoOliveCardTextDark else BentoOliveCardText
    val accentColor = if (isDark) BentoOliveCardAccentDark else BentoOliveCardAccent
    val cardIconBg = if (isDark) Color(0xFF23271D) else Color.White

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .padding(16.dp)
            .height(170.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(cardIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CorporateFare,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = "OFFICE REQUIREMENT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${officeStats.completedDays} of ${officeStats.requiredDays} Days",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor
                )
                Text(
                    text = if (officeStats.isAtRisk) "⚠️ Target at Risk" else "Weekly Requirement",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (officeStats.isAtRisk && !isDark) Color(0xFF8C1D18) else textColor.copy(alpha = 0.7f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val totalSegs = officeStats.requiredDays.coerceAtLeast(1)
                val completedSegs = officeStats.completedDays
                for (i in 0 until totalSegs) {
                    val active = i < completedSegs
                    val barColor = if (active) accentColor else if (isDark) Color(0xFF383C31) else Color.White
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}

@Composable
fun BentoCarriedForwardCard(
    cargoCount: Int,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) BentoYellowCardBgDark else BentoYellowCardBg
    val textColor = if (isDark) BentoYellowCardTextDark else BentoYellowCardText
    val accentColor = if (isDark) BentoYellowCardAccentDark else BentoYellowCardAccent

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = bgColor
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "CARRIED FORWARD",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (cargoCount > 0) "$cargoCount Rollovers recorded" else "Zero rollover backlogs",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(if (isDark) Color(0xFF4C3E1F) else Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Actions Clear",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ProgressMetricsGrid(stats: com.example.ui.viewmodel.AnalyticsStats) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) BentoGreenCardBgDark else BentoGreenCardBg
    val textColor = if (isDark) BentoGreenCardTextDark else BentoGreenCardText
    val accentColor = if (isDark) BentoGreenCardAccentDark else BentoGreenCardAccent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(bgColor)
            .padding(24.dp)
    ) {
        Column {
            Text(
                text = "PRODUCTIVITY INDEX",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${stats.completionRate}%",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = textColor,
                    lineHeight = 44.sp
                )
                Text(
                    text = "Completion Rate",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { stats.completionRate / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (isDark) CosmicTeal else Color(0xFF2E7D32),
                trackColor = textColor.copy(alpha = 0.15f)
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BentoStatItem(label = "Total Goals", value = stats.total.toString(), textColor = textColor, secondaryColor = accentColor)
                BentoStatItem(label = "Completed", value = stats.completed.toString(), textColor = textColor, secondaryColor = accentColor)
                BentoStatItem(label = "Pending", value = stats.pending.toString(), textColor = textColor, secondaryColor = accentColor)
                BentoStatItem(label = "Missed", value = stats.missed.toString(), textColor = textColor, secondaryColor = accentColor)
            }
        }
    }
}

@Composable
fun BentoStatItem(label: String, value: String, textColor: Color, secondaryColor: Color) {
    Column {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = secondaryColor
        )
    }
}

@Composable
fun AnalyticsSection(items: List<GoalItem>, officeWeekStats: com.example.ui.viewmodel.OfficeWeekStats) {
    val totalHabits = items.count { it.type == "Habit" }
    val completedHabits = items.count { it.type == "Habit" && it.status == "Completed" }
    val habitPercent = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0

    val totalLearning = items.count { it.type == "Learning" }
    val completedLearning = items.count { it.type == "Learning" && it.status == "Completed" }
    val learningPercent = if (totalLearning > 0) (completedLearning * 100) / totalLearning else 0

    val isDark = isSystemInDarkTheme()
    val cardBg = if (isDark) BentoWhiteCardBgDark else BentoWhiteCardBg
    val cardBorder = if (isDark) BentoWhiteCardBorderDark else BentoWhiteCardBorder
    val primaryText = if (isDark) TextMainDark else BentoTextPrimaryLight
    val secondaryText = if (isDark) TextMutedDark else BentoTextMutedLight

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(28.dp))
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "HABIT CONSISTENCY LOOP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = secondaryText
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "$habitPercent%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = CosmicAmber
                    )
                    Text(
                        text = "of logged habits fully actualized today. Consistency breeds compound habits.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryText
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(cardBg)
                .border(1.dp, cardBorder, RoundedCornerShape(28.dp))
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "ACADEMIC & LEARNING VELOCITY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = secondaryText
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "$learningPercent%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDark) CosmicIndigo else IndigoLight
                    )
                    Text(
                        text = "of your learning milestones and system architectures validated successfully.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryText
                    )
                }
            }
        }
    }
}
