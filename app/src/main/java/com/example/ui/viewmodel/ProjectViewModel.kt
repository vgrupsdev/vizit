package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.repository.ProjectRepository
import com.example.data.sync.GoogleSheetsSyncEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ProjectViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository
    val allClients: StateFlow<List<Client>>
    val allVisits: StateFlow<List<Visit>>
    val allExpenses: StateFlow<List<Expense>>
    val allHolidays: StateFlow<List<Holiday>>
    val attendanceRecords: StateFlow<List<AttendanceRecord>>
    val userProfile: StateFlow<UserProfile?>
    val allEmployees: StateFlow<List<Employee>>
    val allActivityLogs: StateFlow<List<ActivityLog>>

    // User authentication & session state
    private val _currentUserId = MutableStateFlow("")
    val currentUserId: StateFlow<String> = _currentUserId

    private val _currentUserName = MutableStateFlow("")
    val currentUserName: StateFlow<String> = _currentUserName

    private val _currentUserRole = MutableStateFlow("") // "Admin" or "Employee"
    val currentUserRole: StateFlow<String> = _currentUserRole

    // Attendance working state
    private val _isWorking = MutableStateFlow(false)
    val isWorking: StateFlow<Boolean> = _isWorking

    private val _currentWorkLocation = MutableStateFlow("Headquarters")
    val currentWorkLocation: StateFlow<String> = _currentWorkLocation

    private val _currentAttendanceRecordId = MutableStateFlow<Int?>(null)
    val currentAttendanceRecordId: StateFlow<Int?> = _currentAttendanceRecordId

    private val _workStartTime = MutableStateFlow<String?>(null)
    val workStartTime: StateFlow<String?> = _workStartTime

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ProjectRepository(database.projectDao())

        allClients = repository.allClients
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allVisits = combine(repository.allVisits, _currentUserRole, _currentUserId) { list, role, userId ->
            if (role == "Admin") list else list.filter { it.employeeId == userId }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allExpenses = combine(repository.allExpenses, _currentUserRole, _currentUserId) { list, role, userId ->
            if (role == "Admin") list else list.filter { it.employeeId == userId }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allHolidays = repository.allHolidays
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        attendanceRecords = combine(repository.attendanceRecords, _currentUserRole, _currentUserId) { list, role, userId ->
            if (role == "Admin") list else list.filter { it.employeeId == userId }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        userProfile = repository.userProfile
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        allEmployees = repository.allEmployees
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allActivityLogs = repository.allActivityLogs
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Seed default parameters & check continuous work session state
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
            restoreWorkingSession()
        }
    }

    private suspend fun restoreWorkingSession() {
        val records = attendanceRecords.firstOrNull() ?: repository.attendanceRecords.first()
        val latest = records.firstOrNull()
        if (latest != null && latest.checkOutTime == null) {
            _isWorking.value = true
            _currentWorkLocation.value = latest.workLocation
            _currentAttendanceRecordId.value = latest.id
            _workStartTime.value = latest.checkInTime
        }
    }

    // Work Attendance Actions
    fun startWorking(location: String) {
        viewModelScope.launch {
            val recordId = repository.checkInAttendance(location, _currentUserId.value)
            _isWorking.value = true
            _currentWorkLocation.value = location
            _currentAttendanceRecordId.value = recordId.toInt()
            
            val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            _workStartTime.value = timeFormat.format(Date())

            repository.addActivityLog(
                employeeId = _currentUserId.value,
                employeeName = _currentUserName.value,
                actionType = "CHECK_IN_ATTENDANCE",
                details = "Started active field work duty at $location"
            )
        }
    }

    fun stopWorking() {
        val recordId = _currentAttendanceRecordId.value
        if (recordId != null) {
            viewModelScope.launch {
                repository.addActivityLog(
                    employeeId = _currentUserId.value,
                    employeeName = _currentUserName.value,
                    actionType = "CHECK_OUT_ATTENDANCE",
                    details = "Stopped active field work duty shift"
                )
                repository.checkOutAttendance(recordId)
                _isWorking.value = false
                _currentAttendanceRecordId.value = null
                _workStartTime.value = null
            }
        }
    }

    // Google Sheets Actions
    fun linkWorkspaceEmail(email: String) {
        GoogleSheetsSyncEngine.linkGmail(email)
        viewModelScope.launch {
            val link = GoogleSheetsSyncEngine.spreadsheetUrl.value
            repository.updateProfile(
                UserProfile(
                    id = 1,
                    name = userProfile.value?.name ?: "Prabhanshu Tiwari",
                    email = email,
                    googleSheetsLink = link,
                    googleSheetsId = "sheet_id_${System.currentTimeMillis()}",
                    isLinked = true
                )
            )
        }
    }

    fun unlinkWorkspaceEmail() {
        GoogleSheetsSyncEngine.unlinkGmail()
        viewModelScope.launch {
            repository.updateProfile(
                UserProfile(
                    id = 1,
                    name = userProfile.value?.name ?: "Prabhanshu Tiwari",
                    email = "",
                    googleSheetsLink = "",
                    googleSheetsId = "",
                    isLinked = false
                )
            )
        }
    }

    fun triggerGoogleSheetsSync() {
        viewModelScope.launch {
            val clients = allClients.value
            val visits = allVisits.value
            val expenses = allExpenses.value
            val attendance = attendanceRecords.value
            val logs = allActivityLogs.value
            
            GoogleSheetsSyncEngine.performFullSync(clients, visits, expenses, attendance, logs)
            
            // Mark all items as synced in database
            clients.forEach { repository.updateClientSync(it.id, true) }
            visits.forEach { repository.updateVisitSync(it.id, true) }
            expenses.forEach { repository.updateExpenseSync(it.id, true) }
            logs.forEach { repository.updateActivityLogSync(it.id, true) }
        }
    }

    // Client operations
    fun createClient(name: String, phone: String, address: String) {
        viewModelScope.launch {
            val initials = if (name.isNotEmpty()) {
                val parts = name.trim().split(" ")
                if (parts.size > 1) {
                    "${parts[0].uppercase().take(1)}${parts[1].uppercase().take(1)}"
                } else {
                    name.uppercase().take(2)
                }
            } else {
                "CL"
            }
            repository.addClient(
                Client(
                    name = name,
                    phone = phone,
                    address = address,
                    initials = initials
                )
            )
            repository.addActivityLog(
                employeeId = _currentUserId.value.ifBlank { "system" },
                employeeName = _currentUserName.value.ifBlank { "System" },
                actionType = "CLIENT_CREATION",
                details = "Registered client company: $name"
            )
        }
    }

    // Visit operations
    fun scheduleNewVisit(clientName: String, address: String, date: String) {
        viewModelScope.launch {
            repository.scheduleVisit(
                Visit(
                    clientName = clientName,
                    address = address,
                    date = date,
                    status = "Scheduled",
                    employeeId = _currentUserId.value
                )
            )
            repository.addActivityLog(
                employeeId = _currentUserId.value,
                employeeName = _currentUserName.value,
                actionType = "SUBMIT_VISIT",
                details = "Scheduled new client visit with $clientName scheduled for $date"
            )
            // Trigger real-time Google Sheets logger notification
            try {
                GoogleSheetsSyncEngine.appendRealTimeLogAlert(
                    employeeId = _currentUserId.value.ifBlank { "system" },
                    employeeName = _currentUserName.value.ifBlank { "System Admin" },
                    visitDetails = "$clientName (Date: $date)"
                )
                repository.addActivityLog(
                    employeeId = _currentUserId.value.ifBlank { "system" },
                    employeeName = _currentUserName.value.ifBlank { "System Admin" },
                    actionType = "SUBMIT_VISIT_ALERT",
                    details = "Real-time Google Sheets triggers logged: Alert created in 'Logs' sheet."
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun checkInToVisit(visitId: Int, accompaniedBy: String) {
        viewModelScope.launch {
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val timeStr = timeFormat.format(Date())
            repository.checkInVisit(visitId, timeStr, accompaniedBy)
            repository.addActivityLog(
                employeeId = _currentUserId.value,
                employeeName = _currentUserName.value,
                actionType = "CHECK_IN",
                details = "Checked in to Visit ID $visitId. Accompanying staff: ${accompaniedBy.ifBlank { "None" }}"
            )
        }
    }

    fun checkOutOfVisit(visitId: Int, notes: String, formResponses: String) {
        viewModelScope.launch {
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val timeStr = timeFormat.format(Date())
            repository.checkOutVisit(visitId, timeStr, notes, formResponses)
            repository.addActivityLog(
                employeeId = _currentUserId.value,
                employeeName = _currentUserName.value,
                actionType = "CHECK_OUT",
                details = "Checked out of Visit ID $visitId with notes"
            )
        }
    }

    // Expense operations
    fun addExpense(title: String, amount: Double, category: String, date: String) {
        viewModelScope.launch {
            repository.submitExpense(
                Expense(
                    title = title,
                    amount = amount,
                    category = category,
                    date = date,
                    status = "Pending",
                    employeeId = _currentUserId.value
                )
            )
            repository.addActivityLog(
                employeeId = _currentUserId.value,
                employeeName = _currentUserName.value,
                actionType = "SUBMIT_EXPENSE",
                details = "Filed new reimbursement for $category: Rs. $amount ($title)"
            )
        }
    }

    // Admin Employee Management & Authentication Actions
    fun createEmployee(id: String, code: String, name: String) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.addEmployee(
                Employee(
                    employeeId = id,
                    authCode = code,
                    name = name,
                    createdAt = dateStr
                )
            )
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
        }
    }

    fun authenticateUser(id: String, code: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (id.trim().lowercase() == "admin" && code == "1978") {
                _currentUserId.value = "admin"
                _currentUserName.value = "Admin"
                _currentUserRole.value = "Admin"
                repository.addActivityLog("admin", "Admin", "LOGIN", "Administrator portal safe login session started.")
                onResult(true)
                restoreWorkingSession()
            } else {
                val emp = repository.findEmployeeById(id.trim())
                if (emp != null && emp.authCode == code) {
                    _currentUserId.value = emp.employeeId
                    _currentUserName.value = emp.name
                    _currentUserRole.value = "Employee"
                    repository.addActivityLog(emp.employeeId, emp.name, "LOGIN", "Employee successful portal authentication.")
                    onResult(true)
                    restoreWorkingSession()
                } else {
                    repository.addActivityLog(id.trim().ifBlank { "unknown" }, "Guest", "LOGIN_FAILED", "Failed authentication attempt on account ID.")
                    onResult(false)
                }
            }
        }
    }

    fun logout() {
        val oId = _currentUserId.value
        val oName = _currentUserName.value
        viewModelScope.launch {
            repository.addActivityLog(oId.ifBlank { "unknown" }, oName.ifBlank { "Guest" }, "LOGOUT", "Terminated portal session.")
        }
        _currentUserId.value = ""
        _currentUserName.value = ""
        _currentUserRole.value = ""
        _isWorking.value = false
        _currentAttendanceRecordId.value = null
        _workStartTime.value = null
    }

    fun clearActivityLogs() {
        viewModelScope.launch {
            repository.clearActivityLogs()
        }
    }

    fun exportVisitsToCsv(): String? {
        val visits = allVisits.value
        val context = getApplication<Application>()
        
        val csvContent = buildString {
            append("ID,Client Name,Address,Date,Check-in Time,Check-out Time,Status,Accompanying Users,Latitude,Longitude,Employee ID,Sync Status,Notes,Form Responses\n")
            for (v in visits) {
                val escapedName = escapeCsv(v.clientName)
                val escapedAddress = escapeCsv(v.address)
                val escapedNotes = escapeCsv(v.notes)
                val escapedResponses = escapeCsv(v.formResponses)
                val escapedAccompanying = escapeCsv(v.accompanyingUsers)
                append("${v.id},$escapedName,$escapedAddress,${v.date},${v.checkInTime ?: ""},${v.checkOutTime ?: ""},${v.status},$escapedAccompanying,${v.latitude ?: ""},${v.longitude ?: ""},${v.employeeId},${if (v.isSynced) "Synced" else "Pending Sync"},$escapedNotes,$escapedResponses\n")
            }
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Vizits_Report_Visits_$timestamp.csv"

        val resultFileName = try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.Downloads.MIME_TYPE, "text/csv")
                    put(android.provider.MediaStore.Downloads.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri)?.use { outputStream ->
                        outputStream.write(csvContent.toByteArray())
                    }
                    fileName
                } else {
                    null
                }
            } else {
                val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }
                val file = java.io.File(downloadsDir, fileName)
                java.io.FileOutputStream(file).use { fos ->
                    fos.write(csvContent.toByteArray())
                }
                fileName
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }

        if (resultFileName != null) {
            viewModelScope.launch {
                repository.addActivityLog(
                    employeeId = _currentUserId.value.ifBlank { "admin" },
                    employeeName = _currentUserName.value.ifBlank { "Admin" },
                    actionType = "EXPORT_CSV",
                    details = "Exported ${visits.size} visit reports to CSV downloads folder: $resultFileName"
                )
            }
        }
        return resultFileName
    }

    private fun escapeCsv(value: String): String {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\""
        }
        return value
    }
}
