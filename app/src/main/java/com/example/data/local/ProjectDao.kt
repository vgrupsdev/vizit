package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    // Clients
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun getAllClients(): Flow<List<Client>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: Client): Long

    @Delete
    suspend fun deleteClient(client: Client)

    @Query("UPDATE clients SET isSynced = :synced WHERE id = :id")
    suspend fun updateClientSyncStatus(id: Int, synced: Boolean)

    // Visits
    @Query("SELECT * FROM visits ORDER BY date DESC, id DESC")
    fun getAllVisits(): Flow<List<Visit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisit(visit: Visit): Long

    @Query("UPDATE visits SET checkInTime = :checkInTime, status = :status, accompanyingUsers = :accompaniedBy WHERE id = :id")
    suspend fun updateCheckIn(id: Int, checkInTime: String, status: String, accompaniedBy: String)

    @Query("UPDATE visits SET checkOutTime = :checkOutTime, status = :status, notes = :notes, formResponses = :formResponses WHERE id = :id")
    suspend fun updateCheckOut(id: Int, checkOutTime: String, status: String, notes: String, formResponses: String)

    @Delete
    suspend fun deleteVisit(visit: Visit)

    @Query("UPDATE visits SET isSynced = :synced WHERE id = :id")
    suspend fun updateVisitSyncStatus(id: Int, synced: Boolean)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("UPDATE expenses SET isSynced = :synced WHERE id = :id")
    suspend fun updateExpenseSyncStatus(id: Int, synced: Boolean)

    // Holidays
    @Query("SELECT * FROM holidays ORDER BY date ASC")
    fun getAllHolidays(): Flow<List<Holiday>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHoliday(holiday: Holiday)

    // Attendance
    @Query("SELECT * FROM attendance_records ORDER BY date DESC, id DESC")
    fun getAttendanceRecords(): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(record: AttendanceRecord): Long

    @Query("UPDATE attendance_records SET checkOutTime = :checkOutTime WHERE id = :id")
    suspend fun updateAttendanceCheckOut(id: Int, checkOutTime: String)

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)

    // Employees Credentials Management (Admin operations)
    @Query("SELECT * FROM employees ORDER BY employeeId ASC")
    fun getAllEmployees(): Flow<List<Employee>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee)

    @Delete
    suspend fun deleteEmployee(employee: Employee)

    @Query("SELECT * FROM employees WHERE employeeId = :empId LIMIT 1")
    suspend fun getEmployeeById(empId: String): Employee?

    // Activity Logs Operations
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC, id DESC")
    fun getAllActivityLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLog): Long

    @Query("UPDATE activity_logs SET isSynced = :synced WHERE id = :id")
    suspend fun updateActivityLogSyncStatus(id: Int, synced: Boolean)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAllActivityLogs()
}
