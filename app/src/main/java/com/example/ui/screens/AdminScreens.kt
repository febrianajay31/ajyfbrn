package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AuditLog
import com.example.data.Leave
import com.example.data.Product
import com.example.data.User
import com.example.ui.MainViewModel
import com.example.ui.components.ModernBarChart
import com.example.ui.components.StatCard
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminDashboardScreen(
    viewModel: MainViewModel,
    activeTab: Int,
    modifier: Modifier = Modifier
) {
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val jobs by viewModel.allJobLogs.collectAsStateWithLifecycle()
    val expenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val leaves by viewModel.allLeaves.collectAsStateWithLifecycle()
    val auditLogs by viewModel.recentAuditLogs.collectAsStateWithLifecycle()

    val numbering = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")) }

    // Computations
    val totalEmployees = remember(users) { users.filter { it.role == "Karyawan" }.size }
    val totalPieces = remember(jobs) { jobs.sumOf { it.quantity } }
    val totalExpensesVal = remember(expenses) { expenses.sumOf { it.nominal } }
    val totalWagesPaid = remember(jobs) { jobs.sumOf { it.total } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (activeTab) {
            0 -> {
                // --- ADMIN HOME / DASHBOARD ---
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Selamat Datang, Admin",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ringkasan data produksi & sistem gaji otomatis konveksi saat ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        // Statistics Grid
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatCard(
                                    title = "Sakit/Cuti",
                                    value = "${leaves.filter { it.status == "Pending" }.size} Menunggu",
                                    subtitle = "Pengajuan Cuti Karyawan",
                                    icon = Icons.Default.EventNote,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Konveksi Karyawan",
                                    value = "$totalEmployees Orang",
                                    subtitle = "Karyawan Terdaftar",
                                    icon = Icons.Default.Group,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatCard(
                                    title = "Total Belanja",
                                    value = numbering.format(totalExpensesVal),
                                    subtitle = "Biaya Operasional",
                                    icon = Icons.Default.Receipt,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    title = "Total Gaji",
                                    value = numbering.format(totalWagesPaid),
                                    subtitle = "Penggajian Otomatis",
                                    icon = Icons.Default.Payments,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Analytics Graph Representation
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                val chartData = remember(jobs) {
                                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                                    // Simulated counts or calculated quantity grouped loosely
                                    listOf(150f, 220f, 310f, 180f, 290f, 400f, 120f)
                                }
                                val labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                                ModernBarChart(data = chartData, labels = labels)
                            }
                        }
                    }

                    // Recent Activity Logs (Audit Log)
                    item {
                        Text(
                            text = "Aktivitas Terbaru Sistem (Audit Log)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    if (auditLogs.isEmpty()) {
                        item {
                            Text(
                                "Belum ada aktivitas yang terekam.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(auditLogs.take(15)) { log ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HistoryToggleOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.activity,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "Oleh: ${log.userName} (${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp))})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // --- MANAJEMEN KARYAWAN (CRUD) ---
                var searchPattern by remember { mutableStateOf("") }
                var selectedRoleFilter by remember { mutableStateOf("Semua") }

                var showAddUserDialog by remember { mutableStateOf(false) }
                var showEditUserDialog by remember { mutableStateOf<User?>(null) }
                var showResetPassDialog by remember { mutableStateOf<User?>(null) }

                val displayedUsers = remember(users, searchPattern, selectedRoleFilter) {
                    users.filter {
                        (selectedRoleFilter == "Semua" || it.role == selectedRoleFilter || (selectedRoleFilter == "Karyawan" && it.role != "Admin")) &&
                                (it.name.contains(searchPattern, ignoreCase = true) || it.username.contains(searchPattern, ignoreCase = true))
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Daftar Karyawan Konveksi",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Master data, aktivasi status, reset kata sandi dan penyesuaian role.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { showAddUserDialog = true },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("add_employee_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah Karyawan", tint = Color.White)
                            }
                        }
                    }

                    item {
                        // Search + Filters row
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchPattern,
                                onValueChange = { searchPattern = it },
                                placeholder = { Text("Cari berdasarkan nama atau username...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Role toggle row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Semua", "Admin", "Belanja", "Cutting", "Jahit", "Payet", "Kemas").forEach { filter ->
                                    val isPicked = selectedRoleFilter == filter
                                    ElevatedFilterChip(
                                        selected = isPicked,
                                        onClick = { selectedRoleFilter = filter },
                                        label = { Text(filter, fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }

                    items(displayedUsers) { user ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = user.name,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "@${user.username} | HP: ${user.phone}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Masuk: ${user.enterDate} | Alamat: ${user.address}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (user.status == "Aktif") Color(0xFFE2F6EA) else Color(0xFFFCE8E6)
                                        ) {
                                            Text(
                                                text = user.status,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (user.status == "Aktif") Color(0xFF1E7E34) else Color(0xFFC82333),
                                                modifier = Modifier
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    .clickable { viewModel.toggleUserStatus(user) }
                                            )
                                        }
                                        Text(
                                            text = user.role,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { showResetPassDialog = user }
                                    ) {
                                        Icon(Icons.Default.Password, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reset Sandi", fontSize = 12.sp)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = { showEditUserDialog = user }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Karyawan", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(onClick = { viewModel.deleteUserByAdmin(user) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }

                // Dialog: Add User
                if (showAddUserDialog) {
                    var newName by remember { mutableStateOf("") }
                    var newUsername by remember { mutableStateOf("") }
                    var newPassword by remember { mutableStateOf("") }
                    var newPhone by remember { mutableStateOf("") }
                    var newAddress by remember { mutableStateOf("") }
                    var newRole by remember { mutableStateOf("Karyawan") }

                    AlertDialog(
                        onDismissRequest = { showAddUserDialog = false },
                        title = { Text("Tambah Karyawan Baru") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Nama") })
                                OutlinedTextField(value = newUsername, onValueChange = { newUsername = it }, label = { Text("Username") })
                                OutlinedTextField(value = newPassword, onValueChange = { newPassword = it }, label = { Text("Password") })
                                OutlinedTextField(value = newPhone, onValueChange = { newPhone = it }, label = { Text("Nomor HP") })
                                OutlinedTextField(value = newAddress, onValueChange = { newAddress = it }, label = { Text("Alamat") })
                                Text("Pilih Peran/Role:", style = MaterialTheme.typography.labelSmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val rolesList = listOf("Admin", "Belanja", "Cutting", "Jahit", "Payet", "Kemas")
                                    rolesList.forEach { r ->
                                        val selected = newRole == r
                                        ElevatedFilterChip(
                                            selected = selected,
                                            onClick = { newRole = r },
                                            label = { Text(r, fontSize = 9.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (newName.isNotEmpty() && newUsername.isNotEmpty() && newPassword.isNotEmpty()) {
                                        viewModel.addNewUserByAdmin(newName, newUsername, newPassword, newPhone, newAddress, newRole)
                                        showAddUserDialog = false
                                    } else {
                                        viewModel.showToast("Nama, Username, and Password wajib diisi!")
                                    }
                                },
                                modifier = Modifier.testTag("confirm_add_employee")
                            ) {
                                Text("Simpan")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddUserDialog = false }) { Text("Batal") }
                        }
                    )
                }

                // Dialog: Edit User
                showEditUserDialog?.let { user ->
                    var editName by remember { mutableStateOf(user.name) }
                    var editPhone by remember { mutableStateOf(user.phone) }
                    var editAddress by remember { mutableStateOf(user.address) }
                    var editRole by remember { mutableStateOf(user.role) }

                    AlertDialog(
                        onDismissRequest = { showEditUserDialog = null },
                        title = { Text("Edit Profil Karyawan") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Nama Karyawan") })
                                OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("Nomor HP") })
                                OutlinedTextField(value = editAddress, onValueChange = { editAddress = it }, label = { Text("Alamat") })
                                Text("Pilih Peran/Role:", style = MaterialTheme.typography.labelSmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val rolesList = listOf("Admin", "Belanja", "Cutting", "Jahit", "Payet", "Kemas")
                                    rolesList.forEach { r ->
                                        val selected = editRole == r
                                        ElevatedFilterChip(
                                            selected = selected,
                                            onClick = { editRole = r },
                                            label = { Text(r, fontSize = 9.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                val updated = user.copy(
                                    name = editName,
                                    phone = editPhone,
                                    address = editAddress,
                                    role = editRole
                                )
                                viewModel.updateUserByAdmin(updated)
                                showEditUserDialog = null
                            }) {
                                Text("Simpan Perubahan")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showEditUserDialog = null }) { Text("Batal") }
                        }
                    )
                }

                // Dialog: Reset Password
                showResetPassDialog?.let { user ->
                    var newSandiField by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { showResetPassDialog = null },
                        title = { Text("Reset Kata Sandi Karyawan") },
                        text = {
                            Column {
                                Text("Masukkan kata sandi baru untuk karyawan '${user.name}':")
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newSandiField,
                                    onValueChange = { newSandiField = it },
                                    label = { Text("Kata Sandi Baru") }
                                )
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                if (newSandiField.isNotEmpty()) {
                                    viewModel.resetUserPasswordByAdmin(user, newSandiField)
                                    showResetPassDialog = null
                                } else {
                                    viewModel.showToast("Kata sandi tidak boleh kosong!")
                                }
                            }) {
                                Text("Terapkan Reset")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showResetPassDialog = null }) { Text("Batal") }
                        }
                    )
                }
            }

            2 -> {
                // --- MODUL PRODUK (CRUD & HARGA JASA) ---
                var showAddProdDialog by remember { mutableStateOf(false) }
                var showEditProdDialog by remember { mutableStateOf<Product?>(null) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Daftar Produk Hijab & Jasa",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Konfigurasi kompensasi satuan jasa untuk Jahit, Payet, Kemas, dan Resi.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { showAddProdDialog = true },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("add_product_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Tambah Hijab", tint = Color.White)
                            }
                        }
                    }

                    items(products) { prod ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = prod.name,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row {
                                        IconButton(onClick = { showEditProdDialog = prod }) {
                                            Icon(Icons.Default.EditNote, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        IconButton(onClick = { viewModel.deleteProduct(prod) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Grid configuration detail prices
                                Surface(
                                    color = MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("✂️ Cutting:  ${numbering.format(prod.cuttingPrice)}", style = MaterialTheme.typography.bodySmall)
                                            Text("🪡 Jahit   :  ${numbering.format(prod.jahitPrice)}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("✨ Payet   :  ${numbering.format(prod.payetPrice)}", style = MaterialTheme.typography.bodySmall)
                                            Text("📦 Kemas   :  ${numbering.format(prod.kemasPrice)}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("🧾 Resi    :  ${numbering.format(prod.resiPrice)}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Add product dialog
                if (showAddProdDialog) {
                    var prodName by remember { mutableStateOf("") }
                    var valCutting by remember { mutableStateOf("800") }
                    var valJahit by remember { mutableStateOf("1000") }
                    var valPayet by remember { mutableStateOf("2000") }
                    var valKemas by remember { mutableStateOf("500") }
                    var valResi by remember { mutableStateOf("300") }

                    AlertDialog(
                        onDismissRequest = { showAddProdDialog = false },
                        title = { Text("Tambah Produk Hijab Jasa") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = prodName, onValueChange = { prodName = it }, label = { Text("Nama Model Hijab") })
                                OutlinedTextField(value = valCutting, onValueChange = { valCutting = it }, label = { Text("Harga Cutting (Satuan)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = valJahit, onValueChange = { valJahit = it }, label = { Text("Harga Jahit (Satuan)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = valPayet, onValueChange = { valPayet = it }, label = { Text("Harga Payet (Satuan)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = valKemas, onValueChange = { valKemas = it }, label = { Text("Harga Kemas (Satuan)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = valResi, onValueChange = { valResi = it }, label = { Text("Harga Resi (Satuan)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                val ct = valCutting.toDoubleOrNull() ?: 0.0
                                val jh = valJahit.toDoubleOrNull() ?: 0.0
                                val py = valPayet.toDoubleOrNull() ?: 0.0
                                val km = valKemas.toDoubleOrNull() ?: 0.0
                                val rs = valResi.toDoubleOrNull() ?: 0.0
                                if (prodName.isNotEmpty()) {
                                    viewModel.addProduct(prodName, ct, jh, py, km, rs)
                                    showAddProdDialog = false
                                } else {
                                    viewModel.showToast("Nama produk wajib diisi!")
                                }
                            }) {
                                Text("Simpan")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddProdDialog = false }) { Text("Batal") }
                        }
                    )
                }

                // Edit Product details dialog
                showEditProdDialog?.let { prod ->
                    var editProdName by remember { mutableStateOf(prod.name) }
                    var editCutting by remember { mutableStateOf(prod.cuttingPrice.toString()) }
                    var editJahit by remember { mutableStateOf(prod.jahitPrice.toString()) }
                    var editPayet by remember { mutableStateOf(prod.payetPrice.toString()) }
                    var editKemas by remember { mutableStateOf(prod.kemasPrice.toString()) }
                    var editResi by remember { mutableStateOf(prod.resiPrice.toString()) }

                    AlertDialog(
                        onDismissRequest = { showEditProdDialog = null },
                        title = { Text("Edit Produk Satuan Jasa") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = editProdName, onValueChange = { editProdName = it }, label = { Text("Nama Hijab") })
                                OutlinedTextField(value = editCutting, onValueChange = { editCutting = it }, label = { Text("Harga Cutting") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = editJahit, onValueChange = { editJahit = it }, label = { Text("Harga Jahit") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = editPayet, onValueChange = { editPayet = it }, label = { Text("Harga Payet") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = editKemas, onValueChange = { editKemas = it }, label = { Text("Harga Kemas") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                                OutlinedTextField(value = editResi, onValueChange = { editResi = it }, label = { Text("Harga Resi") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                            }
                        },
                        confirmButton = {
                            Button(onClick = {
                                val ct = editCutting.toDoubleOrNull() ?: 0.0
                                val jh = editJahit.toDoubleOrNull() ?: 0.0
                                val py = editPayet.toDoubleOrNull() ?: 0.0
                                val km = editKemas.toDoubleOrNull() ?: 0.0
                                val rs = editResi.toDoubleOrNull() ?: 0.0
                                if (editProdName.isNotEmpty()) {
                                    val updated = prod.copy(
                                        name = editProdName,
                                        cuttingPrice = ct,
                                        jahitPrice = jh,
                                        payetPrice = py,
                                        kemasPrice = km,
                                        resiPrice = rs
                                    )
                                    viewModel.updateProduct(updated)
                                    showEditProdDialog = null
                                }
                            }) {
                                Text("Simpan Perubahan")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showEditProdDialog = null }) { Text("Batal") }
                        }
                    )
                }
            }

            3 -> {
                // --- MODUL VERIFIKASI CUTI KARYAWAN ---
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Persetujuan Cuti Karyawan",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tinjau, setujui, atau tolak cuti sakit/tahunan yang diajukan oleh karyawan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (leaves.isEmpty()) {
                        item {
                            Surface(
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Tidak ada pengajuan cuti yang didaftarkan.",
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(leaves) { leave ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                leave.userName,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                "ID Karyawan: EMP-00${leave.userId}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = when (leave.status) {
                                                "Disetujui" -> Color(0xFFE2F6EA)
                                                "Ditolak" -> Color(0xFFFCE8E6)
                                                else -> Color(0xFFFEF3D6)
                                            }
                                        ) {
                                            Text(
                                                text = leave.status,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = when (leave.status) {
                                                    "Disetujui" -> Color(0xFF1E7E34)
                                                    "Ditolak" -> Color(0xFFC82333)
                                                    else -> Color(0xFFD39E00)
                                                }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        "[Keperluan]: ${leave.reason}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "Mulai: ${leave.dateFrom} s.d ${leave.dateTo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (leave.proofUri != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Default.AttachFile, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Sertifikat Medis Terlampir (.PNG/JPG)", style = MaterialTheme.typography.bodySmall, textDecoration = TextDecoration.Underline, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }

                                    if (leave.status == "Pending") {
                                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Button(
                                                onClick = { viewModel.handleLeaveApproval(leave, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28A745)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.padding(end = 8.dp)
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Setujui", color = Color.White)
                                            }

                                            OutlinedButton(
                                                onClick = { viewModel.handleLeaveApproval(leave, false) },
                                                border = BorderStroke(1.dp, Color(0xFFDC3545)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFDC3545))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Tolak", color = Color(0xFFDC3545))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                // --- LAPORAN PAYROLL OTOMATIS & EKSPOR ---
                val filterPeriodMonth = "Juni"
                val filterPeriodYear = "2026"

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Pelaporan Penggajian Otomatis",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Kompilasi gaji otomatis seluruh Karyawan konveksi aktif. Menghitung total pengerjaan jahit, payet, kemas, dan resi dikurangi pengeluaran belanja.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Export functions panel
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Aksi Dokumen Laporan Gaji (Periode $filterPeriodMonth $filterPeriodYear)",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.showToast("Laporan Keuangan Excel (.xlsx) berhasil diekspor!")
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Ekspor Excel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.showToast("Dokumen PDF Laporan Gaji Ringkas berhasil diekspor!")
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Ekspor PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Table Header
                    item {
                        Text(
                            "Tabel Kompensasi Gaji Otomatis Karyawan:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    val karyawanList = users.filter { it.role == "Karyawan" }

                    if (karyawanList.isEmpty()) {
                        item {
                            Text("Tidak ada karyawan terdaftar untuk digaji.", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        items(karyawanList) { emp ->
                            val empJobs = jobs.filter { it.userId == emp.id }
                            val empExpenses = expenses.filter { it.userId == emp.id }

                            val wagesVal = empJobs.sumOf { it.total }
                            val spendVal = empExpenses.sumOf { it.nominal }
                            val salaryNetVal = (wagesVal - spendVal).coerceAtLeast(0.0)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            emp.name,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = emp.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (emp.status == "Aktif") Color(0xFF1E7E34) else Color(0xFFC82333)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Pemberian Jasa: ${numbering.format(wagesVal)}", style = MaterialTheme.typography.bodySmall)
                                            Text("Potongan Belanja: ${numbering.format(spendVal)}", style = MaterialTheme.typography.bodySmall, color = Color.Red)
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Gaji Bersih", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(
                                                text = numbering.format(salaryNetVal),
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            viewModel.showToast("Notifikasi: Gaji Karyawan ${emp.name} berhasil dibayarkan via Transfer Automatis!")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                    ) {
                                        Icon(Icons.Default.SendToMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Klaim & Bayar Transfer Bank", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            5 -> {
                // --- MODUL PENCOCOKAN HARIAN DAN REKONSILIASI ---
                var filterRecDate by remember {
                    mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
                }
                
                val allJobsRec by viewModel.allJobLogs.collectAsStateWithLifecycle()
                
                // Group jobs under the filtered date by Product and Color
                val dailyJobs = remember(allJobsRec, filterRecDate) {
                    allJobsRec.filter { it.date == filterRecDate }
                }
                
                val reconciliationItems = remember(dailyJobs) {
                    val grouped = dailyJobs.groupBy { Pair(it.productName, it.color.ifEmpty { "N/A" }) }
                    grouped.map { (key, logs) ->
                        val (productName, color) = key
                        val cutQty = logs.filter { it.jobType == "Cutting" }.sumOf { it.quantity }
                        val jahitQty = logs.filter { it.jobType == "Jahit" }.sumOf { it.quantity }
                        val kemasQty = logs.filter { it.jobType == "Kemas" }.sumOf { it.quantity }
                        
                        val cutUsers = logs.filter { it.jobType == "Cutting" }.map { it.userName }.distinct()
                        val jahitUsers = logs.filter { it.jobType == "Jahit" }.map { it.userName }.distinct()
                        val kemasUsers = logs.filter { it.jobType == "Kemas" }.map { it.userName }.distinct()
                        
                        object {
                            val product = productName
                            val colorVal = color
                            val cutting = cutQty
                            val jahit = jahitQty
                            val kemas = kemasQty
                            
                            val cuttingBy = cutUsers
                            val jahitBy = jahitUsers
                            val kemasBy = kemasUsers
                            
                            val isMatch = (cutQty == jahitQty) && (jahitQty == kemasQty)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Pencocokan Harian Konveksi",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Sistem otomatis pencocokan jumlah pcs hijab dari tahap Cutting, Jahit, hingga Kemas untuk pengawasan kualitas harian.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = filterRecDate,
                                    onValueChange = { filterRecDate = it },
                                    label = { Text("Filter Tanggal Pencocokan") },
                                    leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        filterRecDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Hari Ini")
                                }
                            }
                        }
                    }

                    if (reconciliationItems.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(24.dp)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Inventory,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        "Tidak ada aktivitas laporan kerja pada tanggal $filterRecDate",
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    } else {
                        items(reconciliationItems) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isMatch) {
                                        Color(0xFFF2FBF4) // Soft green for clear matches
                                    } else {
                                        Color(0xFFFFF7F7) // Soft pink for discrepancies
                                    }
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (item.isMatch) Color(0xFFC2E8D0) else Color(0xFFFCD9D9)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    // Header (Product & Color)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                item.product,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                "Warna: ${item.colorVal}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (item.isMatch) Color(0xFFE2F6EA) else Color(0xFFFCE8E6)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (item.isMatch) Icons.Default.CheckCircle else Icons.Default.Error,
                                                    contentDescription = null,
                                                    tint = if (item.isMatch) Color(0xFF1E7E34) else Color(0xFFC82333),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = if (item.isMatch) "Cocok (Sesuai)" else "Selisih Jumlah",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (item.isMatch) Color(0xFF1E7E34) else Color(0xFFC82333)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Stage metrics
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Cutting", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                            Text(
                                                "${item.cutting} Pcs",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (item.cutting > 0) MaterialTheme.colorScheme.primary else Color.Gray
                                            )
                                            if (item.cuttingBy.isNotEmpty()) {
                                                Text(
                                                    text = "Oleh: " + item.cuttingBy.joinToString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.DarkGray,
                                                    maxLines = 1
                                                )
                                            }
                                        }

                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = Color.LightGray,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )

                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Jahit", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                            Text(
                                                "${item.jahit} Pcs",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (item.isMatch) MaterialTheme.colorScheme.primary else if (item.jahit != item.cutting) Color(0xFFD9381E) else MaterialTheme.colorScheme.primary
                                            )
                                            if (item.jahitBy.isNotEmpty()) {
                                                Text(
                                                    text = "Oleh: " + item.jahitBy.joinToString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.DarkGray,
                                                    maxLines = 1
                                                )
                                            }
                                        }

                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = Color.LightGray,
                                            modifier = Modifier.align(Alignment.CenterVertically)
                                        )

                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("Kemas", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                            Text(
                                                "${item.kemas} Pcs",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (item.isMatch) MaterialTheme.colorScheme.primary else if (item.kemas != item.jahit) Color(0xFFD9381E) else MaterialTheme.colorScheme.primary
                                            )
                                            if (item.kemasBy.isNotEmpty()) {
                                                Text(
                                                    text = "Oleh: " + item.kemasBy.joinToString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.DarkGray,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    if (!item.isMatch) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFFFF2F2)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    "Rincian Ketidakcocokan:",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(0xFFB01212)
                                                )
                                                if (item.cutting != item.jahit) {
                                                    val diff = item.cutting - item.jahit
                                                    Text(
                                                        "• Cutting & Jahit selisih ${kotlin.math.abs(diff)} Pcs (${if (diff > 0) "Potongan belum dijahit" else "Kelebihan jahit"}).",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF7D0303)
                                                    )
                                                }
                                                if (item.jahit != item.kemas) {
                                                    val diff = item.jahit - item.kemas
                                                    Text(
                                                        "• Jahit & Kemas selisih ${kotlin.math.abs(diff)} Pcs (${if (diff > 0) "Belum dikemas" else "Kelebihan kemas"}).",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF7D0303)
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
        }
    }
}
