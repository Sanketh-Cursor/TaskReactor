package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.GymViewModel
import com.example.ui.viewmodel.NotesViewModel
import com.example.ui.viewmodel.OfficeViewModel
import com.example.ui.viewmodel.SecurityViewModel
import com.example.ui.viewmodel.TaskViewModel
import com.example.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var securityViewModel: SecurityViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (applicationContext as TaskReactorApplication).container
        val factory = ViewModelFactory(appContainer)

        setContent {
            MyApplicationTheme {
                // Initialize ViewModels inside Compose framework using the DI Factory
                val secVM: SecurityViewModel = viewModel(factory = factory)
                val taskVM: TaskViewModel = viewModel(factory = factory)
                val gymVM: GymViewModel = viewModel(factory = factory)
                val officeVM: OfficeViewModel = viewModel(factory = factory)
                val notesVM: NotesViewModel = viewModel(factory = factory)

                securityViewModel = secVM

                val isLocked by secVM.isLocked.collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (isLocked) {
                        PinLockScreen(
                            viewModel = secVM,
                            onSuccess = { secVM.unlock() }
                        )
                    } else {
                        MainNavigationDrawer(
                            taskVM = taskVM,
                            gymVM = gymVM,
                            officeVM = officeVM,
                            notesVM = notesVM,
                            secVM = secVM
                        )
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (::securityViewModel.isInitialized) {
            securityViewModel.onAppEnteredForeground()
        }
    }

    override fun onStop() {
        super.onStop()
        if (::securityViewModel.isInitialized) {
            securityViewModel.onAppEnteredBackground()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigationDrawer(
    taskVM: TaskViewModel,
    gymVM: GymViewModel,
    officeVM: OfficeViewModel,
    notesVM: NotesViewModel,
    secVM: SecurityViewModel
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var activeScreen by remember { mutableStateOf("Dashboard") }

    val drawerItems = listOf(
        DrawerItem("Dashboard", Icons.Default.Dashboard),
        DrawerItem("Goals & Tasks", Icons.Default.Task),
        DrawerItem("Reminders", Icons.Default.Alarm),
        DrawerItem("Gym Tracker", Icons.Default.FitnessCenter),
        DrawerItem("Office Tracker", Icons.Default.CorporateFare),
        DrawerItem("Learning Tracker", Icons.Default.School),
        DrawerItem("Notes", Icons.Default.Book),
        DrawerItem("Calendar", Icons.Default.Event),
        DrawerItem("Settings", Icons.Default.Settings)
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "TASK REACTOR",
                    fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = item.name) },
                        label = { Text(item.name) },
                        selected = activeScreen == item.name,
                        onClick = {
                            activeScreen = item.name
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        when (activeScreen) {
            "Dashboard" -> DashboardScreen(
                taskViewModel = taskVM,
                officeViewModel = officeVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Goals & Tasks" -> GoalsAndTasksScreen(
                viewModel = taskVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Reminders" -> RemindersScreen(
                taskViewModel = taskVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Gym Tracker" -> GymTrackerScreen(
                viewModel = gymVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Office Tracker" -> OfficeTrackerScreen(
                viewModel = officeVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Learning Tracker" -> LearningTrackerScreen(
                viewModel = taskVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Notes" -> NotesScreen(
                viewModel = notesVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Calendar" -> CalendarScreen(
                taskViewModel = taskVM,
                gymViewModel = gymVM,
                officeViewModel = officeVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
            "Settings" -> SettingsScreen(
                viewModel = secVM,
                onMenuClick = { scope.launch { drawerState.open() } }
            )
        }
    }
}

data class DrawerItem(val name: String, val icon: ImageVector)
