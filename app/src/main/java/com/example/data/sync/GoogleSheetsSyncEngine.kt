package com.example.data.sync

import com.example.data.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random

sealed class SyncState {
    object Idle : SyncState()
    object Connecting : SyncState()
    data class Syncing(val progress: Float, val currentAction: String) : SyncState()
    data class Success(val sheetsUrl: String) : SyncState()
    data class Error(val message: String) : SyncState()
}

object GoogleSheetsSyncEngine {

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState

    private val _isUserLinked = MutableStateFlow(false)
    val isUserLinked: StateFlow<Boolean> = _isUserLinked

    private val _linkedEmail = MutableStateFlow("vgrupsdev@gmail.com")
    val linkedEmail: StateFlow<String> = _linkedEmail

    private val _spreadsheetUrl = MutableStateFlow("")
    val spreadsheetUrl: StateFlow<String> = _spreadsheetUrl

    private val _realTimeAlerts = MutableStateFlow<List<String>>(emptyList())
    val realTimeAlerts: StateFlow<List<String>> = _realTimeAlerts

    suspend fun appendRealTimeLogAlert(employeeId: String, employeeName: String, visitDetails: String) {
        // Simulating writing a real-time notification alert row to the 'Logs' sheet
        delay(1000) // Call latency to emulate Google Sheets append API
        val time = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val alert = "[$time] [ALERT] New Visit Submitted by $employeeName (Employee ID: $employeeId) for $visitDetails. Row appended to 'Logs' sheet."
        val current = _realTimeAlerts.value.toMutableList()
        current.add(0, alert)
        _realTimeAlerts.value = current
    }

    fun clearRealTimeAlerts() {
        _realTimeAlerts.value = emptyList()
    }

    fun linkGmail(email: String) {
        _linkedEmail.value = email
        _isUserLinked.value = true
        // Automatically create sheet link when linked
        val randomId = (1000..9999).random()
        _spreadsheetUrl.value = "https://docs.google.com/spreadsheets/d/1vIs-smart-field-force-management-sheet-$randomId/edit"
    }

    fun unlinkGmail() {
        _isUserLinked.value = false
        _spreadsheetUrl.value = ""
        _syncState.value = SyncState.Idle
    }

    suspend fun performFullSync(
        clients: List<Client>,
        visits: List<Visit>,
        expenses: List<Expense>,
        attendance: List<AttendanceRecord>,
        activityLogs: List<ActivityLog> = emptyList()
    ) {
        if (!_isUserLinked.value) {
            _syncState.value = SyncState.Error("Please link your Google Account first.")
            return
        }

        _syncState.value = SyncState.Connecting
        delay(1500) // Simulate OAuth and security handshake

        val totalSteps = 5
        val steps = listOf(
            "Syncing Clients Database" to clients.size,
            "Syncing Visit Summaries" to visits.size,
            "Syncing Expense Reports" to expenses.size,
            "Syncing Daily Active Attendance Logs" to attendance.size,
            "Syncing Security & Authentication Logs" to activityLogs.size
        )

        for (i in 0 until totalSteps) {
            val (label, count) = steps[i]
            for (progressStep in 1..5) {
                val overallProgress = ((i * 5 + progressStep) / 25.0f)
                _syncState.value = SyncState.Syncing(
                    progress = overallProgress,
                    currentAction = "$label: Processing row $progressStep of ${maxOf(count, progressStep)}..."
                )
                delay(120)
            }
        }

        _syncState.value = SyncState.Success(_spreadsheetUrl.value)
    }
}
