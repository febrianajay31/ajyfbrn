package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.dao())
        
        // Ensure initial master data (admin and employees) is preloaded
        viewModelScope.launch {
            repository.checkAndSeedData()
        }
    }

    // --- SESSION STATE ---
    var currentUser by mutableStateOf<User?>(null)
        private set

    var loginError by mutableStateOf<String?>(null)
    var registerSuccess by mutableStateOf(false)
    var showToastMessage by mutableStateOf<String?>(null)
        private set

    // Dark/Light Mode state
    var isDarkMode by mutableStateOf(false)

    // --- OBSERVABLE LISTS ---
    val allUsers: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allJobLogs: StateFlow<List<JobLog>> = repository.allJobLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAssignedJobs: StateFlow<List<AssignedJob>> = repository.allAssignedJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLeaves: StateFlow<List<Leave>> = repository.allLeaves
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentAuditLogs: StateFlow<List<AuditLog>> = repository.recentAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- DYNAMIC EMPLOYEE-SPECIFIC STREAMS ---
    val employeeJobs: Flow<List<JobLog>> = flow {
        val user = currentUser
        if (user != null) {
            emitAll(repository.getJobLogsByUserId(user.id))
        } else {
            emit(emptyList())
        }
    }

    val employeeExpenses: Flow<List<Expense>> = flow {
        val user = currentUser
        if (user != null) {
            emitAll(repository.getExpensesByUserId(user.id))
        } else {
            emit(emptyList())
        }
    }

    val employeeLeaves: Flow<List<Leave>> = flow {
        val user = currentUser
        if (user != null) {
            emitAll(repository.getLeavesByUserId(user.id))
        } else {
            emit(emptyList())
        }
    }

    // --- ACTIONS ---

    fun showToast(message: String) {
        showToastMessage = message
    }

    fun dismissToast() {
        showToastMessage = null
    }

    fun login(usernameInput: String, passwordInput: String): Boolean {
        val sanitizedUsername = SecurityUtils.sanitizeInput(usernameInput)
        var success = false
        
        viewModelScope.launch {
            val user = repository.getUserByUsername(sanitizedUsername)
            if (user == null) {
                loginError = "Username tidak ditemukan!"
                showToast("Login gagal: Username salah!")
            } else if (user.status == "Nonaktif") {
                loginError = "Akun Anda telah dinonaktifkan oleh Admin!"
                showToast("Login gagal: Akun nonaktif!")
            } else {
                val passwordMatches = SecurityUtils.verifyPassword(passwordInput, user.passwordHash)
                if (passwordMatches) {
                    currentUser = user
                    loginError = null
                    success = true
                    repository.logActivity(user.id, user.name, "Berhasil masuk ke dalam sistem.")
                    showToast("Selamat datang kembali, ${user.name}!")
                } else {
                    loginError = "Password salah!"
                    showToast("Login gagal: Password salah!")
                }
            }
        }
        return success
    }

    fun registerEmployee(
        name: String,
        usernameInput: String,
        passwordInput: String,
        phone: String,
        address: String,
        role: String,
        onComplete: (Boolean, String) -> Unit
    ) {
        val sanitizedName = SecurityUtils.sanitizeInput(name)
        val sanitizedUsername = SecurityUtils.sanitizeInput(usernameInput)
        val sanitizedPhone = SecurityUtils.sanitizeInput(phone)
        val sanitizedAddress = SecurityUtils.sanitizeInput(address)

        if (sanitizedName.isEmpty() || sanitizedUsername.isEmpty() || passwordInput.isEmpty()) {
            onComplete(false, "Harap lengkapi semua bidang wajib!")
            return
        }

        if (!SecurityUtils.isValidPhone(sanitizedPhone)) {
            onComplete(false, "Nomor HP tidak valid!")
            return
        }

        viewModelScope.launch {
            val existing = repository.getUserByUsername(sanitizedUsername)
            if (existing != null) {
                onComplete(false, "Username telah digunakan!")
            } else {
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val newEmployee = User(
                    name = sanitizedName,
                    username = sanitizedUsername,
                    passwordHash = SecurityUtils.hashPassword(passwordInput),
                    phone = sanitizedPhone,
                    address = sanitizedAddress,
                    enterDate = today,
                    status = "Aktif",
                    role = role
                )
                val newId = repository.insertUser(newEmployee)
                repository.logActivity(newId.toInt(), sanitizedName, "Pendaftaran akun karyawan ($role) mandiri berhasil.")
                registerSuccess = true
                showToast("Pendaftaran karyawan berhasil!")
                onComplete(true, "Registrasi sukses!")
            }
        }
    }

    fun logout() {
        val user = currentUser
        if (user != null) {
            viewModelScope.launch {
                repository.logActivity(user.id, user.name, "Keluar dari sistem.")
            }
        }
        currentUser = null
        loginError = null
        registerSuccess = false
        showToast("Anda telah keluar.")
    }

    fun resetPasswordRequest(username: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val target = repository.getUserByUsername(username)
            if (target != null) {
                val targetId = target.id
                // For safety demo, we reset to 'karyawan123'
                val defaultNewPass = "karyawan123"
                val updated = target.copy(passwordHash = SecurityUtils.hashPassword(defaultNewPass))
                repository.updateUser(updated)
                repository.logActivity(
                    userId = targetId,
                    userName = target.name,
                    activity = "Password otomatis direset/diminta via fitur Lupa Password ke: 'karyawan123'"
                )
                showToast("Notifikasi: Password direset menjadi 'karyawan123'!")
                onComplete(true)
            } else {
                showToast("User tidak ditemukan!")
                onComplete(false)
            }
        }
    }

    // --- MASTER KARYAWAN (ADMIN) ---

    fun addNewUserByAdmin(
        name: String,
        usernameInput: String,
        passwordInput: String,
        phone: String,
        address: String,
        role: String
    ) {
        viewModelScope.launch {
            val hash = SecurityUtils.hashPassword(passwordInput)
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val tempUser = User(
                name = name,
                username = usernameInput,
                passwordHash = hash,
                phone = phone,
                address = address,
                enterDate = today,
                status = "Aktif",
                role = role
            )
            repository.insertUser(tempUser)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Menambahkan karyawan baru: $name ($role)")
            }
            showToast("Sukses menambahkan karyawan: $name!")
        }
    }

    fun updateUserByAdmin(user: User) {
        viewModelScope.launch {
            repository.updateUser(user)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Mengubah profil karyawan ID ${user.id}: ${user.name}")
            }
            showToast("Profil ${user.name} berhasil diperbarui!")
        }
    }

    fun toggleUserStatus(user: User) {
        viewModelScope.launch {
            val newStatus = if (user.status == "Aktif") "Nonaktif" else "Aktif"
            val updated = user.copy(status = newStatus)
            repository.updateUser(updated)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Mengubah status ${user.name} menjadi $newStatus")
            }
            showToast("Akun ${user.name} kini $newStatus")
        }
    }

    fun resetUserPasswordByAdmin(user: User, newPass: String) {
        viewModelScope.launch {
            val updated = user.copy(passwordHash = SecurityUtils.hashPassword(newPass))
            repository.updateUser(updated)
            repository.logActivity(user.id, user.name, "Kata sandi direset oleh Admin.")
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Mereset password untuk user ${user.name} secara manual.")
            }
            showToast("Notifikasi reset password: Sandi ${user.name} berhasil direset!")
        }
    }

    fun deleteUserByAdmin(user: User) {
        viewModelScope.launch {
            repository.deleteUser(user)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Menghapus karyawan: ${user.name}")
            }
            showToast("Karyawan ${user.name} berhasil dihapus!")
        }
    }

    // --- MASTER PRODUCT (ADMIN) ---

    fun addProduct(name: String, cutting: Double, jahit: Double, payet: Double, kemas: Double, resi: Double) {
        viewModelScope.launch {
            val prod = Product(
                name = name,
                cuttingPrice = cutting,
                jahitPrice = jahit,
                payetPrice = payet,
                kemasPrice = kemas,
                resiPrice = resi
            )
            repository.insertProduct(prod)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Menambahkan produk baru: $name")
            }
            showToast("Berhasil menambahkan produk baru!")
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Mengubah konfigurasi produk ${product.name}")
            }
            showToast("Produk ${product.name} berhasil diubah!")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Menghapus produk: ${product.name}")
            }
            showToast("Produk ${product.name} berhasil dihapus!")
        }
    }

    // --- JOB LOGGING (KARYAWAN) ---

    fun logJob(
        date: String,
        product: Product,
        jobType: String,
        qty: Int,
        color: String = "",
        material: String = "",
        fabricYards: Double = 0.0,
        rejects: Int = 0,
        assistantSewer: String = "",
        rolls: Int = 0,
        referenceQuantity: Int = 0,
        disparityReason: String = ""
    ) {
        viewModelScope.launch {
            val price = when (jobType) {
                "Cutting" -> product.cuttingPrice
                "Jahit" -> product.jahitPrice
                "Payet" -> product.payetPrice
                "Kemas" -> product.kemasPrice
                "Resi" -> product.resiPrice
                else -> 0.0
            }
            val total = price * qty
            val user = currentUser ?: return@launch

            val log = JobLog(
                date = date,
                userId = user.id,
                userName = user.name,
                productId = product.id,
                productName = product.name,
                jobType = jobType,
                quantity = qty,
                price = price,
                total = total,
                color = color,
                material = material,
                fabricYards = fabricYards,
                rejects = rejects,
                assistantSewer = assistantSewer,
                rolls = rolls,
                referenceQuantity = referenceQuantity,
                disparityReason = disparityReason,
                status = "Selesai"
            )
            repository.insertJobLog(log)
            repository.logActivity(user.id, user.name, "Input pekerjaan: $jobType hijab '${product.name}' qty $qty.")
            showToast("Notifikasi: Pekerjaan berhasil disimpan!")
        }
    }

    fun logCuttingAndAssignSewers(
        date: String,
        product: Product,
        totalQty: Int,
        color: String,
        material: String,
        fabricYards: Double,
        rolls: Int,
        rejects: Int,
        assignments: List<Pair<User, Int>> // List of Sewer and their assigned quantity helper
    ) {
        viewModelScope.launch {
            val user = currentUser ?: return@launch
            val price = product.cuttingPrice
            val total = price * totalQty

            // 1. Insert Cutting JobLog for the cutter's salary
            val cuttingLog = JobLog(
                date = date,
                userId = user.id,
                userName = user.name,
                productId = product.id,
                productName = product.name,
                jobType = "Cutting",
                quantity = totalQty,
                price = price,
                total = total,
                color = color,
                material = material,
                fabricYards = fabricYards,
                rolls = rolls,
                rejects = rejects,
                status = "Selesai"
            )
            repository.insertJobLog(cuttingLog)
            repository.logActivity(user.id, user.name, "Input Cutting hijab '${product.name}' qty $totalQty.")

            // 2. Insert AssignedJob logs for each assigned sewer
            assignments.forEach { (sewer, qtyInt) ->
                val assignedJob = AssignedJob(
                    date = date,
                    cuttingUserId = user.id,
                    cuttingUserName = user.name,
                    sewerUserId = sewer.id,
                    sewerUserName = sewer.name,
                    productId = product.id,
                    productName = product.name,
                    color = color,
                    material = material,
                    fabricYards = fabricYards,
                    rolls = rolls,
                    assignedQuantity = qtyInt,
                    status = "Pending"
                )
                repository.insertAssignedJob(assignedJob)
                repository.logActivity(user.id, user.name, "Mendistribusikan $qtyInt pcs jahit '${product.name}' ($color) ke penjahit ${sewer.name}.")
            }

            showToast("Sukses simpan data Cutting & otomatis dikirim ke penjahit!")
        }
    }

    fun confirmSewingJob(
        assignedJob: AssignedJob,
        verifiedQty: Int,
        rejectsCount: Int,
        notesText: String
    ) {
        viewModelScope.launch {
            val user = currentUser ?: return@launch
            
            // Get product to calculate price
            val product = repository.getProductById(assignedJob.productId)
            val price = product?.jahitPrice ?: 0.0
            val total = price * verifiedQty

            // 1. Insert Jahit Job Log for the sewer
            val jahitLog = JobLog(
                date = assignedJob.date,
                userId = user.id,
                userName = user.name,
                productId = assignedJob.productId,
                productName = assignedJob.productName,
                jobType = "Jahit",
                quantity = verifiedQty,
                price = price,
                total = total,
                color = assignedJob.color,
                material = assignedJob.material,
                fabricYards = assignedJob.fabricYards,
                rolls = assignedJob.rolls,
                rejects = rejectsCount,
                assistantSewer = "",
                referenceQuantity = assignedJob.assignedQuantity,
                disparityReason = if (verifiedQty != assignedJob.assignedQuantity) notesText else "",
                status = "Selesai"
            )
            repository.insertJobLog(jahitLog)

            // 2. Update the AssignedJob state
            val updatedJob = assignedJob.copy(
                status = "Selesai",
                jahitQuantity = verifiedQty,
                rejects = rejectsCount,
                notes = notesText
            )
            repository.updateAssignedJob(updatedJob)

            repository.logActivity(user.id, user.name, "Konfirmasi jahit '${assignedJob.productName}' qty $verifiedQty pcs (dari Cutting: ${assignedJob.assignedQuantity}).")
            showToast("Konfirmasi jahit sukses disimpan!")
        }
    }

    fun deleteJobLog(job: JobLog) {
        viewModelScope.launch {
            repository.deleteJobLog(job)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Menghapus laporan pekerjaan tanggal ${job.date} - ${job.jobType}")
            }
            showToast("Laporan pekerjaan dibatalkan!")
        }
    }

    // --- EXPENSES (BELANJA) ---

    fun logExpense(date: String, desc: String, value: Double) {
        viewModelScope.launch {
            val user = currentUser ?: return@launch
            val exp = Expense(
                date = date,
                userId = user.id,
                userName = user.name,
                description = desc,
                nominal = value
            )
            repository.insertExpense(exp)
            repository.logActivity(user.id, user.name, "Melaporkan pengeluaran belanja bahan: $desc senilai Rp$value")
            showToast("Input pengeluaran belanja berhasil dimasukkan!")
        }
    }

    fun deleteExpense(exp: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(exp)
            currentUser?.let {
                repository.logActivity(it.id, it.name, "Menghapus laporan pengeluaran Rp${exp.nominal}")
            }
            showToast("Laporan pengeluaran dihapus!")
        }
    }

    // --- LEAVES (CUTI) ---

    fun submitLeave(from: String, to: String, reason: String, base64Proof: String?) {
        viewModelScope.launch {
            val user = currentUser ?: return@launch
            val request = Leave(
                dateFrom = from,
                dateTo = to,
                userId = user.id,
                userName = user.name,
                reason = reason,
                proofUri = base64Proof,
                status = "Pending"
            )
            repository.insertLeave(request)
            repository.logActivity(user.id, user.name, "Mengajukan cuti dari $from s.d $to: $reason")
            showToast("Pengajuan cuti berhasil dikirim!")
        }
    }

    fun handleLeaveApproval(leave: Leave, approve: Boolean) {
        viewModelScope.launch {
            val status = if (approve) "Disetujui" else "Ditolak"
            val updated = leave.copy(status = status)
            repository.updateLeave(updated)
            
            currentUser?.let { admin ->
                repository.logActivity(admin.id, admin.name, "Mengubah status cuti Karyawan ${leave.userName} menjadi $status.")
            }
            repository.logActivity(
                userId = leave.userId,
                userName = leave.userName,
                activity = "Pengajuan cuti untuk tanggal ${leave.dateFrom} telah $status oleh Admin."
            )
            showToast("Notifikasi: Pengajuan cuti ${leave.userName} $status!")
        }
    }

    fun deleteLeaveRequest(leave: Leave) {
        viewModelScope.launch {
            repository.deleteLeave(leave)
            showToast("Pengajuan cuti berhasil dibatalkan!")
        }
    }
}
