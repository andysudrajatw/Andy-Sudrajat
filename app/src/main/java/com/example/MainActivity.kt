package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.local.AppDatabase
import com.example.data.model.Student
import com.example.data.repository.BKRepository
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.StudentScreen
import com.example.ui.screens.CounselingLogScreen
import com.example.ui.screens.ViolationScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.BKViewModel
import com.example.ui.viewmodel.BKViewModelFactory
import kotlinx.coroutines.launch

enum class Screen(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Dashboard("Dasbor", Icons.Default.Dashboard),
    Siswa("Roster Siswa", Icons.Default.Person),
    LogBimbingan("Log BK", Icons.Default.EditNote),
    Pelanggaran("Poin Skors", Icons.Default.Gavel)
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = BKRepository(database.studentDao())

        // Seed data in background thread
        lifecycleScope.launch {
            repository.seedIfEmpty()
        }

        val viewModel: BKViewModel by viewModels {
            BKViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                MainScreenContainer(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenContainer(viewModel: BKViewModel) {
    var currentScreen by remember { mutableStateOf(Screen.Dashboard) }
    
    // States for navigating student to Student screen from other dashboards
    var selectedStudentFromDashboard by remember { mutableStateOf<Student?>(null) }
    
    // States for shortcuts triggering new entry dialogs
    var triggerAddLogDialog by remember { mutableStateOf(false) }
    var triggerAddViolationDialog by remember { mutableStateOf(false) }

    val students by viewModel.students.collectAsStateWithLifecycle()
    val logs by viewModel.counselingLogs.collectAsStateWithLifecycle()
    val violations by viewModel.violationRecords.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = currentScreen.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "SMKN 2 Gerung • BK Monitoring",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    // Help info alert dialog
                    var showAboutDialog by remember { mutableStateOf(false) }
                    IconButton(onClick = { showAboutDialog = true }) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = "Tentang Aplikasi")
                    }
                    if (showAboutDialog) {
                        AlertDialog(
                            onDismissRequest = { showAboutDialog = false },
                            title = { Text("BK SMKN 2 Gerung v1.0") },
                            text = {
                                Text("Aplikasi Monitoring dan Bimbingan Konseling (BK) profesional untuk lingkungan belajar SMKN 2 Gerung, Kabupaten Lombok Barat.\n\n" +
                                        "Fitur:\n" +
                                        "• Dasbor analisis kasus BK\n" +
                                        "• Roster biodata & data rekapitulasi poin\n" +
                                        "• Pencatatan log bimbingan karier/pribadi/sosial\n" +
                                        "• Buku saku digital tata naskah poin skorsing")
                            },
                            confirmButton = {
                                TextButton(onClick = { showAboutDialog = false }) {
                                    Text("Tutup")
                                }
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.testTag("app_bar")
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars).testTag("bottom_nav")
            ) {
                Screen.values().forEach { screen ->
                    val isSelected = currentScreen == screen
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = screen },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentScreen,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "screen_transitions"
        ) { targetScreen ->
            when (targetScreen) {
                Screen.Dashboard -> {
                    DashboardScreen(
                        students = students,
                        logs = logs,
                        onAddLogRequested = {
                            triggerAddLogDialog = true
                            currentScreen = Screen.LogBimbingan
                        },
                        onAddViolationRequested = {
                            triggerAddViolationDialog = true
                            currentScreen = Screen.Pelanggaran
                        },
                        onAddStudentRequested = {
                            currentScreen = Screen.Siswa
                        },
                        onSelectStudent = { student ->
                            selectedStudentFromDashboard = student
                            currentScreen = Screen.Siswa
                        }
                    )
                }
                Screen.Siswa -> {
                    StudentScreen(
                        students = students,
                        logs = logs,
                        violations = violations,
                        onAddStudent = { viewModel.addStudent(it) },
                        onDeleteStudent = { viewModel.deleteStudent(it) },
                        selectedStudentFromDashboard = selectedStudentFromDashboard,
                        onClearDashboardSelection = { selectedStudentFromDashboard = null }
                    )
                }
                Screen.LogBimbingan -> {
                    CounselingLogScreen(
                        logs = logs,
                        students = students,
                        onAddLog = { viewModel.addCounselingLog(it) },
                        onDeleteLog = { viewModel.deleteCounselingLog(it) },
                        showAddDialogTrigger = triggerAddLogDialog,
                        onAddDialogDismissed = { triggerAddLogDialog = false }
                    )
                }
                Screen.Pelanggaran -> {
                    ViolationScreen(
                        violations = violations,
                        students = students,
                        onAddViolation = { viewModel.addViolation(it) },
                        onDeleteViolation = { viewModel.deleteViolation(it) },
                        showAddDialogTrigger = triggerAddViolationDialog,
                        onAddDialogDismissed = { triggerAddViolationDialog = false }
                    )
                }
            }
        }
    }
}
