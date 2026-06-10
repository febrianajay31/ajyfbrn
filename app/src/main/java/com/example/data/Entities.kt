package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val username: String,
    val passwordHash: String, // BCrypt or basic md5/hash
    val phone: String,
    val address: String,
    val enterDate: String,
    val status: String, // "Aktif" or "Nonaktif"
    val role: String // "Admin" or "Karyawan"
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val cuttingPrice: Double = 0.0,
    val jahitPrice: Double,
    val payetPrice: Double,
    val kemasPrice: Double,
    val resiPrice: Double
)

@Entity(tableName = "job_logs")
data class JobLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val userId: Int,
    val userName: String,
    val productId: Int,
    val productName: String,
    val jobType: String, // "Cutting", "Jahit", "Payet", "Kemas", "Resi"
    val quantity: Int,
    val price: Double,
    val total: Double,
    val color: String = "",
    val material: String = "",
    val fabricYards: Double = 0.0,
    val rejects: Int = 0,
    val assistantSewer: String = "",
    val rolls: Int = 0,
    val referenceQuantity: Int = 0,
    val disparityReason: String = "",
    val status: String = "Selesai"
)

@Entity(tableName = "assigned_jobs")
data class AssignedJob(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,             // YYYY-MM-DD
    val cuttingUserId: Int,
    val cuttingUserName: String,
    val sewerUserId: Int,
    val sewerUserName: String,
    val productId: Int,
    val productName: String,
    val color: String = "",
    val material: String = "",
    val fabricYards: Double = 0.0,
    val rolls: Int = 0,
    val assignedQuantity: Int,     // Quantity cut/assigned from Cutting
    val jahitQuantity: Int = 0,    // Quantity actually sewn/confirmed by Sewer (final)
    val status: String = "Pending",  // "Pending", "Selesai"
    val rejects: Int = 0,          // Rejects during sewing
    val notes: String = ""         // Any notes or mismatch reason
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val userId: Int,
    val userName: String,
    val description: String,
    val nominal: Double
)

@Entity(tableName = "leaves")
data class Leave(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateFrom: String,
    val dateTo: String,
    val userId: Int,
    val userName: String,
    val reason: String,
    val proofUri: String?, // Base64 image/URI
    val status: String // "Pending", "Disetujui", "Ditolak"
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val userId: Int,
    val userName: String,
    val activity: String
)
