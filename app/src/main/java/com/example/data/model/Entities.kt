package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val address: String,
    val initials: String,
    val isSynced: Boolean = false
)

@Entity(tableName = "visits")
data class Visit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val address: String,
    val date: String,
    val checkInTime: String? = null,
    val checkOutTime: String? = null,
    val status: String = "Scheduled", // "Scheduled", "Checked-in", "Closed"
    val accompanyingUsers: String = "", // Comma-separated list
    val notes: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val feedbackFormId: String? = null,
    val formResponses: String = "", // JSON-like simple string of dynamic key-values
    val isSynced: Boolean = false,
    val employeeId: String = "admin"
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val status: String = "Pending", // "Pending", "Approved", "Rejected"
    val receiptImage: String? = null,
    val isSynced: Boolean = false,
    val employeeId: String = "admin"
)

@Entity(tableName = "holidays")
data class Holiday(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val date: String,
    val isOptional: Boolean = false
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val checkInTime: String,
    val checkOutTime: String? = null,
    val workLocation: String, // "Headquarters", "In transit", "Other"
    val isSynced: Boolean = false,
    val employeeId: String = "admin"
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String,
    val googleSheetsLink: String = "",
    val googleSheetsId: String = "",
    val isLinked: Boolean = false
)

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey val employeeId: String,
    val authCode: String,
    val name: String,
    val createdAt: String = ""
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: String,
    val employeeId: String,
    val employeeName: String,
    val actionType: String, // "LOGIN", "SUBMIT_VISIT", "SUBMIT_EXPENSE", "CHECK_IN", "CHECK_OUT"
    val details: String,
    val isSynced: Boolean = false
)


