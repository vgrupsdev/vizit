package com.example.data.repository

import com.example.data.local.ProjectDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class ProjectRepository(private val dao: ProjectDao) {

    val allClients: Flow<List<Client>> = dao.getAllClients()
    val allVisits: Flow<List<Visit>> = dao.getAllVisits()
    val allExpenses: Flow<List<Expense>> = dao.getAllExpenses()
    val allHolidays: Flow<List<Holiday>> = dao.getAllHolidays()
    val attendanceRecords: Flow<List<AttendanceRecord>> = dao.getAttendanceRecords()
    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val allEmployees: Flow<List<Employee>> = dao.getAllEmployees()

    // Seeds initial data if empty
    suspend fun seedInitialDataIfEmpty() {
        val currentClients = allClients.firstOrNull()
        if (currentClients.isNullOrEmpty()) {
            // Seed clients
            val clients = listOf(
                Client(name = "Traders Joes", phone = "(+1) 713-555-0143", address = "Houston, TX", initials = "TJ"),
                Client(name = "Delicious Delights", phone = "(+1) 281-555-0192", address = "Houston, TX", initials = "DD"),
                Client(name = "Grocer Supreme", phone = "(+1) 832-555-0188", address = "Houston, TX", initials = "GS"),
                Client(name = "Food Town", phone = "(+1) 713-555-0177", address = "MAIN - Houston, TX", initials = "FT"),
                Client(name = "Green Feast", phone = "(+1) 281-555-0155", address = "715 Henderson St, Houston, TX 77007", initials = "GF")
            )
            for (c in clients) {
                dao.insertClient(c)
            }

            // Seed user profile
            dao.insertUserProfile(
                UserProfile(
                    id = 1,
                    name = "Prabhanshu Tiwari",
                    email = "vgrupsdev@gmail.com",
                    googleSheetsLink = "",
                    isLinked = false
                )
            )

            // Seed holidays
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)
            val holidays = listOf(
                Holiday(title = "New Year's Day", date = "$currentYear-01-01"),
                Holiday(title = "Independence Day", date = "$currentYear-07-04"),
                Holiday(title = "Thanksgiving Day", date = "$currentYear-11-26"),
                Holiday(title = "Christmas Day", date = "$currentYear-12-25"),
                Holiday(title = "New Year's Eve", date = "$currentYear-12-31", isOptional = true)
            )
            for (h in holidays) {
                dao.insertHoliday(h)
            }

            // Seed default visits
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = format.format(Date())
            val visits = listOf(
                Visit(clientName = "Traders Joes", address = "Houston, TX", date = todayStr, status = "Scheduled"),
                Visit(clientName = "Delicious Delights", address = "Houston, TX", date = todayStr, status = "Scheduled"),
                Visit(clientName = "Grocer Supreme", address = "Houston, TX", date = todayStr, status = "Scheduled"),
                Visit(clientName = "Green Feast", address = "715 Henderson St, Houston, TX 77007", date = todayStr, status = "Scheduled")
            )
            for (v in visits) {
                dao.insertVisit(v)
            }

            // Seed default expenses
            val expenses = listOf(
                Expense(title = "Client Travel Allowance", amount = 120.50, category = "Travel", date = todayStr, status = "Approved"),
                Expense(title = "Team Client Dinner", amount = 340.00, category = "Meal", date = todayStr, status = "Approved"),
                Expense(title = "Office Print Supplies", amount = 45.20, category = "Office Supplies", date = todayStr, status = "Pending")
            )
            for (e in expenses) {
                dao.insertExpense(e)
            }

            // Seed default Employee
            dao.insertEmployee(
                Employee(
                    employeeId = "EMP101",
                    authCode = "1234",
                    name = "Amit Sharma",
                    createdAt = todayStr
                )
            )
        }
    }

    // Clients CRUD
    suspend fun addClient(client: Client): Long {
        return dao.insertClient(client)
    }

    suspend fun deleteClient(client: Client) {
        dao.deleteClient(client)
    }

    suspend fun updateClientSync(id: Int, synced: Boolean) {
        dao.updateClientSyncStatus(id, synced)
    }

    // Visits CRUD
    suspend fun scheduleVisit(visit: Visit): Long {
        return dao.insertVisit(visit)
    }

    suspend fun deleteVisit(visit: Visit) {
        dao.deleteVisit(visit)
    }

    suspend fun checkInVisit(id: Int, checkInTime: String, accompaniedBy: String) {
        dao.updateCheckIn(id, checkInTime, "Checked-in", accompaniedBy)
    }

    suspend fun checkOutVisit(id: Int, checkOutTime: String, notes: String, formResponses: String) {
        dao.updateCheckOut(id, checkOutTime, "Closed", notes, formResponses)
    }

    suspend fun updateVisitSync(id: Int, synced: Boolean) {
        dao.updateVisitSyncStatus(id, synced)
    }

    // Expenses CRUD
    suspend fun submitExpense(expense: Expense): Long {
        return dao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        dao.deleteExpense(expense)
    }

    suspend fun updateExpenseSync(id: Int, synced: Boolean) {
        dao.updateExpenseSyncStatus(id, synced)
    }

    // Attendance
    suspend fun checkInAttendance(workLocation: String, employeeId: String = "admin"): Long {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val dateStr = format.format(Date())
        val timeStr = timeFormat.format(Date())
        
        val record = AttendanceRecord(
            date = dateStr,
            checkInTime = timeStr,
            workLocation = workLocation,
            employeeId = employeeId
        )
        return dao.insertAttendanceRecord(record)
    }

    suspend fun checkOutAttendance(id: Int) {
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val timeStr = timeFormat.format(Date())
        dao.updateAttendanceCheckOut(id, timeStr)
    }

    // User Profile
    suspend fun updateProfile(p: UserProfile) {
        dao.insertUserProfile(p)
    }

    // Employee Credentials operations
    suspend fun addEmployee(employee: Employee) {
        dao.insertEmployee(employee)
    }

    suspend fun deleteEmployee(employee: Employee) {
        dao.deleteEmployee(employee)
    }

    suspend fun findEmployeeById(empId: String): Employee? {
        return dao.getEmployeeById(empId)
    }

    // Activity Log API Operations
    val allActivityLogs: Flow<List<ActivityLog>> = dao.getAllActivityLogs()

    suspend fun addActivityLog(employeeId: String, employeeName: String, actionType: String, details: String) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        dao.insertActivityLog(
            ActivityLog(
                timestamp = timestamp,
                employeeId = employeeId,
                employeeName = employeeName,
                actionType = actionType,
                details = details
            )
        )
    }

    suspend fun updateActivityLogSync(id: Int, synced: Boolean) {
        dao.updateActivityLogSyncStatus(id, synced)
    }

    suspend fun clearActivityLogs() {
        dao.clearAllActivityLogs()
    }
}
