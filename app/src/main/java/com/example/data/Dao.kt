package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- USERS ---
    @Query("SELECT * FROM users ORDER BY id ASC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    // --- PRODUCTS ---
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): Product?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    // --- JOB LOGS ---
    @Query("SELECT * FROM job_logs ORDER BY date DESC, id DESC")
    fun getAllJobLogs(): Flow<List<JobLog>>

    @Query("SELECT * FROM job_logs WHERE userId = :userId ORDER BY date DESC, id DESC")
    fun getJobLogsByUserId(userId: Int): Flow<List<JobLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobLog(jobLog: JobLog): Long

    @Delete
    suspend fun deleteJobLog(jobLog: JobLog)

    // --- ASSIGNED JOBS ---
    @Query("SELECT * FROM assigned_jobs ORDER BY date DESC, id DESC")
    fun getAllAssignedJobs(): Flow<List<AssignedJob>>

    @Query("SELECT * FROM assigned_jobs WHERE sewerUserId = :sewerUserId ORDER BY date DESC, id DESC")
    fun getAssignedJobsBySewerId(sewerUserId: Int): Flow<List<AssignedJob>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignedJob(assignedJob: AssignedJob): Long

    @Update
    suspend fun updateAssignedJob(assignedJob: AssignedJob)

    @Delete
    suspend fun deleteAssignedJob(assignedJob: AssignedJob)

    // --- EXPENSES ---
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY date DESC, id DESC")
    fun getExpensesByUserId(userId: Int): Flow<List<Expense>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense): Long

    @Delete
    suspend fun deleteExpense(expense: Expense)

    // --- LEAVES ---
    @Query("SELECT * FROM leaves ORDER BY dateFrom DESC, id DESC")
    fun getAllLeaves(): Flow<List<Leave>>

    @Query("SELECT * FROM leaves WHERE userId = :userId ORDER BY dateFrom DESC, id DESC")
    fun getLeavesByUserId(userId: Int): Flow<List<Leave>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeave(leave: Leave): Long

    @Update
    suspend fun updateLeave(leave: Leave)

    @Delete
    suspend fun deleteLeave(leave: Leave)

    // --- AUDIT LOGS ---
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT 200")
    fun getRecentAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog)
}
