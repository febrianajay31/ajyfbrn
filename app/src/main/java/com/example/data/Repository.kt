package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val dao: AppDao) {

    // --- USERS ---
    val allUsers: Flow<List<User>> = dao.getAllUsers()

    suspend fun getUserByUsername(username: String): User? = dao.getUserByUsername(username)
    suspend fun getUserById(id: Int): User? = dao.getUserById(id)
    suspend fun insertUser(user: User): Long = dao.insertUser(user)
    suspend fun updateUser(user: User) = dao.updateUser(user)
    suspend fun deleteUser(user: User) = dao.deleteUser(user)

    // --- PRODUCTS ---
    val allProducts: Flow<List<Product>> = dao.getAllProducts()

    suspend fun getProductById(id: Int): Product? = dao.getProductById(id)
    suspend fun insertProduct(product: Product): Long = dao.insertProduct(product)
    suspend fun updateProduct(product: Product) = dao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = dao.deleteProduct(product)

    // --- JOB LOGS ---
    val allJobLogs: Flow<List<JobLog>> = dao.getAllJobLogs()
    fun getJobLogsByUserId(userId: Int): Flow<List<JobLog>> = dao.getJobLogsByUserId(userId)
    suspend fun insertJobLog(jobLog: JobLog): Long = dao.insertJobLog(jobLog)
    suspend fun deleteJobLog(jobLog: JobLog) = dao.deleteJobLog(jobLog)

    // --- ASSIGNED JOBS ---
    val allAssignedJobs: Flow<List<AssignedJob>> = dao.getAllAssignedJobs()
    fun getAssignedJobsBySewerId(sewerUserId: Int): Flow<List<AssignedJob>> = dao.getAssignedJobsBySewerId(sewerUserId)
    suspend fun insertAssignedJob(assignedJob: AssignedJob): Long = dao.insertAssignedJob(assignedJob)
    suspend fun updateAssignedJob(assignedJob: AssignedJob) = dao.updateAssignedJob(assignedJob)
    suspend fun deleteAssignedJob(assignedJob: AssignedJob) = dao.deleteAssignedJob(assignedJob)

    // --- EXPENSES ---
    val allExpenses: Flow<List<Expense>> = dao.getAllExpenses()
    fun getExpensesByUserId(userId: Int): Flow<List<Expense>> = dao.getExpensesByUserId(userId)
    suspend fun insertExpense(expense: Expense): Long = dao.insertExpense(expense)
    suspend fun deleteExpense(expense: Expense) = dao.deleteExpense(expense)

    // --- LEAVES ---
    val allLeaves: Flow<List<Leave>> = dao.getAllLeaves()
    fun getLeavesByUserId(userId: Int): Flow<List<Leave>> = dao.getLeavesByUserId(userId)
    suspend fun insertLeave(leave: Leave): Long = dao.insertLeave(leave)
    suspend fun updateLeave(leave: Leave) = dao.updateLeave(leave)
    suspend fun deleteLeave(leave: Leave) = dao.deleteLeave(leave)

    // --- AUDIT LOGS ---
    val recentAuditLogs: Flow<List<AuditLog>> = dao.getRecentAuditLogs()
    suspend fun logActivity(userId: Int, userName: String, activity: String) {
        dao.insertAuditLog(AuditLog(userId = userId, userName = userName, activity = activity))
    }

    /**
     * Seed first-time installation data programmatically
     */
    suspend fun checkAndSeedData() {
        val users = allUsers.first()
        if (users.isEmpty()) {
            // Seed default admin and employees
            val adminId = dao.insertUser(
                User(
                    name = "Admin Utama",
                    username = "admin",
                    passwordHash = SecurityUtils.hashPassword("admin"),
                    phone = "08123456780",
                    address = "Bandung, Jawa Barat",
                    enterDate = "2026-01-01",
                    status = "Aktif",
                    role = "Admin"
                )
            )
            val emp1Id = dao.insertUser(
                User(
                    name = "Ani Rahmawati",
                    username = "ani",
                    passwordHash = SecurityUtils.hashPassword("ani"),
                    phone = "08123456781",
                    address = "Soreang, Bandung",
                    enterDate = "2026-02-15",
                    status = "Aktif",
                    role = "Karyawan"
                )
            )
            val emp2Id = dao.insertUser(
                User(
                    name = "Budi Hartono",
                    username = "budi",
                    passwordHash = SecurityUtils.hashPassword("budi"),
                    phone = "08123456782",
                    address = "Cicalengka, Bandung",
                    enterDate = "2026-03-10",
                    status = "Aktif",
                    role = "Karyawan"
                )
            )

            // Seed default products
            dao.insertProduct(
                Product(
                    name = "Hijab Pashmina Bella",
                    jahitPrice = 1000.0,
                    payetPrice = 2000.0,
                    kemasPrice = 500.0,
                    resiPrice = 300.0
                )
            )
            dao.insertProduct(
                Product(
                    name = "Hijab Bergo Maryam",
                    jahitPrice = 1200.0,
                    payetPrice = 2500.0,
                    kemasPrice = 600.0,
                    resiPrice = 400.0
                )
            )
            dao.insertProduct(
                Product(
                    name = "Hijab Scarf Voal",
                    jahitPrice = 1500.0,
                    payetPrice = 3000.0,
                    kemasPrice = 800.0,
                    resiPrice = 500.0
                )
            )

            // Seed some default logs so the UI doesn't look empty from the start
            dao.insertAuditLog(
                AuditLog(
                    userId = adminId.toInt(),
                    userName = "Admin Utama",
                    activity = "Inisialisasi sistem pertama kali dan memuat data master default."
                )
            )
            dao.insertJobLog(
                JobLog(
                    date = "2026-06-08",
                    userId = emp1Id.toInt(),
                    userName = "Ani Rahmawati",
                    productId = 1,
                    productName = "Hijab Pashmina Bella",
                    jobType = "Jahit",
                    quantity = 50,
                    price = 1000.0,
                    total = 50000.0
                )
            )
            dao.insertJobLog(
                JobLog(
                    date = "2026-06-08",
                    userId = emp1Id.toInt(),
                    userName = "Ani Rahmawati",
                    productId = 1,
                    productName = "Hijab Pashmina Bella",
                    jobType = "Payet",
                    quantity = 25,
                    price = 2000.0,
                    total = 50000.0
                )
            )
            dao.insertJobLog(
                JobLog(
                    date = "2026-06-09",
                    userId = emp2Id.toInt(),
                    userName = "Budi Hartono",
                    productId = 2,
                    productName = "Hijab Bergo Maryam",
                    jobType = "Jahit",
                    quantity = 80,
                    price = 1200.0,
                    total = 96000.0
                )
            )
            dao.insertExpense(
                Expense(
                    date = "2026-06-09",
                    userId = emp1Id.toInt(),
                    userName = "Ani Rahmawati",
                    description = "Membeli Benang Jahit & Jarum Pentul",
                    nominal = 15000.0
                )
            )
            dao.insertLeave(
                Leave(
                    dateFrom = "2026-06-11",
                    dateTo = "2026-06-12",
                    userId = emp1Id.toInt(),
                    userName = "Ani Rahmawati",
                    reason = "Ada keperluan acara keluarga besar di Tasikmalaya",
                    proofUri = null,
                    status = "Pending"
                )
            )
        }
    }
}
