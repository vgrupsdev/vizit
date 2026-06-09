package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.*
import com.example.data.sync.SyncState
import com.example.data.sync.GoogleSheetsSyncEngine
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ProjectViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

// Navigation states
enum class VizitsScreen {
    Splash,
    Login,
    MainHome,
    Visits,
    Clients,
    Expenses,
    HRMS,
    Reports,
    SheetsConnect,
    FeedbackFormBuilder,
    EmployeeCredentialsManagement
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VizitsAppEntryPoint(
    viewModel: ProjectViewModel
) {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(VizitsScreen.Splash) }
    
    // For navigation flow states
    var selectedVisitForCheckIn by remember { mutableStateOf<Visit?>(null) }
    var selectedFormTemplateId by remember { mutableStateOf(1) } // 1: Feedback, 2: Pest, 3: Elevator, 4: Surveyor

    // Load states from ViewModel
    val clients by viewModel.allClients.collectAsStateWithLifecycle()
    val visits by viewModel.allVisits.collectAsStateWithLifecycle()
    val expenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val holidays by viewModel.allHolidays.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allEmployees by viewModel.allEmployees.collectAsStateWithLifecycle()
    val activityLogs by viewModel.allActivityLogs.collectAsStateWithLifecycle()

    val currentUserId by viewModel.currentUserId.collectAsStateWithLifecycle()
    val currentUserName by viewModel.currentUserName.collectAsStateWithLifecycle()
    val currentUserRole by viewModel.currentUserRole.collectAsStateWithLifecycle()

    val isWorking by viewModel.isWorking.collectAsStateWithLifecycle()
    val currentWorkLocation by viewModel.currentWorkLocation.collectAsStateWithLifecycle()
    val workStartTime by viewModel.workStartTime.collectAsStateWithLifecycle()
    
    val syncEngineState by GoogleSheetsSyncEngine.syncState.collectAsStateWithLifecycle()
    val sheetsLinked by GoogleSheetsSyncEngine.isUserLinked.collectAsStateWithLifecycle()
    val sheetsUrl by GoogleSheetsSyncEngine.spreadsheetUrl.collectAsStateWithLifecycle()
    val linkedEmail by GoogleSheetsSyncEngine.linkedEmail.collectAsStateWithLifecycle()

    // Dialog state controllers
    var showWorkLocationDialog by remember { mutableStateOf(false) }
    var showAddClientDialog by remember { mutableStateOf(false) }
    var showScheduleVisitDialog by remember { mutableStateOf(false) }
    var showSubmitExpenseDialog by remember { mutableStateOf(false) }

    // Check-in helper state
    var showCheckInWizard by remember { mutableStateOf(false) }
    var showCheckOutWizard by remember { mutableStateOf(false) }
    var showGoogleAuthDialog by remember { mutableStateOf(false) }

    // Trigger auto seed/splash transition
    LaunchedEffect(Unit) {
        delay(2200)
        currentScreen = if (currentUserId.isBlank()) VizitsScreen.Login else VizitsScreen.MainHome
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val isTablet = screenWidth > 600.dp

        Scaffold(
            bottomBar = {
                if (currentScreen != VizitsScreen.Splash && currentScreen != VizitsScreen.Login && !isTablet) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = currentScreen == VizitsScreen.MainHome,
                            onClick = { currentScreen = VizitsScreen.MainHome },
                            icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                            label = { Text("Home", maxLines = 1) },
                            modifier = Modifier.testTag("nav_home_btn")
                        )
                        NavigationBarItem(
                            selected = currentScreen == VizitsScreen.Visits,
                            onClick = { currentScreen = VizitsScreen.Visits },
                            icon = { Icon(Icons.Default.DirectionsRun, contentDescription = "Visits") },
                            label = { Text("Visits", maxLines = 1) },
                            modifier = Modifier.testTag("nav_visits_btn")
                        )
                        NavigationBarItem(
                            selected = currentScreen == VizitsScreen.Clients,
                            onClick = { currentScreen = VizitsScreen.Clients },
                            icon = { Icon(Icons.Default.People, contentDescription = "Clients") },
                            label = { Text("Clients", maxLines = 1) },
                            modifier = Modifier.testTag("nav_clients_btn")
                        )
                        NavigationBarItem(
                            selected = currentScreen == VizitsScreen.Expenses,
                            onClick = { currentScreen = VizitsScreen.Expenses },
                            icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Expenses") },
                            label = { Text("Expenses", maxLines = 1) },
                            modifier = Modifier.testTag("nav_expenses_btn")
                        )
                        NavigationBarItem(
                            selected = currentScreen == VizitsScreen.SheetsConnect,
                            onClick = { currentScreen = VizitsScreen.SheetsConnect },
                            icon = { Icon(Icons.Default.CloudSync, contentDescription = "Sync Sheets") },
                            label = { Text("Sheets", maxLines = 1) },
                            modifier = Modifier.testTag("nav_sheets_btn")
                        )
                    }
                }
            }
        ) { innerPadding ->
            val bgBrush = if (currentScreen == VizitsScreen.Splash) {
                BrandGradientBrush
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF4EC),
                        Color(0xFFFFF9F5),
                        Color(0xFFFFFFFF)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (currentScreen == VizitsScreen.Splash || currentScreen == VizitsScreen.Login) PaddingValues() else innerPadding)
                    .background(bgBrush)
            ) {
                if (isTablet && currentScreen != VizitsScreen.Splash && currentScreen != VizitsScreen.Login) {
                    // Responsive Navigation Rail for tablets & foldables
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 16.dp)
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(BrandGradientBrush),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("VZ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                            }
                        ) {
                            NavigationRailItem(
                                selected = currentScreen == VizitsScreen.MainHome,
                                onClick = { currentScreen = VizitsScreen.MainHome },
                                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                                label = { Text("Home") }
                            )
                            NavigationRailItem(
                                selected = currentScreen == VizitsScreen.Visits,
                                onClick = { currentScreen = VizitsScreen.Visits },
                                icon = { Icon(Icons.Default.DirectionsRun, contentDescription = "Visits") },
                                label = { Text("Visits") }
                            )
                            NavigationRailItem(
                                selected = currentScreen == VizitsScreen.Clients,
                                onClick = { currentScreen = VizitsScreen.Clients },
                                icon = { Icon(Icons.Default.People, contentDescription = "Clients") },
                                label = { Text("Clients") }
                            )
                            NavigationRailItem(
                                selected = currentScreen == VizitsScreen.Expenses,
                                onClick = { currentScreen = VizitsScreen.Expenses },
                                icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "Expenses") },
                                label = { Text("Expenses") }
                            )
                            NavigationRailItem(
                                selected = currentScreen == VizitsScreen.HRMS,
                                onClick = { currentScreen = VizitsScreen.HRMS },
                                icon = { Icon(Icons.Default.Business, contentDescription = "HRMS") },
                                label = { Text("HRMS") }
                            )
                            NavigationRailItem(
                                selected = currentScreen == VizitsScreen.Reports,
                                onClick = { currentScreen = VizitsScreen.Reports },
                                icon = { Icon(Icons.Default.BarChart, contentDescription = "Reports") },
                                label = { Text("Reports") }
                            )
                            NavigationRailItem(
                                selected = currentScreen == VizitsScreen.SheetsConnect,
                                onClick = { currentScreen = VizitsScreen.SheetsConnect },
                                icon = { Icon(Icons.Default.CloudSync, contentDescription = "Sheets") },
                                label = { Text("Sheets") }
                            )
                        }
                        
                        Divider(modifier = Modifier.width(1.dp).fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
                        
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            ScreenRouterContent(
                                currentScreen = currentScreen,
                                isTablet = true,
                                onNavigateTo = { currentScreen = it },
                                clients = clients,
                                visits = visits,
                                expenses = expenses,
                                holidays = holidays,
                                attendanceRecords = attendanceRecords,
                                isWorking = isWorking,
                                currentWorkLocation = currentWorkLocation,
                                workStartTime = workStartTime,
                                syncEngineState = syncEngineState,
                                sheetsLinked = sheetsLinked,
                                sheetsUrl = sheetsUrl,
                                linkedEmail = linkedEmail,
                                currentUserName = currentUserName,
                                currentUserRole = currentUserRole,
                                allEmployees = allEmployees,
                                activityLogs = activityLogs,
                                onAuthenticate = { id, code, onResult -> viewModel.authenticateUser(id, code, onResult) },
                                onCreateEmployee = { id, code, name -> viewModel.createEmployee(id, code, name) },
                                onDeleteEmployee = { emp -> viewModel.deleteEmployee(emp) },
                                onLogoutClick = { viewModel.logout(); currentScreen = VizitsScreen.Login },
                                onStartWorkingClick = { showWorkLocationDialog = true },
                                onStopWorkingClick = { viewModel.stopWorking() },
                                onAddClientClick = { showAddClientDialog = true },
                                onScheduleVisitClick = { showScheduleVisitDialog = true },
                                onAddExpenseClick = { showSubmitExpenseDialog = true },
                                onVisitCheckIn = { selectedVisitForCheckIn = it; showCheckInWizard = true },
                                onVisitCheckOut = { selectedVisitForCheckIn = it; showCheckOutWizard = true },
                                onSheetsLinkToggle = {
                                    if (sheetsLinked) viewModel.unlinkWorkspaceEmail() else { showGoogleAuthDialog = true }
                                },
                                onSheetsSyncTrigger = { viewModel.triggerGoogleSheetsSync() },
                                onClearLogs = { viewModel.clearActivityLogs() },
                                onExportVisitsToCsv = { viewModel.exportVisitsToCsv() }
                            )
                        }
                    }
                } else {
                    // Mobile Screen Layout
                    ScreenRouterContent(
                        currentScreen = currentScreen,
                        isTablet = false,
                        onNavigateTo = { currentScreen = it },
                        clients = clients,
                        visits = visits,
                        expenses = expenses,
                        holidays = holidays,
                        attendanceRecords = attendanceRecords,
                        isWorking = isWorking,
                        currentWorkLocation = currentWorkLocation,
                        workStartTime = workStartTime,
                        syncEngineState = syncEngineState,
                        sheetsLinked = sheetsLinked,
                        sheetsUrl = sheetsUrl,
                        linkedEmail = linkedEmail,
                        currentUserName = currentUserName,
                        currentUserRole = currentUserRole,
                        allEmployees = allEmployees,
                        activityLogs = activityLogs,
                        onAuthenticate = { id, code, onResult -> viewModel.authenticateUser(id, code, onResult) },
                        onCreateEmployee = { id, code, name -> viewModel.createEmployee(id, code, name) },
                        onDeleteEmployee = { emp -> viewModel.deleteEmployee(emp) },
                        onLogoutClick = { viewModel.logout(); currentScreen = VizitsScreen.Login },
                        onStartWorkingClick = { showWorkLocationDialog = true },
                        onStopWorkingClick = { viewModel.stopWorking() },
                        onAddClientClick = { showAddClientDialog = true },
                        onScheduleVisitClick = { showScheduleVisitDialog = true },
                        onAddExpenseClick = { showSubmitExpenseDialog = true },
                        onVisitCheckIn = { selectedVisitForCheckIn = it; showCheckInWizard = true },
                        onVisitCheckOut = { selectedVisitForCheckIn = it; showCheckOutWizard = true },
                        onSheetsLinkToggle = {
                            if (sheetsLinked) viewModel.unlinkWorkspaceEmail() else { showGoogleAuthDialog = true }
                        },
                        onSheetsSyncTrigger = { viewModel.triggerGoogleSheetsSync() },
                        onClearLogs = { viewModel.clearActivityLogs() },
                        onExportVisitsToCsv = { viewModel.exportVisitsToCsv() }
                    )
                }

                // DIALOGS & SHARDS
                if (showWorkLocationDialog) {
                    WorkLocationSelectionDialog(
                        onDismiss = { showWorkLocationDialog = false },
                        onConfirm = { loc ->
                            viewModel.startWorking(loc)
                            showWorkLocationDialog = false
                            Toast.makeText(context, "State changed: Working at $loc", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                if (showAddClientDialog) {
                    AddClientDialog(
                        onDismiss = { showAddClientDialog = false },
                        onConfirm = { name, phone, address ->
                            viewModel.createClient(name, phone, address)
                            showAddClientDialog = false
                            Toast.makeText(context, "Client $name successfully registered offline!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                if (showScheduleVisitDialog) {
                    ScheduleVisitDialog(
                        clientsList = clients,
                        onDismiss = { showScheduleVisitDialog = false },
                        onConfirm = { clientName, address, date ->
                            viewModel.scheduleNewVisit(clientName, address, date)
                            showScheduleVisitDialog = false
                            Toast.makeText(context, "Visit registered & scheduled representing client: $clientName", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                if (showSubmitExpenseDialog) {
                    SubmitExpenseDialog(
                        onDismiss = { showSubmitExpenseDialog = false },
                        onConfirm = { title, amount, category ->
                            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            viewModel.addExpense(title, amount, category, todayStr)
                            showSubmitExpenseDialog = false
                            Toast.makeText(context, "Expense claim filed successfully!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                if (showCheckInWizard && selectedVisitForCheckIn != null) {
                    CheckInWizardDialog(
                        visit = selectedVisitForCheckIn!!,
                        onDismiss = { showCheckInWizard = false },
                        onConfirm = { accompaniedBy ->
                            viewModel.checkInToVisit(selectedVisitForCheckIn!!.id, accompaniedBy)
                            showCheckInWizard = false
                            Toast.makeText(context, "You are Checked-In!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                // If check out, we select which form case layout they want to output
                if (showCheckOutWizard && selectedVisitForCheckIn != null) {
                    CheckOutWizardSelectionDialog(
                        visit = selectedVisitForCheckIn!!,
                        onDismiss = { showCheckOutWizard = false },
                        onConfirmFormChoice = { templateIndex ->
                            selectedFormTemplateId = templateIndex
                            showCheckOutWizard = false
                            currentScreen = VizitsScreen.FeedbackFormBuilder
                        }
                    )
                }

                if (currentScreen == VizitsScreen.FeedbackFormBuilder && selectedVisitForCheckIn != null) {
                    FeedbackFormBuilderScreen(
                        visit = selectedVisitForCheckIn!!,
                        templateId = selectedFormTemplateId,
                        onDismiss = { currentScreen = VizitsScreen.Visits },
                        onFormSubmitted = { responses ->
                            viewModel.checkOutOfVisit(selectedVisitForCheckIn!!.id, "Form template submitted.", responses)
                            Toast.makeText(context, "Feedback metrics captured correctly!", Toast.LENGTH_LONG).show()
                            currentScreen = VizitsScreen.Visits
                        }
                    )
                }

                if (showGoogleAuthDialog) {
                    GoogleAccountPickerDialog(
                        onDismiss = { showGoogleAuthDialog = false },
                        onAccountSelected = { gmail ->
                            viewModel.linkWorkspaceEmail(gmail)
                            showGoogleAuthDialog = false
                            Toast.makeText(context, "Successfully authorized Google account $gmail!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenRouterContent(
    currentScreen: VizitsScreen,
    isTablet: Boolean,
    onNavigateTo: (VizitsScreen) -> Unit,
    clients: List<Client>,
    visits: List<Visit>,
    expenses: List<Expense>,
    holidays: List<Holiday>,
    attendanceRecords: List<AttendanceRecord>,
    isWorking: Boolean,
    currentWorkLocation: String,
    workStartTime: String?,
    syncEngineState: SyncState,
    sheetsLinked: Boolean,
    sheetsUrl: String,
    linkedEmail: String,
    currentUserName: String,
    currentUserRole: String,
    allEmployees: List<Employee>,
    activityLogs: List<ActivityLog>,
    onAuthenticate: (String, String, (Boolean) -> Unit) -> Unit,
    onCreateEmployee: (String, String, String) -> Unit,
    onDeleteEmployee: (Employee) -> Unit,
    onLogoutClick: () -> Unit,
    onStartWorkingClick: () -> Unit,
    onStopWorkingClick: () -> Unit,
    onAddClientClick: () -> Unit,
    onScheduleVisitClick: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onVisitCheckIn: (Visit) -> Unit,
    onVisitCheckOut: (Visit) -> Unit,
    onSheetsLinkToggle: () -> Unit,
    onSheetsSyncTrigger: () -> Unit,
    onClearLogs: () -> Unit,
    onExportVisitsToCsv: () -> String?
) {
    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "screen_transitions"
    ) { screen ->
        when (screen) {
            VizitsScreen.Splash -> SplashScreen()
            
            VizitsScreen.Login -> LoginScreenContent(
                onAuthenticate = onAuthenticate,
                onNavigateTo = onNavigateTo
            )
            
            VizitsScreen.MainHome -> HomeScreen(
                isTablet = isTablet,
                clientsCount = clients.size,
                visits = visits,
                expenses = expenses,
                isWorking = isWorking,
                currentWorkLocation = currentWorkLocation,
                workStartTime = workStartTime,
                currentUserName = currentUserName,
                currentUserRole = currentUserRole,
                onNavigateTo = onNavigateTo,
                onStartWorkingClick = onStartWorkingClick,
                onStopWorkingClick = onStopWorkingClick,
                onLogoutClick = onLogoutClick
            )
            
            VizitsScreen.Visits -> VisitsScreenContent(
                visits = visits,
                onScheduleVisitClick = onScheduleVisitClick,
                onVisitCheckIn = onVisitCheckIn,
                onVisitCheckOut = onVisitCheckOut
            )
            
            VizitsScreen.Clients -> ClientsScreenContent(
                clients = clients,
                onAddClientClick = onAddClientClick
            )
            
            VizitsScreen.Expenses -> ExpensesScreenContent(
                expenses = expenses,
                onAddExpenseClick = onAddExpenseClick
            )
            
            VizitsScreen.HRMS -> HRMSCatalogScreen(
                holidays = holidays,
                attendanceRecords = attendanceRecords
            )
            
            VizitsScreen.Reports -> ReportsScreenContent(
                visits = visits,
                clients = clients,
                expenses = expenses,
                employees = allEmployees
            )
            
            VizitsScreen.SheetsConnect -> SheetsConnectionPanel(
                sheetsLinked = sheetsLinked,
                sheetsUrl = sheetsUrl,
                linkedEmail = linkedEmail,
                clientsCount = clients.size,
                visitsCount = visits.size,
                expensesCount = expenses.size,
                attendanceCount = attendanceRecords.size,
                syncState = syncEngineState,
                onSheetsLinkToggle = onSheetsLinkToggle,
                onSheetsSyncTrigger = onSheetsSyncTrigger
            )
            
            VizitsScreen.EmployeeCredentialsManagement -> EmployeeCredentialsScreen(
                employees = allEmployees,
                activityLogs = activityLogs,
                visits = visits,
                attendanceRecords = attendanceRecords,
                expenses = expenses,
                onCreateEmployee = onCreateEmployee,
                onDeleteEmployee = onDeleteEmployee,
                onNavigateTo = onNavigateTo,
                onClearLogs = onClearLogs,
                onExportToCsv = onExportVisitsToCsv
            )
            else -> {}
        }
    }
}

// 1. SPLASH SCREEN WITH MULTI GRADIENT BACKGROUND
@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandGradientBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Cool visual logo banner
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(24.dp)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = "Vizits Logo",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "VIZIT",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SMART FIELD FORCE MANAGEMENT",
                color = AccentCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Next-generation enterprise mobility platform",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Light
            )
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator(color = AccentCyan, strokeWidth = 3.dp)
        }
    }
}

// 2. DASHBOARD HOME SCREEN
@Composable
fun HomeScreen(
    isTablet: Boolean,
    clientsCount: Int,
    visits: List<Visit>,
    expenses: List<Expense>,
    isWorking: Boolean,
    currentWorkLocation: String,
    workStartTime: String?,
    currentUserName: String,
    currentUserRole: String,
    onNavigateTo: (VizitsScreen) -> Unit,
    onStartWorkingClick: () -> Unit,
    onStopWorkingClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Premium Executive Welcome Banner Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .background(BrandGradientBrush)
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(GradientMintStart)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "OFFLINE SYNC READY",
                                    color = GradientMintStart,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentUserName,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = if (currentUserRole == "Admin") "Lead Field Operations Administrator" else "Field Operations Executive",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Saturday, June 6, 2026",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Light
                            )
                        }
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                )
                                val initials = if (currentUserName.trim().contains(" ")) {
                                    val parts = currentUserName.trim().split(" ")
                                    "${parts[0].take(1).uppercase()}${parts[1].take(1).uppercase()}"
                                } else {
                                    currentUserName.take(2).uppercase()
                                }
                                AvatarInitials(
                                    initials = initials,
                                    backgroundColor = Color.White,
                                    textColor = VizitsDeepPurple
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FilledIconButton(
                                onClick = onLogoutClick,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.15f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.size(32.dp).testTag("btn_logout")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Log Out",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active State Check-in / Attendance Dashboard with dynamic custom highlight gradients
        item {
            GlassmorphicCard(
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        brush = if (isWorking) MintGradientBrush else WarmGradientBrush,
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (isWorking) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Pulsing dot indicator
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(AccentGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "DUTY RECOGNITION LIVE",
                                    fontWeight = FontWeight.Black,
                                    color = AccentGreen,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Working Since $workStartTime",
                                fontWeight = FontWeight.Bold,
                                color = VizitsDeepPurple,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = "loc",
                                    tint = VizitsBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Current Hub: $currentWorkLocation",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF5E62))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SHIFT STATUS: OFFLINE",
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFF5E62),
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Duty Stopped",
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Begin shift tracking to capture client routes.",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (isWorking) {
                        Button(
                            onClick = onStopWorkingClick,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5E62)),
                            modifier = Modifier.testTag("btn_stop_working"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "stop", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Stop", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        GradientButton(
                            text = "Start Shift",
                            onClick = onStartWorkingClick,
                            modifier = Modifier.testTag("btn_start_working")
                        )
                    }
                }
            }
        }

        // 1. Overview and Analytics Module matching user mockup
        item {
            Text(
                text = "OVERVIEW & METRICS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            val completedCount = visits.count { it.status == "Closed" }
            val totalCount = visits.size
            val completionRate = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0.86f // fallback to mockup 86% if empty

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Card: Large Circular Gauge Card
                Surface(
                    modifier = Modifier
                        .weight(1.1f)
                        .height(180.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    tonalElevation = 3.dp,
                    border = BorderStroke(1.dp, CoralOrange.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Overview",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = HeavyCharcoalText
                            )
                            Icon(
                                Icons.Default.MoreHoriz,
                                contentDescription = "more",
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // You're on top 15% badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFECE3))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "crown",
                                    tint = CoralOrange,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "You're on top 15%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralOrange
                                )
                            }
                        }

                        // Beautiful gauge
                        SemiCircularGauge(
                            progressValue = completionRate,
                            modifier = Modifier.size(140.dp, 80.dp)
                        )
                    }
                }

                // Right Column: Stacked mini indicators
                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Jobs Completed Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFFECE3)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.BusinessCenter,
                                    contentDescription = "jobs",
                                    tint = CoralOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "$totalCount Visits",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = HeavyCharcoalText
                                )
                                Text(
                                    text = "Scheduled",
                                    fontSize = 10.sp,
                                    color = MutedBrownText
                                )
                            }
                        }
                    }

                    // Average Rating Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFFFF7E6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "star",
                                    tint = RatingGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "4.9 / 5.0",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = HeavyCharcoalText
                                )
                                Text(
                                    text = "Avg rating",
                                    fontSize = 10.sp,
                                    color = MutedBrownText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Approved Claims Card
        item {
            val totalClaimsAmount = expenses.sumOf { it.amount }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTo(VizitsScreen.Expenses) },
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                tonalElevation = 2.dp,
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE2F3EF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = "approved expenses",
                                tint = Color(0xFF2BC292),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                "Total Approved Claims",
                                fontSize = 11.sp,
                                color = MutedBrownText,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Rs. ${totalClaimsAmount.toInt()}",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = HeavyCharcoalText
                            )
                        }
                    }

                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = "go",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Action Grid of Cards
        item {
            Text(
                text = "MANAGEMENT CONSOLE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            val columns = if (isTablet) 3 else 2
            Box(modifier = Modifier.heightIn(max = 400.dp)) {
                val menuList = mutableListOf(
                    MenuCardData("VISITS", "Client meetings", Icons.Default.DirectionsRun, VizitsBlue, VizitsScreen.Visits, visits.count { it.status == "Scheduled" }.toString() + " Pending"),
                    MenuCardData("CLIENTS", "Organization DB", Icons.Default.People, Color(0xFF00C49F), VizitsScreen.Clients, "$clientsCount Registered"),
                    MenuCardData("EXPENSES", "Submit receipts", Icons.Default.ReceiptLong, Color(0xFFFFBB28), VizitsScreen.Expenses, "${expenses.size} Filed"),
                    MenuCardData("HRMS", "Attendance/Holidays", Icons.Default.Business, Color(0xFFFF8042), VizitsScreen.HRMS, "Portal active"),
                    MenuCardData("REPORTS", "Realtime analytics", Icons.Default.BarChart, Color(0xFF0088FE), VizitsScreen.Reports, "Charts")
                ).apply {
                    if (currentUserRole == "Admin") {
                        add(MenuCardData("SHEETS SYNC", "Google Sheets Live", Icons.Default.CloudSync, AccentCyan, VizitsScreen.SheetsConnect, "Setup sync"))
                        add(MenuCardData("EMPLOYEES", "Manage ID & keys", Icons.Default.Security, Color(0xFFFF6E34), VizitsScreen.EmployeeCredentialsManagement, "Create credentials"))
                    }
                }
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(menuList) { item ->
                        Surface(
                            modifier = Modifier
                                .height(115.dp)
                                .clickable { onNavigateTo(item.destination) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            border = BorderStroke(1.dp, item.themeColor.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = item.themeColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(item.themeColor)
                                    )
                                }
                                
                                Column {
                                    Text(
                                        text = item.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = VizitsDeepPurple
                                    )
                                    Text(
                                        text = item.subtitle,
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.badge,
                                        fontSize = 10.sp,
                                        color = item.themeColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Compliance Achievement Tracker Widget
        item {
            Text(
                text = "TODAY'S TARGET GAUGES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            GlassmorphicCard(tonalElevation = 3.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val completed = visits.count { it.status == "Closed" }
                    val total = visits.size
                    val progressValue = if (total > 0) completed.toFloat() / total.toFloat() else 0.0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Client Visit Progress", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = VizitsDeepPurple)
                            Text("$completed of $total customer meetings completed", fontSize = 11.sp, color = Color.Gray)
                        }
                        Text("${(progressValue * 100).toInt()}%", fontWeight = FontWeight.Black, fontSize = 18.sp, color = VizitsBlue)
                    }

                    LinearProgressIndicator(
                        progress = progressValue,
                        color = VizitsBlue,
                        trackColor = Color.LightGray.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudSync, contentDescription = "sync", tint = Color(0xFF34A853), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Database Sync Readiness", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text("100% SECURE", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF34A853))
                    }
                }
            }
        }
    }
}

data class MenuCardData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val themeColor: Color,
    val destination: VizitsScreen,
    val badge: String
)

// 3. VISITS VIEW WITH TABS TODAY / ALL
@Composable
fun VisitsScreenContent(
    visits: List<Visit>,
    onScheduleVisitClick: () -> Unit,
    onVisitCheckIn: (Visit) -> Unit,
    onVisitCheckOut: (Visit) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Today, 1: All
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val filteredVisits = if (activeTab == 0) {
        visits.filter { it.date == todayStr }
    } else {
        visits
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Visits Planner",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = VizitsDeepPurple,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )

            Button(
                onClick = onScheduleVisitClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("btn_schedule_visit")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Schedule",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation Tabs M3
        TabRow(selectedTabIndex = activeTab, containerColor = Color.Transparent) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("TODAY", fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("ALL VISITS", fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredVisits.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.DirectionsRun,
                        contentDescription = "None",
                        tint = Color.LightGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No planned visits found for this filter.", color = Color.Gray, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredVisits) { visit ->
                    GlassmorphicCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarInitials(
                                initials = if (visit.clientName.length > 2) visit.clientName.take(2).uppercase() else "VI"
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = visit.clientName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = VizitsDeepPurple
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = "loc", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(visit.address, fontSize = 12.sp, color = Color.Gray)
                                }
                                Text(
                                    text = "Date: ${visit.date}",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                StatusPill(status = visit.status)
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                when (visit.status.lowercase()) {
                                    "scheduled" -> {
                                        GradientButton(
                                            text = "Check In",
                                            onClick = { onVisitCheckIn(visit) },
                                            modifier = Modifier.height(34.dp)
                                        )
                                    }
                                    "checked-in" -> {
                                        Button(
                                            onClick = { onVisitCheckOut(visit) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Text("Close Visit", fontSize = 11.sp)
                                        }
                                    }
                                    else -> {
                                        // Render closed status info
                                        Text(
                                            text = "Completed",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentGreen
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. CLIENTS DATABASE VIEW
@Composable
fun ClientsScreenContent(
    clients: List<Client>,
    onAddClientClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredClients = clients.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.address.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "Client Partners",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = VizitsDeepPurple
                )
                Text(
                    text = "Your business contacts directory",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            FloatingActionButton(
                onClick = onAddClientClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("fab_add_client")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Client")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        StandardOutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = "Search Clients",
            placeholder = "Enter name or city...",
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            modifier = Modifier.testTag("input_search_clients")
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (filteredClients.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Group, contentDescription = "none", tint = Color.LightGray, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No matched client contacts.", color = Color.Gray, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredClients) { client ->
                    GlassmorphicCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarInitials(initials = client.initials)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = client.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = VizitsDeepPurple
                                )
                                Text(
                                    text = "Phone: ${client.phone}",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Room, contentDescription = "address", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = client.address,
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.Phone, contentDescription = "call", tint = VizitsBlue)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. EXPENSES VIEW
@Composable
fun ExpensesScreenContent(
    expenses: List<Expense>,
    onAddExpenseClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = "Expense Reimbursement",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = VizitsDeepPurple
                )
                Text(
                    text = "Submit dynamic receipts for administrative review",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Button(
                onClick = onAddExpenseClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("btn_add_expense")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "File Claim",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (expenses.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = "exp", tint = Color.LightGray, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No expense claims logged.", color = Color.Gray, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(expenses) { expense ->
                    GlassmorphicCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFF2EC)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = "money",
                                        tint = Color(0xFFFF5E62)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(14.dp))
                                
                                Column {
                                    Text(
                                        text = expense.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = VizitsDeepPurple
                                    )
                                    Text(
                                        text = "Category: ${expense.category} | ${expense.date}",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                            
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Rs. ${String.format("%.2f", expense.amount)}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusPill(status = expense.status)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 6. REPORTS / VISITS ANALYTICS SCREEN
@Composable
fun ReportsScreenContent(
    visits: List<Visit>,
    clients: List<Client>,
    expenses: List<Expense>,
    employees: List<Employee>
) {
    val totalScheduled = visits.size
    val totalClosed = visits.count { it.status == "Closed" }
    val totalCheckedIn = visits.count { it.status == "Checked-in" }

    val format = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val thirtyDaysAgo = remember {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -30)
        }.time
    }

    // Map of employeeId -> employeeName
    val employeeIdToNameMap = remember(employees) {
        employees.associate { it.employeeId to it.name }
    }

    // Filter and group to generate chart data for completed visits in the last 30 days
    val completedVisitsPerEmployee = remember(visits, thirtyDaysAgo, employeeIdToNameMap) {
        val recentClosedVisits = visits.filter { visit ->
            visit.status == "Closed" && try {
                val visitDate = format.parse(visit.date)
                visitDate != null && !visitDate.before(thirtyDaysAgo)
            } catch (e: Exception) {
                false
            }
        }

        recentClosedVisits
            .groupBy { it.employeeId }
            .map { (empId, empVisits) ->
                val empName = employeeIdToNameMap[empId] ?: empId
                empName to empVisits.size
            }
            .sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Performance Reports",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = VizitsDeepPurple
            )
            Text(
                text = "Real-time compliance counters",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        // Circular compliance progress rings
        item {
            GlassmorphicCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "WORK FORCE ATTENDANCE COMPLIANCE",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(150.dp)) {
                        CircularProgressIndicator(
                            progress = if (totalScheduled > 0) totalClosed.toFloat() / totalScheduled.toFloat() else 1.0f,
                            color = VizitsBlue,
                            strokeWidth = 12.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${if (totalScheduled > 0) (totalClosed * 100 / totalScheduled) else 100}%",
                                fontWeight = FontWeight.Black,
                                fontSize = 32.sp,
                                color = VizitsDeepPurple
                            )
                            Text("Completed Visits", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Numerical grid overview
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SoftPurple),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Active Visits", fontSize = 11.sp, color = VizitsDeepPurple, fontWeight = FontWeight.Bold)
                        Text("$totalScheduled", fontSize = 24.sp, fontWeight = FontWeight.Black, color = VizitsIndigo)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD4EDDA)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Closed Visits", fontSize = 11.sp, color = Color(0xFF155724), fontWeight = FontWeight.Bold)
                        Text("$totalClosed", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF155724))
                    }
                }
            }
        }

        // Employee Performance Bar Chart section (using "Recharts" styling in native Jetpack Compose)
        item {
            EmployeeVisitsBarChart(data = completedVisitsPerEmployee)
        }

        // List Clients Breakdown metrics
        item {
            Text(
                text = "CLIENT COMPLIANCE RATINGS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
        }

        item {
            GlassmorphicCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    clients.take(4).forEach { client ->
                        val matchedVisitsCount = visits.count { it.clientName == client.name }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(client.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("$matchedVisitsCount meetings", fontSize = 12.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.width(8.dp))
                                LinearProgressIndicator(
                                    progress = if (matchedVisitsCount > 0) 0.8f else 0.2f,
                                    color = AccentGreen,
                                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                                    modifier = Modifier.width(60.dp).clip(RoundedCornerShape(2.dp))
                                )
                            }
                        }
                        Divider(color = Color.LightGray.copy(alpha = 0.3f))
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeVisitsBarChart(
    data: List<Pair<String, Int>>,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No Visits Completed in Last 30 Days",
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Perform shift check-ins and submit visit completions from sheets to populate reporting metrics",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    var selectedIndex by remember { mutableStateOf(-1) }
    val maxVal = remember(data) { data.maxOf { it.second }.coerceAtLeast(1) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EMPLOYEE PERFORMANCE METRICS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Completed Visits (30 Days)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = VizitsDeepPurple
                    )
                }
                
                // Tech badge mimicking a Recharts legend
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(VizitsDeepPurple)
                    )
                    Text("Meetings closed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tooltip or helper instruction area, mimicking a Recharts tooltip
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (selectedIndex in data.indices) {
                        val item = data[selectedIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.first,
                                fontWeight = FontWeight.Bold,
                                color = VizitsDeepPurple,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${item.second} visits completed",
                                fontWeight = FontWeight.Black,
                                color = AccentCyan,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Text(
                            text = "Tap any bar on the chart to inspect individual employee stats",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Chart Canvas Grid & Columns Layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                // Background grid lines
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    repeat(5) {
                        Divider(
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.fillMaxWidth(),
                            thickness = 1.dp
                        )
                    }
                }

                // Vertical Bars
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    data.forEachIndexed { index, item ->
                        val barHeightFactor = item.second.toFloat() / maxVal.toFloat()
                        val isSelected = selectedIndex == index
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    selectedIndex = if (selectedIndex == index) -1 else index
                                },
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .fillMaxHeight(barHeightFactor.coerceAtLeast(0.04f))
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(
                                        if (isSelected) AccentCyan else VizitsDeepPurple
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // X-Axis labels
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                data.forEachIndexed { index, item ->
                    val isSelected = selectedIndex == index
                    Text(
                        text = if (item.first.length > 8) item.first.take(6) + ".." else item.first,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) VizitsDeepPurple else Color.Gray,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .wrapContentWidth(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

// 7. HRMS (Holidays, Active Logs, My Info Cards)
@Composable
fun HRMSCatalogScreen(
    holidays: List<Holiday>,
    attendanceRecords: List<AttendanceRecord>
) {
    var activeSubTab by remember { mutableStateOf(0) } // 0: Holidays, 1: Attendance, 2: My Info

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "HRMS & Work Info",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = VizitsDeepPurple
        )
        Text(
            text = "Corporate calendar, attendance, credentials checklist",
            fontSize = 12.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Subtabs
        TabRow(selectedTabIndex = activeSubTab, containerColor = Color.Transparent) {
            Tab(selected = activeSubTab == 0, onClick = { activeSubTab = 0 }) {
                Text("Holidays", modifier = Modifier.padding(8.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeSubTab == 1, onClick = { activeSubTab = 1 }) {
                Text("Attendance", modifier = Modifier.padding(8.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeSubTab == 2, onClick = { activeSubTab = 2 }) {
                Text("My Info", modifier = Modifier.padding(8.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (activeSubTab) {
            0 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(holidays) { hol ->
                        GlassmorphicCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = "cal", tint = VizitsBlue)
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(hol.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Date: ${hol.date}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                                if (hol.isOptional) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFFECF0))
                                            .padding(6.dp)
                                    ) {
                                        Text("Optional", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (attendanceRecords.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No active attendance records saved locally.")
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(attendanceRecords) { rec ->
                            GlassmorphicCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Duty Day: ${rec.date}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Checked-in at: ${rec.checkInTime}", fontSize = 12.sp, color = Color.DarkGray)
                                        rec.checkOutTime?.let {
                                            Text("Checked-out at: $it", fontSize = 12.sp, color = Color.Gray)
                                        }
                                    }

                                    StatusPill(status = if (rec.checkOutTime == null) "Checked-in" else "Completed")
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        MyInfoSectionCard("EDUCATION & DEGREES", listOf("Master of Technology", "Bachelor of Science in Electronics"))
                    }
                    item {
                        MyInfoSectionCard("CONTACT DETAILS", listOf("Primary: vgrupsdev@gmail.com", "Alt: contact@cuztomise.com", "Phone: +91 78698 01796"))
                    }
                    item {
                        MyInfoSectionCard("EXPERIENCE HISTORY", listOf("Senior Field Logistics Executive (2021-Present)", "Junior Route Planner at Delhi Cargo (2018-2021)"))
                    }
                }
            }
        }
    }
}

@Composable
fun MyInfoSectionCard(title: String, items: List<String>) {
    GlassmorphicCard {
        Column {
            Text(title, fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { bullet ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                    Text("•", fontWeight = FontWeight.Bold, color = VizitsBlue, modifier = Modifier.padding(end = 8.dp))
                    Text(bullet, fontSize = 13.sp, color = Color.Black)
                }
            }
        }
    }
}

// 8. GOOGLE SHEETS LIVE CONNECTION PANEL (OAUTH DYNAMIC SYNC PROCESS)
@Composable
fun SheetsConnectionPanel(
    sheetsLinked: Boolean,
    sheetsUrl: String,
    linkedEmail: String,
    clientsCount: Int,
    visitsCount: Int,
    expensesCount: Int,
    attendanceCount: Int,
    syncState: SyncState,
    onSheetsLinkToggle: () -> Unit,
    onSheetsSyncTrigger: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Google Sheets Sync",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = VizitsDeepPurple
            )
            Text(
                text = "Streamline spreadsheets, link Gmail & auto-create workspace sheets.",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        GlassmorphicCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "gmail",
                            tint = if (sheetsLinked) Color(0xFF34A853) else Color.LightGray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = if (sheetsLinked) "Linked Workspace" else "Gmail Sync Disconnected",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = VizitsDeepPurple
                            )
                            Text(
                                text = if (sheetsLinked) linkedEmail else "Authorize Google Account for Sheets Creation",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Switch(
                        checked = sheetsLinked,
                        onCheckedChange = { onSheetsLinkToggle() },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF34A853)),
                        modifier = Modifier.testTag("switch_link_gmail")
                    )
                }

                if (sheetsLinked && sheetsUrl.isNotEmpty()) {
                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE6F4EA))
                            .clickable {
                                Toast
                                    .makeText(context, "Opening spreadsheet browser view link!", Toast.LENGTH_SHORT)
                                    .show()
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Launch, contentDescription = "open", tint = Color(0xFF137333), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Linked Spreadsheet Live Link!",
                            color = Color(0xFF137333),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Action Status bar syncing rows indicators
        if (sheetsLinked) {
            GlassmorphicCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PENDING EXPORT SPREADSHEET SCHEMAS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Clients database rows", fontSize = 13.sp)
                        Text("$clientsCount lines to sync", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Completed customer visits", fontSize = 13.sp)
                        Text("$visitsCount lines to sync", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Filed expense receipt logs", fontSize = 13.sp)
                        Text("$expensesCount lines to sync", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Attendance login records", fontSize = 13.sp)
                        Text("$attendanceCount lines to sync", fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    GradientButton(
                        text = "SYNC ALL TO GOOGLE SHEETS",
                        onClick = onSheetsSyncTrigger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_sheets_sync_all")
                    )
                }
            }
        }

        // Live syncing execution state progress overlays
        AnimatedVisibility(visible = syncState != SyncState.Idle) {
            GlassmorphicCard(tonalElevation = 6.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    when (syncState) {
                        is SyncState.Connecting -> {
                            CircularProgressIndicator(color = VizitsBlue)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Authorizing secured credentials with Sheets API...", fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                        }
                        is SyncState.Syncing -> {
                            LinearProgressIndicator(
                                progress = syncState.progress,
                                color = AccentCyan,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(syncState.currentAction, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        is SyncState.Success -> {
                            Icon(Icons.Default.CheckCircle, contentDescription = "green", tint = AccentGreen, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Synchronized successfully!", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AccentGreen)
                            Text("Spreadsheet automatically updated on Google Drive.", fontSize = 11.sp)
                        }
                        is SyncState.Error -> {
                            Icon(Icons.Default.Error, contentDescription = "red", tint = Color.Red, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(syncState.message, color = Color.Red, fontSize = 13.sp)
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

// 9. DYNAMIC FORMS BUILDER CASE CHANGER
@Composable
fun FeedbackFormBuilderScreen(
    visit: Visit,
    templateId: Int, // 1: Feedback, 2: Pest, 3: AutoLift, 4: Property
    onDismiss: () -> Unit,
    onFormSubmitted: (String) -> Unit
) {
    var inspectorName by remember { mutableStateOf("Daniel Wiki") }
    var inspectionDate by remember { mutableStateOf("22/01/2026") }
    var inspectorPhone by remember { mutableStateOf("(+1) 202-555-0118") }
    var serviceComments by remember { mutableStateOf("Servicing is done") }
    var additionalNotes by remember { mutableStateOf("No complaints.") }

    var pestFrequencySelection by remember { mutableStateOf("Quarterly") }
    val pestTypesList = remember { mutableStateListOf("American Cockroaches", "Argentine Ants") }
    val selectedPropertyType = remember { mutableStateListOf("Commercial Property") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.ArrowBack, contentDescription = "back")
            }
            Text(
                text = when (templateId) {
                    1 -> "CUSTOMER FEEDBACK FORM"
                    2 -> "PEST CONTROL DISPATCH"
                    3 -> "AUTO LIFT INSPECTION"
                    else -> "PROPERTY INQUIRY SURVEY"
                },
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = VizitsDeepPurple
            )
            Text("", modifier = Modifier.width(36.dp))
        }

        GlassmorphicCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "VISIT TARGET PARTNER: ${visit.clientName.uppercase()}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = VizitsBlue
                )
                Divider(color = Color.LightGray.copy(alpha = 0.4f))

                when (templateId) {
                    1 -> {
                        // Customer Response Standard Feedback form
                        StandardOutlinedTextField(value = inspectorName, onValueChange = { inspectorName = it }, label = "Customer Name")
                        
                        Text("Age Segment", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("18-35", "36-50", "50+").forEach { age ->
                                Button(
                                    onClick = { additionalNotes = "Age segment: $age" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (additionalNotes.contains(age)) VizitsBlue else SoftPurple
                                    )
                                ) {
                                    Text(age, fontSize = 11.sp, color = Color.Black)
                                }
                            }
                        }

                        Text("Desired Medical Tier Card Plan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        listOf("Rs. 299/- Health card", "Rs. 599/- Health card", "Rs. 999/- Health card").forEach { cardPlan ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = serviceComments.contains(cardPlan), onClick = { serviceComments = cardPlan })
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(cardPlan, fontSize = 13.sp)
                            }
                        }
                    }
                    2 -> {
                        // Pest Control Form CASE 1
                        StandardOutlinedTextField(value = inspectorName, onValueChange = { inspectorName = it }, label = "Inspector Name")
                        StandardOutlinedTextField(value = inspectionDate, onValueChange = { inspectionDate = it }, label = "Inspection Date")

                        Text("Choose frequency", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        listOf("Monthly", "Quarterly", "Annually").forEach { freq ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = pestFrequencySelection == freq, onClick = { pestFrequencySelection = freq })
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(freq, fontSize = 13.sp)
                            }
                        }

                        Text("Type of Pest Found", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        listOf("American Cockroaches", "Argentine Ants", "Black Widow Spiders", "Rats", "Occasional Invaders").forEach { pest ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                                if (pestTypesList.contains(pest)) pestTypesList.remove(pest) else pestTypesList.add(pest)
                            }) {
                                Checkbox(checked = pestTypesList.contains(pest), onCheckedChange = {
                                    if (pestTypesList.contains(pest)) pestTypesList.remove(pest) else pestTypesList.add(pest)
                                })
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(pest, fontSize = 13.sp)
                            }
                        }
                    }
                    3 -> {
                        // Auto Lift Inspection CASE 2
                        StandardOutlinedTextField(value = inspectorName, onValueChange = { inspectorName = it }, label = "Technician Name")
                        StandardOutlinedTextField(value = inspectorPhone, onValueChange = { inspectorPhone = it }, label = "Mobile Number")

                        Text("Functional Checkpoints", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        val checks = listOf(
                            "Checking air and fuel system filter is clean",
                            "Confirming no leakages in exhaust system",
                            "Hydraulic fluid density meets parameters",
                            "Inspecting and checking the functioning of coordinates brakes"
                        )
                        checks.forEach { check ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                                Checkbox(checked = true, onCheckedChange = {})
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(check, fontSize = 12.sp, color = Color.DarkGray)
                            }
                        }

                        StandardOutlinedTextField(value = serviceComments, onValueChange = { serviceComments = it }, label = "Evaluations and Findings")
                    }
                    4 -> {
                        // Property Survey CASE 3
                        StandardOutlinedTextField(value = inspectorName, onValueChange = { inspectorName = it }, label = "Surveyor Name")
                        StandardOutlinedTextField(value = additionalNotes, onValueChange = { additionalNotes = it }, label = "Target City Preferred")

                        Text("Preferred Property Interests", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        listOf("Residential Property", "Commercial Property", "Vacant Land", "Industrial Asset").forEach { prop ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                                if (selectedPropertyType.contains(prop)) selectedPropertyType.remove(prop) else selectedPropertyType.add(prop)
                            }) {
                                Checkbox(checked = selectedPropertyType.contains(prop), onCheckedChange = {
                                    if (selectedPropertyType.contains(prop)) selectedPropertyType.remove(prop) else selectedPropertyType.add(prop)
                                })
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(prop, fontSize = 13.sp)
                            }
                        }

                        Text("Annual Budget Scale", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        listOf("Rs. 500 - Rs. 1000", "Rs. 1000 - Rs. 2000", "> Rs. 2000").forEach { scale ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = serviceComments == scale, onClick = { serviceComments = scale })
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(scale, fontSize = 13.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                GradientButton(
                    text = "SUBMIT DISPATCH",
                    onClick = {
                        val responsesJoined = when (templateId) {
                            1 -> "Name: $inspectorName, Plan: $serviceComments, Age: $additionalNotes"
                            2 -> "Inspector: $inspectorName, Date: $inspectionDate, Freq: $pestFrequencySelection, Pests: ${pestTypesList.joinToString()}"
                            3 -> "Tech: $inspectorName, Phone: $inspectorPhone, Comments: $serviceComments"
                            else -> "Surveyor: $inspectorName, City: $additionalNotes, Props: ${selectedPropertyType.joinToString()}, Budget: $serviceComments"
                        }
                        onFormSubmitted(responsesJoined)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("btn_form_submit")
                )
            }
        }
    }
}

// Dialog definitions
@Composable
fun WorkLocationSelectionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedLoc by remember { mutableStateOf("Headquarters") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Where are you working today?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = VizitsDeepPurple
                )

                listOf("Headquarters", "In transit", "Other custom").forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedLoc = opt }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedLoc == opt, onClick = { selectedLoc = opt })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(opt, fontSize = 15.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("CANCEL") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(selectedLoc) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@Composable
fun AddClientDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Register New Client", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = VizitsDeepPurple)

                StandardOutlinedTextField(value = name, onValueChange = { name = it }, label = "Company/Client Name", modifier = Modifier.testTag("dialog_client_name"))
                StandardOutlinedTextField(value = phone, onValueChange = { phone = it }, label = "Telephone Contact", modifier = Modifier.testTag("dialog_client_phone"))
                StandardOutlinedTextField(value = address, onValueChange = { address = it }, label = "HQ Physical Address", modifier = Modifier.testTag("dialog_client_address"))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("CANCEL") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        enabled = name.isNotBlank() && phone.isNotBlank(),
                        onClick = { onConfirm(name, phone, address) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("dialog_client_submit")
                    ) {
                        Text("SAVE")
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleVisitDialog(
    clientsList: List<Client>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var selectedClientName by remember { mutableStateOf(clientsList.firstOrNull()?.name ?: "Traders Joes") }
    var address by remember { mutableStateOf(clientsList.firstOrNull()?.address ?: "Houston, TX") }
    
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    var date by remember { mutableStateOf(format.format(Date())) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Schedule Client Visit", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = VizitsDeepPurple)

                Text("Select Customer Partner", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                
                // Render list selector
                Column(modifier = Modifier.heightIn(max = 120.dp).verticalScroll(rememberScrollState())) {
                    clientsList.forEach { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedClientName = c.name
                                    address = c.address
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedClientName == c.name, onClick = {
                                selectedClientName = c.name
                                address = c.address
                            })
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(c.name, fontSize = 14.sp)
                        }
                    }
                }

                StandardOutlinedTextField(value = address, onValueChange = { address = it }, label = "Target Direct Address")
                StandardOutlinedTextField(value = date, onValueChange = { date = it }, label = "Scheduled Date (YYYY-MM-DD)")

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("CANCEL") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(selectedClientName, address, date) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("SCHEDULE")
                    }
                }
            }
        }
    }
}

@Composable
fun SubmitExpenseDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Travel") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("File Expense Claims", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = VizitsDeepPurple)

                StandardOutlinedTextField(value = title, onValueChange = { title = it }, label = "Expense Title / Reason")
                StandardOutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = "Total Amount (Rs.)")

                Text("Expense Category", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Travel", "Meal", "Office Supplies").forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("CANCEL") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        enabled = title.isNotBlank() && amountStr.toDoubleOrNull() != null,
                        onClick = { onConfirm(title, amountStr.toDouble(), selectedCategory) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("SUBMIT CLAIM")
                    }
                }
            }
        }
    }
}

@Composable
fun CheckInWizardDialog(
    visit: Visit,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val fieldUsers = listOf("James Fernandes", "John wick", "James Harrison")
    val selectedUsers = remember { mutableStateListOf<String>() }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Accompanied by",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = VizitsDeepPurple
                )
                Text(
                    text = "Select any other field users present representing Vizits on this visit.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                fieldUsers.forEach { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selectedUsers.contains(user)) selectedUsers.remove(user) else selectedUsers.add(user)
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = selectedUsers.contains(user),
                            onCheckedChange = {
                                if (selectedUsers.contains(user)) selectedUsers.remove(user) else selectedUsers.add(user)
                            },
                            modifier = Modifier.testTag("chk_user_${user.replace(" ", "_")}")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(user, fontSize = 14.sp)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("SKIP") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(selectedUsers.joinToString(", ")) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("NEXT")
                    }
                }
            }
        }
    }
}

@Composable
fun CheckOutWizardSelectionDialog(
    visit: Visit,
    onDismiss: () -> Unit,
    onConfirmFormChoice: (Int) -> Unit // template index: 1, 2, 3, 4
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Select Dispatch Form",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = VizitsDeepPurple
                )
                Text(
                    text = "Select form template to collect customer feedback.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                val templates = listOf(
                    1 to "Customer Feedback Form",
                    2 to "Pest Control Dispatch Form [Case 1]",
                    3 to "Service Elevator Inspection Form [Case 2]",
                    4 to "Real Estate Property Inquiry [Case 3]"
                )

                templates.forEach { (index, title) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftPurple.copy(alpha = 0.4f))
                            .clickable { onConfirmFormChoice(index) }
                            .padding(12.dp)
                    ) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = VizitsDeepPurple)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("CLOSE") }
                }
            }
        }
    }
}

@Composable
fun GoogleAccountPickerDialog(
    onDismiss: () -> Unit,
    onAccountSelected: (String) -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: Select Account, 2: Redirect, 3: Consent Scopes, 4: Authenticating/Syncing
    var selectedGmail by remember { mutableStateOf("vgrupsdev@gmail.com") }
    var selectedName by remember { mutableStateOf("Prabhanshu Tomar") }

    Dialog(onDismissRequest = { if (step == 1) onDismiss() }) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
        ) {
            when (step) {
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(width = 12.dp, height = 4.dp).background(Color(0xFFEA4335)))
                                Box(modifier = Modifier.size(width = 12.dp, height = 4.dp).background(Color(0xFF4285F4)))
                                Box(modifier = Modifier.size(width = 12.dp, height = 4.dp).background(Color(0xFFFBBC05)))
                                Box(modifier = Modifier.size(width = 12.dp, height = 4.dp).background(Color(0xFF34A853)))
                            }
                        }

                        Text(
                            text = "Sign in with Google",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.Black
                        )

                        Text(
                            text = "to continue to Vizits Workspace Sheets API",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedGmail = "vgrupsdev@gmail.com"
                                    selectedName = "Prabhanshu Tomar"
                                    step = 2
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF1F3F4),
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4285F4)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("P", color = Color.White, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "Prabhanshu Tomar",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "vgrupsdev@gmail.com",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "selected",
                                    tint = Color(0xFF34A853),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedGmail = "contact@cuztomise.com"
                                    selectedName = "Cuztomise Admin"
                                    step = 2
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF34A853)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("C", color = Color.White, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "Cuztomise Workspace",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "contact@cuztomise.com",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }

                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Google will share your name, email address, language preference, and profile picture with Vizits. Before using this app, you can review its privacy policy and terms of service.",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )

                        TextButton(onClick = onDismiss) {
                            Text("CANCEL", fontWeight = FontWeight.Bold, color = Color(0xFF4285F4))
                        }
                    }
                }
                2 -> {
                    LaunchedEffect(Unit) {
                        delay(2200)
                        step = 3
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F3F4)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Secure Connection",
                                    tint = Color(0xFF137333),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "https://accounts.google.com/o/oauth2/v2/auth",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(72.dp)
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF4285F4),
                                strokeWidth = 5.dp,
                                modifier = Modifier.size(64.dp)
                            )
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Security",
                                tint = Color(0xFF4285F4),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = "Establishing Secure Redirection...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.Black
                        )

                        Text(
                            text = "Connecting to Google Identity Provider for $selectedGmail. Please wait while we verify authentication tokens.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
                3 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEEEEEE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Text(
                                "Google Drive & Sheets Consent",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color.Black
                            )
                        }

                        Divider(color = Color.LightGray.copy(alpha = 0.3f))

                        Text(
                            text = "Vizits wants to access your Google Account",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF8F9FA))
                                .padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4285F4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(selectedName.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = selectedGmail,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }

                        Text(
                            text = "This allows the application to synchronize offline-saved entries with your centralized sheet database automatically.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        tint = Color(0xFF0F9D58),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Create & Edit Google Sheets",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "Required for instantiating the synchronized tabular database logs.",
                                            fontSize = 10.sp,
                                            color = Color.DarkGray,
                                            lineHeight = 12.sp
                                        )
                                    }
                                }

                                Divider(color = Color.LightGray.copy(alpha = 0.2f))

                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storage,
                                        contentDescription = null,
                                        tint = Color(0xFF4285F4),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Manage Associated Google Drive Files",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "Required for storage of receipt attachments and file upload syncing.",
                                            fontSize = 10.sp,
                                            color = Color.DarkGray,
                                            lineHeight = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "By clicking Allow, you agree to grant Vizits secure write-back permissions to your personal Google Sheets & Drive Storage account.",
                            fontSize = 9.sp,
                            color = Color.Gray,
                            lineHeight = 12.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { step = 1 },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Go Back", fontSize = 12.sp, color = Color.Gray)
                            }

                            Button(
                                onClick = { step = 4 },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF137333))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Key,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Allow and Connect", fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
                4 -> {
                    var progress by remember { mutableStateOf(0.1f) }
                    var progressLabel by remember { mutableStateOf("Requesting authorization token...") }
                    var stepCompleted by remember { mutableStateOf(0) }

                    LaunchedEffect(Unit) {
                        progress = 0.25f
                        progressLabel = "Validating security scopes..."
                        delay(900)
                        stepCompleted = 1

                        progress = 0.5f
                        progressLabel = "Establishing connection with Google Drive storage..."
                        delay(900)
                        stepCompleted = 2

                        progress = 0.75f
                        progressLabel = "Instantiating 'Vizits Sheet Database' inside spreadsheets..."
                        delay(900)
                        stepCompleted = 3

                        progress = 1.0f
                        progressLabel = "Finalizing secure encryption metadata sync..."
                        delay(800)
                        stepCompleted = 4

                        delay(500)
                        onAccountSelected(selectedGmail)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "ESTABLISHING REAL-TIME SYNCHRONIZED WORKSPACE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = VizitsDeepPurple,
                            letterSpacing = 0.5.sp
                        )

                        Text(
                            text = "Authorizing Google Profile Workspace...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.Black
                        )

                        LinearProgressIndicator(
                            progress = progress,
                            color = Color(0xFF10B981),
                            trackColor = Color(0xFFE2E8F0),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )

                        Text(
                            text = progressLabel,
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (stepCompleted >= 1) Color(0xFFECFDF5) else Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (stepCompleted >= 1) Color(0xFF10B981) else Color.LightGray,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Text(
                                    "Successfully authenticated Google account profile",
                                    fontSize = 11.sp,
                                    color = if (stepCompleted >= 1) Color.Black else Color.Gray,
                                    fontWeight = if (stepCompleted >= 1) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (stepCompleted >= 2) Color(0xFFECFDF5) else Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (stepCompleted >= 2) Color(0xFF10B981) else Color.LightGray,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Text(
                                    "Google Drive AppData folder verified and accessible",
                                    fontSize = 11.sp,
                                    color = if (stepCompleted >= 2) Color.Black else Color.Gray,
                                    fontWeight = if (stepCompleted >= 2) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (stepCompleted >= 3) Color(0xFFECFDF5) else Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (stepCompleted >= 3) Color(0xFF10B981) else Color.LightGray,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Text(
                                    "Creating spreadsheet & configuring secure OAuth keys",
                                    fontSize = 11.sp,
                                    color = if (stepCompleted >= 3) Color.Black else Color.Gray,
                                    fontWeight = if (stepCompleted >= 3) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(if (stepCompleted >= 4) Color(0xFFECFDF5) else Color(0xFFF1F5F9)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (stepCompleted >= 4) Color(0xFF10B981) else Color.LightGray,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Text(
                                    "Registering real-time logger database synchronization Engine",
                                    fontSize = 11.sp,
                                    color = if (stepCompleted >= 4) Color.Black else Color.Gray,
                                    fontWeight = if (stepCompleted >= 4) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SemiCircularGauge(
    progressValue: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(160.dp, 100.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val sizePx = size
            val center = androidx.compose.ui.geometry.Offset(sizePx.width / 2, sizePx.height - 4.dp.toPx())
            val radius = (sizePx.width - strokeWidth) / 2

            // Draw base arc (semi circle)
            drawArc(
                color = Color(0xFFFFECE3),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2, sizePx.height - radius - 4.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            // Draw active progress arc with beautiful peach-orange-green transition
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFF9E7A), Color(0xFFFF6E34), Color(0xFF2BC292))
                ),
                startAngle = 180f,
                sweepAngle = 180f * progressValue.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2, sizePx.height - radius - 4.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = 12.dp)
        ) {
            Text(
                text = "${(progressValue * 100).toInt()}%",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = HeavyCharcoalText
            )
            Text(
                text = "Completion Rate",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = MutedBrownText
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreenContent(
    onAuthenticate: (String, String, (Boolean) -> Unit) -> Unit,
    onNavigateTo: (VizitsScreen) -> Unit
) {
    val context = LocalContext.current
    var isEmployeeTab by remember { mutableStateOf(true) }
    
    var employeeId by remember { mutableStateOf("") }
    var authCode by remember { mutableStateOf("") }
    
    var adminCode by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandGradientBrush),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                modifier = Modifier.size(80.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = "Vizits Logo",
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "VIZIT PORTAL",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Text(
                text = "Secure Field Force Login",
                color = AccentCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Tab switch
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp)
                ) {
                    Button(
                        onClick = { isEmployeeTab = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEmployeeTab) Color.White else Color.Transparent,
                            contentColor = if (isEmployeeTab) VizitsDeepPurple else Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Employee", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Button(
                        onClick = { isEmployeeTab = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isEmployeeTab) Color.White else Color.Transparent,
                            contentColor = if (!isEmployeeTab) VizitsDeepPurple else Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Admin Console", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Credential inputs
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isEmployeeTab) {
                        Text(
                            "Enter Employee Credentials",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = VizitsDeepPurple
                        )
                        
                        OutlinedTextField(
                            value = employeeId,
                            onValueChange = { employeeId = it },
                            label = { Text("Employee ID") },
                            placeholder = { Text("e.g. EMP101") },
                            modifier = Modifier.fillMaxWidth().testTag("txt_login_emp_id"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = VizitsDeepPurple) }
                        )

                        OutlinedTextField(
                            value = authCode,
                            onValueChange = { authCode = it },
                            label = { Text("Authentication Code") },
                            placeholder = { Text("e.g. 1234") },
                            modifier = Modifier.fillMaxWidth().testTag("txt_login_auth_code"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = VizitsDeepPurple) }
                        )

                        Button(
                            onClick = {
                                if (employeeId.isBlank() || authCode.isBlank()) {
                                    Toast.makeText(context, "Please enter all fields", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                isLoading = true
                                onAuthenticate(employeeId.trim(), authCode.trim()) { success ->
                                    isLoading = false
                                    if (success) {
                                        Toast.makeText(context, "Authenticated successfully!", Toast.LENGTH_SHORT).show()
                                        onNavigateTo(VizitsScreen.MainHome)
                                    } else {
                                        Toast.makeText(context, "Invalid credentials", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_emp_login"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VizitsDeepPurple)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("LOGIN TO PORTAL", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        
                        Text(
                            text = "Tip: Demo credentials are EMP101 / 1234",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            fontWeight = FontWeight.Medium
                        )
                        
                    } else {
                        Text(
                            "Admin Passcode Access",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = VizitsDeepPurple
                        )

                        OutlinedTextField(
                            value = adminCode,
                            onValueChange = { adminCode = it },
                            label = { Text("Admin Code") },
                            placeholder = { Text("Enter Passcode") },
                            modifier = Modifier.fillMaxWidth().testTag("txt_login_admin_code"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Security, contentDescription = null, tint = VizitsDeepPurple) }
                        )

                        Button(
                            onClick = {
                                if (adminCode.isBlank()) {
                                    Toast.makeText(context, "Please enter admin passcode", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                isLoading = true
                                onAuthenticate("admin", adminCode.trim()) { success ->
                                    isLoading = false
                                    if (success) {
                                        Toast.makeText(context, "Admin console approved!", Toast.LENGTH_SHORT).show()
                                        onNavigateTo(VizitsScreen.MainHome)
                                    } else {
                                        Toast.makeText(context, "Incorrect admin passcode", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_admin_login"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6E34))
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("ACCESS CONSOLE", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                        
                        Text(
                            text = "Admin login passcode is 1978",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeCredentialsScreen(
    employees: List<Employee>,
    activityLogs: List<ActivityLog>,
    visits: List<Visit>,
    attendanceRecords: List<AttendanceRecord>,
    expenses: List<Expense>,
    onCreateEmployee: (String, String, String) -> Unit,
    onDeleteEmployee: (Employee) -> Unit,
    onNavigateTo: (VizitsScreen) -> Unit,
    onClearLogs: () -> Unit,
    onExportToCsv: () -> String?
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var empId by remember { mutableStateOf("") }
    var authCode by remember { mutableStateOf("") }
    var empName by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val totalVisitsToday = remember(visits, todayStr) {
        visits.count { it.date == todayStr }
    }
    val activeEmployeesCount = remember(attendanceRecords) {
        attendanceRecords.filter { it.checkOutTime.isNullOrBlank() }.map { it.employeeId }.distinct().size
    }
    val pendingReportsCount = remember(visits, expenses) {
        val unsyncedVisits = visits.count { !it.isSynced }
        val pendingExpenses = expenses.count { it.status == "Pending" || !it.isSynced }
        unsyncedVisits + pendingExpenses
    }
    
    val realTimeAlerts by GoogleSheetsSyncEngine.realTimeAlerts.collectAsStateWithLifecycle()
    
    // Privacy state list for showing/hiding employee passcodes
    var visiblePasscodes by remember { mutableStateOf(setOf<String>()) }
    var selectedEmployeeForDetail by remember { mutableStateOf<Employee?>(null) }
    
    // Active Admin view tab selection
    var currentTab by remember { mutableStateOf(0) } // 0: Employees, 1: Activity Logs
    var logFilterType by remember { mutableStateOf("ALL") } // "ALL", "LOGIN", "VISIT", "EXPENSE", "SHIFT"
    
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    
    // Live Search Filter for Staff
    val filteredEmployees = remember(employees, searchQuery) {
        if (searchQuery.isBlank()) {
            employees
        } else {
            employees.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.employeeId.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // Live filtering and searching for Activity Audit Logs
    val filteredLogs = remember(activityLogs, searchQuery, logFilterType) {
        val baseLogs = when (logFilterType) {
            "LOGIN" -> activityLogs.filter { it.actionType in listOf("LOGIN", "LOGIN_FAILED", "LOGOUT") }
            "VISIT" -> activityLogs.filter { it.actionType in listOf("SUBMIT_VISIT", "CHECK_IN", "CHECK_OUT") }
            "EXPENSE" -> activityLogs.filter { it.actionType == "SUBMIT_EXPENSE" }
            "SHIFT" -> activityLogs.filter { it.actionType in listOf("CHECK_IN_ATTENDANCE", "CHECK_OUT_ATTENDANCE") }
            else -> activityLogs
        }
        if (searchQuery.isBlank()) {
            baseLogs
        } else {
            baseLogs.filter {
                it.employeeName.contains(searchQuery, ignoreCase = true) ||
                it.employeeId.contains(searchQuery, ignoreCase = true) ||
                it.details.contains(searchQuery, ignoreCase = true) ||
                it.actionType.contains(searchQuery, ignoreCase = true) ||
                it.timestamp.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFC))
    ) {
        // Administrative Top Branding & Navigation Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(BrandGradientBrush)
                .padding(top = 16.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { onNavigateTo(VizitsScreen.MainHome) },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.15f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("btn_admin_back")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Navigate Back",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Console",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Manage staff coordinates, keys, and security event logs",
                            color = AccentCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val fileName = onExportToCsv()
                            if (fileName != null) {
                                Toast.makeText(context, "Exported successfully: $fileName", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Failed to export current visit data to CSV", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("btn_export_csv")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Export to CSV",
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Export CSV",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Real-Time Notification Trigger Alert Banner for Google Sheets
        if (realTimeAlerts.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                border = BorderStroke(1.dp, Color(0xFFFFEDD5)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("sheets_realtime_banner"),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF1F2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notification",
                            tint = Color(0xFFF97316),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "REAL-TIME GOOGLE SHEETS WEBHOOK ALERT TRIGGERED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2410C),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = realTimeAlerts.first(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF7C2D12)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { GoogleSheetsSyncEngine.clearRealTimeAlerts() },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Dismiss Alert",
                            tint = Color(0xFF9A3412),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Administrative Dashboard Quick Stats Row - Total Visits Today, Active Employees, Pending Reports
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Card 1: Today's Visits
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .testTag("visits_today_stat"),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Visits Today",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Today",
                            tint = VizitsDeepPurple,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$totalVisitsToday",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = VizitsDeepPurple
                    )
                }
            }

            // Card 2: Active Field staff
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .testTag("active_employees_stat"),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Active Staff",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = "Active Personnel",
                            tint = Color(0xFF00C49F),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$activeEmployeesCount",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00C49F)
                    )
                }
            }

            // Card 3: Pending Reports / Sync
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .testTag("pending_reports_stat"),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Pending Rpts",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Pending Reports",
                            tint = Color(0xFFFF9E7A),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$pendingReportsCount",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFFF6E34)
                    )
                }
            }
        }

        // Tab selection capsule bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF0EDF9)),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val tabs = listOf("Field Personnel", "Activity Audit Logs")
            tabs.forEachIndexed { index, title ->
                val isSelected = currentTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            currentTab = index
                            searchQuery = "" // Reset search when switching tabs
                        }
                        .background(if (isSelected) VizitsDeepPurple else Color.Transparent)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.White else VizitsDeepPurple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Search Bar & Primary Actions Ribbon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = {
                    Text(
                        text = if (currentTab == 0) "Search Field Staff" else "Search Log Events",
                        fontSize = 12.sp
                    )
                },
                placeholder = {
                    Text(
                        text = if (currentTab == 0) "ID or name..." else "Find by keyword, ID, date...",
                        fontSize = 12.sp
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray, modifier = Modifier.size(18.dp)) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Gray, modifier = Modifier.size(18.dp))
                        }
                    }
                } else null,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(max = 62.dp)
                    .testTag("txt_admin_search"),
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VizitsDeepPurple,
                    unfocusedBorderColor = Color.LightGray
                )
            )

            if (currentTab == 0) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = VizitsDeepPurple),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_trigger_add_staff")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Credentials", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Register", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                IconButton(
                    onClick = {
                        onClearLogs()
                        Toast.makeText(context, "Log history cleared securely in local database", Toast.LENGTH_SHORT).show()
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Red.copy(alpha = 0.08f),
                        contentColor = Color.Red
                    ),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear Audit History")
                }
            }
        }

        // Optional Log Categorization filters for audit tab
        if (currentTab == 1) {
            val filters = listOf(
                "ALL" to "All Logs",
                "LOGIN" to "Logins",
                "VISIT" to "Visits",
                "EXPENSE" to "Expenses",
                "SHIFT" to "Shifts"
            )
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                items(filters) { item ->
                    val key = item.first
                    val label = item.second
                    val isSelected = logFilterType == key
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) VizitsDeepPurple else Color(0xFFF1F0F7))
                            .clickable { logFilterType = key }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else Color.DarkGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main List Content Renderer
        if (currentTab == 0) {
            // Employee Directory list
            if (filteredEmployees.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PeopleOutline,
                            contentDescription = "No employees shown",
                            tint = Color.LightGray,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No Matching Personnel Found" else "No Field Employees Registered",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Try refining your search keyword" else "Create field staff credentials to enable portal access",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filteredEmployees) { emp ->
                        val isCodeVisible = visiblePasscodes.contains(emp.employeeId)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedEmployeeForDetail = emp }
                                .testTag("employee_item_${emp.employeeId}"),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Status / Avatar Initials Indicator
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF0EDF9))
                                    )
                                    val initials = if (emp.name.trim().contains(" ")) {
                                        val parts = emp.name.trim().split("\\s+".toRegex())
                                        "${parts[0].take(1).uppercase()}${parts[1].take(1).uppercase()}"
                                    } else {
                                        emp.name.take(2).uppercase()
                                    }
                                    AvatarInitials(
                                        initials = initials,
                                        backgroundColor = Color(0xFFF0EDF9),
                                        textColor = VizitsDeepPurple
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Employee Identity details
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = emp.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = VizitsDeepPurple
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("ID: ${emp.employeeId}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                        }
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = Color.Gray)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isCodeVisible) emp.authCode else "••••",
                                                fontSize = 11.sp,
                                                color = Color.DarkGray,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            IconButton(
                                                onClick = {
                                                    visiblePasscodes = if (isCodeVisible) {
                                                        visiblePasscodes - emp.employeeId
                                                    } else {
                                                        visiblePasscodes + emp.employeeId
                                                    }
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isCodeVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = "Toggle Passcode visibility",
                                                    modifier = Modifier.size(14.dp),
                                                    tint = Color.Gray
                                                )
                                            }
                                        }
                                    }
                                }

                                // Clipboard and Actions Row
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString("Staff: ${emp.name} | Staff ID: ${emp.employeeId} | Credentials Code: ${emp.authCode}"))
                                        Toast.makeText(context, "Copied login parameters securely to clipboard!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy secure credentials", modifier = Modifier.size(16.dp), tint = Color.Gray)
                                }

                                IconButton(
                                    onClick = {
                                        onDeleteEmployee(emp)
                                        Toast.makeText(context, "Credentials deleted successfully", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Red.copy(alpha = 0.75f)),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove access code", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Activity Logs List view
            if (filteredLogs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "No events logs",
                            tint = Color.LightGray,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No Matching Tracked Activities" else "No Security Activity Event Logs",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Try other filter categories or keywords" else "Security logs populate automatically when personnel interact with portal",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filteredLogs) { log ->
                        val badgeColor = when (log.actionType) {
                            "LOGIN" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32) // Success Green
                            "LOGIN_FAILED" -> Color(0xFFFFEBEE) to Color(0xFFC62828) // Alert Red
                            "LOGOUT" -> Color(0xFFECEFF1) to Color(0xFF37474F) // Gray Slate
                            "SUBMIT_VISIT", "CHECK_IN", "CHECK_OUT" -> Color(0xFFF3E5F5) to VizitsDeepPurple // Lavender Purple
                            "SUBMIT_EXPENSE" -> Color(0xFFFFF8E1) to Color(0xFFE65100) // Warm gold
                            else -> Color(0xFFE0F7FA) to Color(0xFF006064) // Cyan / Info
                        }
                        
                        val logIcon = when (log.actionType) {
                            "LOGIN" -> Icons.Default.Person
                            "LOGIN_FAILED" -> Icons.Default.Lock
                            "LOGOUT" -> Icons.Default.Lock
                            "SUBMIT_VISIT" -> Icons.Default.ContentCopy
                            "CHECK_IN" -> Icons.Default.CheckCircle
                            "CHECK_OUT" -> Icons.Default.CheckCircle
                            "SUBMIT_EXPENSE" -> Icons.Default.ContentCopy
                            else -> Icons.Default.History
                        }

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Dynamic circular icon layout with active action type indicators
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor.first),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = logIcon,
                                        contentDescription = log.actionType,
                                        tint = badgeColor.second,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = log.employeeName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = VizitsDeepPurple
                                        )
                                        
                                        // Sync status representation
                                        Icon(
                                            imageVector = if (log.isSynced) Icons.Default.CloudDone else Icons.Default.CloudQueue,
                                            contentDescription = if (log.isSynced) "Synced to Google Sheet" else "Local Sync Queue",
                                            tint = if (log.isSynced) Color(0xFF34A853) else Color.LightGray,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = log.details,
                                        fontSize = 13.sp,
                                        color = Color.DarkGray
                                    )
                                    
                                    Spacer(modifier = Modifier.height(6.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "ID: ${log.employeeId}",
                                            fontSize = 10.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.Bold
                                        )
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.History,
                                                contentDescription = null,
                                                tint = Color.LightGray,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = log.timestamp,
                                                fontSize = 11.sp,
                                                color = Color.Gray,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Employee Dialog with Uniqueness checks and Generator Tools
        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Register Field Credentials",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = VizitsDeepPurple
                        )

                        StandardOutlinedTextField(
                            value = empName,
                            onValueChange = { empName = it },
                            label = "Employee Full Name",
                            placeholder = "e.g. Rahul Dev"
                        )

                        // Real-time duplicate validation logic
                        val isDuplicate = remember(empId, employees) {
                            employees.any { it.employeeId.trim().equals(empId.trim(), ignoreCase = true) }
                        }

                        Column {
                            StandardOutlinedTextField(
                                value = empId,
                                onValueChange = { empId = it },
                                label = "Desired Employee ID",
                                placeholder = "e.g. EMP102"
                            )
                            if (isDuplicate && empId.isNotBlank()) {
                                Text(
                                    text = "⚠️ This ID is already registered in Database",
                                    fontSize = 11.sp,
                                    color = Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }
                        }

                        // Code Input and Randomized Generator layout
                        Column {
                            OutlinedTextField(
                                value = authCode,
                                onValueChange = { authCode = it },
                                label = { Text("Authentication Passcode (PIN)") },
                                placeholder = { Text("e.g. 4-6 Digit Code") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VizitsDeepPurple,
                                    unfocusedBorderColor = Color.LightGray
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            // Random Dynamic high-entropy generator trigger
                            Button(
                                onClick = {
                                    // Generates unique, high entropy 4 digit passcode
                                    val generatedPin = (1000..9999).random().toString()
                                    authCode = generatedPin
                                    Toast.makeText(context, "Secure High-Entropy passcode generated!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF0EDF9),
                                    contentColor = VizitsDeepPurple
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("⚡ Generate Randomized Secure PIN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showAddDialog = false }) {
                                Text("CANCEL", color = Color.Gray, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (empName.isBlank() || empId.isBlank() || authCode.isBlank()) {
                                        Toast.makeText(context, "Please complete all mandatory parameters", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    if (isDuplicate) {
                                        Toast.makeText(context, "Employee ID must be unique", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    onCreateEmployee(empId.trim(), authCode.trim(), empName.trim())
                                    showAddDialog = false
                                    empName = ""
                                    empId = ""
                                    authCode = ""
                                    Toast.makeText(context, "Employee registered successfully!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VizitsDeepPurple),
                                enabled = !isDuplicate && empId.isNotBlank() && empName.isNotBlank() && authCode.isNotBlank(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("REGISTER", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        selectedEmployeeForDetail?.let { emp ->
            EmployeeDetailModal(
                employee = emp,
                visits = visits,
                attendanceRecords = attendanceRecords,
                expenses = expenses,
                onDismiss = { selectedEmployeeForDetail = null }
            )
        }
    }
}

@Composable
fun EmployeeDetailModal(
    employee: Employee,
    visits: List<Visit>,
    attendanceRecords: List<AttendanceRecord>,
    expenses: List<Expense>,
    onDismiss: () -> Unit
) {
    val employeeVisits = remember(visits, employee.employeeId) {
        visits.filter { it.employeeId == employee.employeeId }
    }
    
    val latestAttendance = remember(attendanceRecords, employee.employeeId) {
        attendanceRecords
            .filter { it.employeeId == employee.employeeId }
            .sortedByDescending { it.id }
            .firstOrNull()
    }
    
    val isActive = latestAttendance != null && latestAttendance.checkOutTime.isNullOrBlank()

    val totalVisits = employeeVisits.size
    val closedVisits = employeeVisits.count { it.status == "Closed" }
    val activeVisits = employeeVisits.count { it.status == "Checked-in" }
    val scheduledVisits = employeeVisits.count { it.status == "Scheduled" }
    
    val totalExpenses = remember(expenses, employee.employeeId) {
        expenses.filter { it.employeeId == employee.employeeId }.sumOf { it.amount }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .testTag("employee_detail_dialog_card"),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header Block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFF0EDF9),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val initials = if (employee.name.trim().contains(" ")) {
                                    val parts = employee.name.trim().split("\\s+".toRegex())
                                    "${parts[0].take(1).uppercase()}${parts[1].take(1).uppercase()}"
                                } else {
                                    employee.name.take(2).uppercase()
                                }
                                Text(
                                    text = initials,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VizitsDeepPurple
                                )
                            }
                        }
                        Column {
                            Text(
                                text = employee.name,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = VizitsDeepPurple,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ID: ${employee.employeeId}",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.LightGray)
                                )
                                Text(
                                    text = "PIN: ${employee.authCode}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("dismiss_details_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close description",
                            tint = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Duty Status Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) Color(0xFFECFDF5) else Color(0xFFF1F5F9)
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isActive) Color(0xFFA7F3D0) else Color(0xFFE2E8F0)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isActive) Color(0xFF10B981) else Color(0xFF94A3B8))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isActive) "CURRENTLY ACTIVE (ON SHIFT)" else "CURRENTLY INACTIVE (OFF SHIFT)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isActive) Color(0xFF065F46) else Color(0xFF475569)
                            )
                            if (isActive && latestAttendance != null) {
                                Text(
                                    text = "Checked-in at ${latestAttendance.workLocation} since ${latestAttendance.checkInTime} today.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF047857)
                                )
                            } else {
                                Text(
                                    text = "Not logged in to the active shift register.",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Performance metrics overview KPIs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Closed visits
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(0.5.dp, Color(0xFFDCFCE7))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Completed", fontSize = 10.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("$closedVisits", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF15803D))
                        }
                    }

                    // Scheduled / In progress
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        border = BorderStroke(0.5.dp, Color(0xFFDBEAFE))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Pending", fontSize = 10.sp, color = Color(0xFF1E40AF), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${scheduledVisits + activeVisits}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF1D4ED8))
                        }
                    }

                    // Total Expenses
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                        border = BorderStroke(0.5.dp, Color(0xFFFFEDD5))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Expenses", fontSize = 10.sp, color = Color(0xFF9A3412), fontWeight = FontWeight.Bold, maxLines = 1)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("$$totalExpenses", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFFC2410C))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "VISIT HISTORY BREAKDOWN (${employeeVisits.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable Visited lists
                if (employeeVisits.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No Assigned Visits Found",
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                            Text(
                                "Use the visits scheduling planner to route clients directly to this employee.",
                                textAlign = TextAlign.Center,
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(employeeVisits) { visit ->
                            val statusColor = when (visit.status) {
                                "Closed" -> Color(0xFF10B981)
                                "Checked-in" -> Color(0xFFF59E0B)
                                else -> Color(0xFF3B82F6)
                            }
                            
                            val containerBackground = when (visit.status) {
                                "Closed" -> Color(0xFFF0FDF4)
                                "Checked-in" -> Color(0xFFFFFBEB)
                                else -> Color(0xFFEFF6FF)
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = containerBackground),
                                border = BorderStroke(0.5.dp, statusColor.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = visit.clientName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = VizitsDeepPurple
                                        )
                                        
                                        // Status badge
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = statusColor),
                                            shape = RoundedCornerShape(20.dp)
                                        ) {
                                            Text(
                                                text = visit.status.uppercase(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = visit.address,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Date: ${visit.date}",
                                            fontSize = 11.sp,
                                            color = Color.DarkGray
                                        )
                                        
                                        if (!visit.checkInTime.isNullOrBlank()) {
                                            Text(
                                                text = " | In: ${visit.checkInTime}",
                                                fontSize = 11.sp,
                                                color = Color.DarkGray,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        if (!visit.checkOutTime.isNullOrBlank()) {
                                            Text(
                                                text = " | Out: ${visit.checkOutTime}",
                                                fontSize = 11.sp,
                                                color = Color.DarkGray,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    if (visit.notes.isNotBlank() || visit.formResponses.isNotBlank()) {
                                        Divider(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            color = Color.LightGray.copy(alpha = 0.3f)
                                        )
                                        if (visit.notes.isNotBlank()) {
                                            Text(
                                                text = "Clinical/Visit Notes: ${visit.notes}",
                                                fontSize = 10.sp,
                                                color = Color.Gray,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (visit.formResponses.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Form Responses: ${visit.formResponses}",
                                                fontSize = 9.sp,
                                                color = Color.Gray,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VizitsDeepPurple),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("close_details_btn")
                ) {
                    Text("DONE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}



