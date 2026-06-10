package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.JobLog
import com.example.data.Leave
import com.example.data.Product
import com.example.data.User
import com.example.data.AssignedJob
import com.example.ui.MainViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EmployeeDashboard(
    viewModel: MainViewModel,
    activeTab: Int,
    modifier: Modifier = Modifier
) {
    val currentEmployee = viewModel.currentUser ?: return
    val allJobs by viewModel.allJobLogs.collectAsStateWithLifecycle()
    val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val allLeaves by viewModel.allLeaves.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()

    // Filter data for this specific employee
    val myJobs = remember(allJobs, currentEmployee) {
        allJobs.filter { it.userId == currentEmployee.id }
    }
    val myExpenses = remember(allExpenses, currentEmployee) {
        allExpenses.filter { it.userId == currentEmployee.id }
    }
    val myLeaves = remember(allLeaves, currentEmployee) {
        allLeaves.filter { it.userId == currentEmployee.id }
    }

    // Calculations
    val totalEarnings = remember(myJobs) { myJobs.sumOf { it.total } }
    val totalExpense = remember(myExpenses) { myExpenses.sumOf { it.nominal } }
    val totalPieces = remember(myJobs) { myJobs.sumOf { it.quantity } }
    val netSalary = (totalEarnings - totalExpense).coerceAtLeast(0.0)

    val numbering = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (activeTab) {
            0 -> {
                // --- HOME / DASHBOARD ---
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        // Greeting Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Assalamu'alaikum Karyawan,",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = currentEmployee.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Mulai laporkan hasil jahit, payet, kemas atau resi Anda hari ini dengan jujur dan otomatis.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Salary Cards
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(
                                                MaterialTheme.colorScheme.secondaryContainer,
                                                RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Payments,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            "Estimasi Gaji Bersih",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            numbering.format(netSalary),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "Berdasarkan pekerjaan - belanja",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Total Pcs Hijab", style = MaterialTheme.typography.bodySmall)
                                        Text("$totalPieces Pcs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Card(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Belanja Ditanggung", style = MaterialTheme.typography.bodySmall)
                                        Text(numbering.format(totalExpense), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Laporan Pekerjaan Terakhir Anda",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (myJobs.isEmpty()) {
                        item {
                            Surface(
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Belum melaporkan pekerjaan hari ini.",
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(myJobs.take(15)) { job ->
                            JobItemCard(job = job, onDelete = { viewModel.deleteJobLog(job) })
                        }
                    }
                }
            }

            1 -> {
                // --- INPUT LAPORAN PEKERJAAN ---
                val currentRole = currentEmployee.role
                val allUsersList by viewModel.allUsers.collectAsStateWithLifecycle()
                val allJobsRec by viewModel.allJobLogs.collectAsStateWithLifecycle()
                val allAssignedJobs by viewModel.allAssignedJobs.collectAsStateWithLifecycle()

                var inputDate by remember {
                    mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
                }
                val numbering = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")) }

                when (currentRole) {
                    "Cutting" -> {
                        // --- FLOW CUTTING OPERATOR ---
                        var fabricName by remember { mutableStateOf("") }
                        var colorName by remember { mutableStateOf("") }
                        var rollsText by remember { mutableStateOf("1") }
                        var yardsText by remember { mutableStateOf("40.0") }
                        var rejectsText by remember { mutableStateOf("0") }

                        // State for adding multiple models
                        var cutModels by remember { mutableStateOf(listOf<Pair<Product, Int>>()) }
                        var selectedProductToCut by remember { mutableStateOf<Product?>(null) }
                        var modelQtyText by remember { mutableStateOf("50") }
                        var expandedCutProdDropdown by remember { mutableStateOf(false) }

                        // State for assigning to sewers
                        val activeSewers = remember(allUsersList) {
                            allUsersList.filter { it.role == "Jahit" && it.status == "Aktif" }
                        }
                        var checkedSewers by remember { mutableStateOf(setOf<Int>()) }
                        var sewerProductQtys by remember { mutableStateOf(mapOf<Int, Map<Int, String>>()) }

                        LaunchedEffect(products) {
                            if (products.isNotEmpty() && selectedProductToCut == null) {
                                selectedProductToCut = products.first()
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
                                    text = "Laporan Pekerjaan Cutting",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Sebagai operator Cutting, laporkan detail kain roll & yard, pilih beberapa produk hijab hasil cutting, dan tugaskan langsung ke penjahit aktif.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("1. Detail Kain & Bahan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        
                                        OutlinedTextField(
                                            value = inputDate,
                                            onValueChange = { inputDate = it },
                                            label = { Text("Tanggal Potong") },
                                            leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = fabricName,
                                            onValueChange = { fabricName = it },
                                            label = { Text("Kain Apa (Jenis)") },
                                            placeholder = { Text("Contoh: Bella, Voal, Ceruty") },
                                            leadingIcon = { Icon(Icons.Default.Texture, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = colorName,
                                            onValueChange = { colorName = it },
                                            label = { Text("Warna Kain / Hijab") },
                                            placeholder = { Text("Contoh: Dusty Pink, Olive, Navy") },
                                            leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = rollsText,
                                                onValueChange = { rollsText = it },
                                                label = { Text("Berapa Roll") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = yardsText,
                                                onValueChange = { yardsText = it },
                                                label = { Text("Berapa Yard") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        OutlinedTextField(
                                            value = rejectsText,
                                            onValueChange = { rejectsText = it },
                                            label = { Text("Jumlah Rijek Potongan (Pcs)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            leadingIcon = { Icon(Icons.Default.Cancel, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("2. Model Hijab Hasil Cutting", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        Text("Pilih satu atau beberapa model yang dihasilkan dari cutting kain ini:", style = MaterialTheme.typography.bodySmall)

                                        // Product select box
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = selectedProductToCut?.name ?: "Pilih Produk Hijab...",
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Pilih Hijab") },
                                                leadingIcon = { Icon(Icons.Default.DryCleaning, contentDescription = null) },
                                                trailingIcon = {
                                                    IconButton(onClick = { expandedCutProdDropdown = true }) {
                                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { expandedCutProdDropdown = true }
                                            )

                                            DropdownMenu(
                                                expanded = expandedCutProdDropdown,
                                                onDismissRequest = { expandedCutProdDropdown = false },
                                                modifier = Modifier.fillMaxWidth(0.9f)
                                            ) {
                                                products.forEach { prod ->
                                                    DropdownMenuItem(
                                                        text = { Text(prod.name) },
                                                        onClick = {
                                                            selectedProductToCut = prod
                                                            expandedCutProdDropdown = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = modelQtyText,
                                                onValueChange = { modelQtyText = it },
                                                label = { Text("Jadi Berapa Pcs (Hasil)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.weight(1f)
                                            )
                                            
                                            Button(
                                                onClick = {
                                                    val prod = selectedProductToCut
                                                    val qty = modelQtyText.toIntOrNull() ?: 0
                                                    if (prod != null && qty > 0) {
                                                        if (cutModels.any { it.first.id == prod.id }) {
                                                            viewModel.showToast("${prod.name} sudah ditambahkan!")
                                                        } else {
                                                            cutModels = cutModels + Pair(prod, qty)
                                                            viewModel.showToast("Berhasil menambah model hijab!")
                                                        }
                                                    } else {
                                                        viewModel.showToast("Pilih hijab & jumlah pcs dulu!")
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.height(56.dp)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Tambah")
                                            }
                                        }

                                        if (cutModels.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Daftar Model yang Dipotong:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                            cutModels.forEach { (prod, qty) ->
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(1.dp, Color.LightGray),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column {
                                                            Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                            Text("Jumlah: $qty Pcs — Tarif: ${numbering.format(prod.cuttingPrice)}/pcs", style = MaterialTheme.typography.labelSmall)
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                cutModels = cutModels.filter { it.first.id != prod.id }
                                                            }
                                                        ) {
                                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("3. Pilih Penjahit & Bagi Tugas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        Text("Pilih penjahit yang aktif untuk otomatis mengirim jatah pengerjaan ini langsung ke dashboard mereka:", style = MaterialTheme.typography.bodySmall)

                                        if (activeSewers.isEmpty()) {
                                            Text("Tidak ada penjahit yang aktif saat ini.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, textAlign = TextAlign.Center)
                                        } else {
                                            activeSewers.forEach { sewer ->
                                                val isChecked = checkedSewers.contains(sewer.id)
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    colors = CardDefaults.cardColors(containerColor = if (isChecked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface),
                                                    border = BorderStroke(1.dp, if (isChecked) MaterialTheme.colorScheme.primary else Color.LightGray),
                                                    shape = RoundedCornerShape(12.dp),
                                                    onClick = {
                                                        if (isChecked) {
                                                            checkedSewers = checkedSewers - sewer.id
                                                        } else {
                                                            checkedSewers = checkedSewers + sewer.id
                                                        }
                                                    }
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Checkbox(
                                                                checked = isChecked,
                                                                onCheckedChange = { checked ->
                                                                    if (checked == true) {
                                                                        checkedSewers = checkedSewers + sewer.id
                                                                    } else {
                                                                        checkedSewers = checkedSewers - sewer.id
                                                                    }
                                                                }
                                                            )
                                                            Column {
                                                                Text(sewer.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                                Text("Divisi Jahit", fontSize = 11.sp, color = Color.Gray)
                                                            }
                                                        }

                                                        if (isChecked && cutModels.isNotEmpty()) {
                                                            Spacer(modifier = Modifier.height(8.dp))
                                                            Text("Pcs Jahit untuk ${sewer.name}:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                                            cutModels.forEach { (prod, totalQtyPcs) ->
                                                                val currentMap = sewerProductQtys[sewer.id] ?: emptyMap()
                                                                val qtyVal = currentMap[prod.id] ?: ""

                                                                Row(
                                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                                ) {
                                                                    Text(prod.name, modifier = Modifier.weight(1.5f), fontSize = 12.sp)
                                                                    OutlinedTextField(
                                                                        value = qtyVal,
                                                                        onValueChange = { newVal ->
                                                                            val updatedSewerMap = currentMap.toMutableMap()
                                                                            updatedSewerMap[prod.id] = newVal
                                                                            sewerProductQtys = sewerProductQtys.toMutableMap().apply {
                                                                                put(sewer.id, updatedSewerMap)
                                                                            }
                                                                        },
                                                                        placeholder = { Text("0 Pcs") },
                                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                                        singleLine = true,
                                                                        modifier = Modifier.weight(1f).height(50.dp)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            item {
                                Button(
                                    onClick = {
                                        if (cutModels.isEmpty()) {
                                            viewModel.showToast("Tambahkan minimal 1 model hijab hasil cutting!")
                                            return@Button
                                        }
                                        if (fabricName.isEmpty()) {
                                            viewModel.showToast("Isi nama/jenis kain!")
                                            return@Button
                                        }

                                        // Process each cut product
                                        cutModels.forEach { (prod, totalQty) ->
                                            // Extract assignments for this product
                                            val productAssignments = checkedSewers.mapNotNull { sewerId ->
                                                val sewer = activeSewers.firstOrNull { it.id == sewerId }
                                                val qtyStr = sewerProductQtys[sewerId]?.get(prod.id) ?: ""
                                                val qtyInt = qtyStr.toIntOrNull() ?: 0
                                                if (sewer != null && qtyInt > 0) {
                                                    Pair(sewer, qtyInt)
                                                } else null
                                            }
                                            
                                            // Call ViewModel to save Cutting job log & assign pending jahit jobs
                                            viewModel.logCuttingAndAssignSewers(
                                                date = inputDate,
                                                product = prod,
                                                totalQty = totalQty,
                                                color = colorName,
                                                material = fabricName,
                                                fabricYards = yardsText.toDoubleOrNull() ?: 0.0,
                                                rolls = rollsText.toIntOrNull() ?: 1,
                                                rejects = rejectsText.toIntOrNull() ?: 0,
                                                assignments = productAssignments
                                            )
                                        }

                                        // Reset cutting states
                                        cutModels = emptyList()
                                        fabricName = ""
                                        colorName = ""
                                        rollsText = "1"
                                        yardsText = "40.0"
                                        rejectsText = "0"
                                        checkedSewers = emptySet()
                                        sewerProductQtys = emptyMap()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Simpan Cutting & Kirim Tugas", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    "Jahit" -> {
                        // --- FLOW PENJAHIT OPERATOR ---
                        val myPendingJobs = remember(allAssignedJobs, currentEmployee) {
                            allAssignedJobs.filter { it.sewerUserId == currentEmployee.id && it.status == "Pending" }
                        }
                        var selectedJobForVerification by remember { mutableStateOf<AssignedJob?>(null) }
                        
                        // Option for manual entry if they ever need it, but keep pending prominently first
                        var isManualMode by remember { mutableStateOf(false) }

                        // Manual forms state
                        var selectedProductManual by remember { mutableStateOf<Product?>(null) }
                        var quantityManualText by remember { mutableStateOf("10") }
                        var colorManualText by remember { mutableStateOf("") }
                        var fabricManualText by remember { mutableStateOf("") }
                        var rejectsManualText by remember { mutableStateOf("0") }
                        var expandedProdManualDropdown by remember { mutableStateOf(false) }

                        LaunchedEffect(products) {
                            if (products.isNotEmpty() && selectedProductManual == null) {
                                selectedProductManual = products.first()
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
                                    text = "Dashboard Laporan Kerja Jahit",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Sistem otomatis mengambil data Cutting dari rekan kerja Anda. Periksa, sesuaikan jumlah jika ada perbedaan, lalu setujui. Anda tidak perlu mengetik ulang!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (myPendingJobs.isEmpty() && !isManualMode) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, Color.LightGray)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color(0xFF1E7E34))
                                            Text(
                                                "Sip! Tidak ada tugas pending dari Cutting.",
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                "Belum ada potongan bahan jahit baru yang didistribusikan ke Anda untuk hari ini.",
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.Gray
                                            )
                                            Button(
                                                onClick = { isManualMode = true },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                            ) {
                                                Text("Laporkan Jahit Manual")
                                            }
                                        }
                                    }
                                }
                            } else if (!isManualMode) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Pekerjaan Dari Cutting (${myPendingJobs.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        TextButton(onClick = { isManualMode = true }) {
                                            Text("Input Manual")
                                        }
                                    }
                                }

                                items(myPendingJobs) { job ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F8FC)),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                Column {
                                                    Text(job.productName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                                    Text("Bahan: ${job.material} | Warna: ${job.color}", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
                                                }
                                                Surface(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        "${job.assignedQuantity} Pcs",
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            Divider(color = Color.LightGray.copy(alpha = 0.5f))
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Dipotong oleh: ${job.cuttingUserName}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                Spacer(modifier = Modifier.weight(1f))
                                                Button(
                                                    onClick = { selectedJobForVerification = job },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Text("Cek & Konfirmasi", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Manual override Jahit
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Manual Input Laporan Jahit", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        TextButton(onClick = { isManualMode = false }) {
                                            Text("Lihat Tugas Cutting")
                                        }
                                    }
                                }

                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, Color.LightGray)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            OutlinedTextField(
                                                value = inputDate,
                                                onValueChange = { inputDate = it },
                                                label = { Text("Tanggal Jahit") },
                                                leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                OutlinedTextField(
                                                    value = selectedProductManual?.name ?: "Pilih Produk Hijab...",
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    label = { Text("Pilih Hijab") },
                                                    leadingIcon = { Icon(Icons.Default.DryCleaning, contentDescription = null) },
                                                    trailingIcon = {
                                                        IconButton(onClick = { expandedProdManualDropdown = true }) {
                                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { expandedProdManualDropdown = true }
                                                )

                                                DropdownMenu(
                                                    expanded = expandedProdManualDropdown,
                                                    onDismissRequest = { expandedProdManualDropdown = false },
                                                    modifier = Modifier.fillMaxWidth(0.9f)
                                                ) {
                                                    products.forEach { prod ->
                                                        DropdownMenuItem(
                                                            text = { Text(prod.name) },
                                                            onClick = {
                                                                selectedProductManual = prod
                                                                expandedProdManualDropdown = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            OutlinedTextField(
                                                value = colorManualText,
                                                onValueChange = { colorManualText = it },
                                                label = { Text("Warna Kain") },
                                                leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            OutlinedTextField(
                                                value = fabricManualText,
                                                onValueChange = { fabricManualText = it },
                                                label = { Text("Bahan") },
                                                leadingIcon = { Icon(Icons.Default.Texture, contentDescription = null) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            OutlinedTextField(
                                                value = quantityManualText,
                                                onValueChange = { quantityManualText = it },
                                                label = { Text("Jumlah Pcs") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                leadingIcon = { Icon(Icons.Default.FormatListNumbered, contentDescription = null) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            OutlinedTextField(
                                                value = rejectsManualText,
                                                onValueChange = { rejectsManualText = it },
                                                label = { Text("Jumlah Rijek (Pcs)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                leadingIcon = { Icon(Icons.Default.Cancel, contentDescription = null) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Button(
                                                onClick = {
                                                    val prod = selectedProductManual
                                                    val qty = quantityManualText.toIntOrNull() ?: 0
                                                    if (prod != null && qty > 0) {
                                                        viewModel.logJob(
                                                            date = inputDate,
                                                            product = prod,
                                                            jobType = "Jahit",
                                                            qty = qty,
                                                            color = colorManualText,
                                                            material = fabricManualText,
                                                            fabricYards = 0.0,
                                                            rejects = rejectsManualText.toIntOrNull() ?: 0,
                                                            assistantSewer = ""
                                                        )
                                                        colorManualText = ""
                                                        fabricManualText = ""
                                                        quantityManualText = "10"
                                                        rejectsManualText = "0"
                                                        isManualMode = false
                                                    } else {
                                                        viewModel.showToast("Lengkapi produk dan jumlah jahit!")
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Save, contentDescription = null)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Simpan Manual")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // POPUP VERIFIKASI JAHIT
                        selectedJobForVerification?.let { job ->
                            var finalSewerQty by remember(job) { mutableStateOf(job.assignedQuantity.toString()) }
                            var rejectsSewerText by remember { mutableStateOf("0") }
                            var notesSewerText by remember { mutableStateOf("") }

                            AlertDialog(
                                onDismissRequest = { selectedJobForVerification = null },
                                title = { Text("Pencocokan Hasil Jahit") },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Pencocokan pcs hijab dari tahap Cutting:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("Asal Potong: ${job.cuttingUserName}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text("Model: ${job.productName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Text("Detail: Warna ${job.color} | Kain ${job.material}", fontSize = 12.sp)
                                                Text("Target Cutting: ${job.assignedQuantity} Pcs", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        OutlinedTextField(
                                            value = finalSewerQty,
                                            onValueChange = { finalSewerQty = it },
                                            label = { Text("Jumlah Terjahit Sebenarnya (Pcs)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = rejectsSewerText,
                                            onValueChange = { rejectsSewerText = it },
                                            label = { Text("Jumlah Rijek Jahit (Pcs) jika ada") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        val isDiff = finalSewerQty.toIntOrNull() != job.assignedQuantity
                                        if (isDiff) {
                                            OutlinedTextField(
                                                value = notesSewerText,
                                                onValueChange = { notesSewerText = it },
                                                label = { Text("Alasan Selisih / Kurang") },
                                                placeholder = { Text("Contoh: kain ada yang kotor / cacat potong") },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            val fQty = finalSewerQty.toIntOrNull() ?: 0
                                            val rCount = rejectsSewerText.toIntOrNull() ?: 0
                                            val isDiff = fQty != job.assignedQuantity
                                            
                                            if (isDiff && notesSewerText.trim().isEmpty()) {
                                                viewModel.showToast("Harap berikan alasan selisih jumlah!")
                                                return@Button
                                            }

                                            if (fQty >= 0) {
                                                viewModel.confirmSewingJob(
                                                    assignedJob = job,
                                                    verifiedQty = fQty,
                                                    rejectsCount = rCount,
                                                    notesText = notesSewerText
                                                )
                                                selectedJobForVerification = null
                                            } else {
                                                viewModel.showToast("Jumlah jahit tidak boleh negatif!")
                                            }
                                        }
                                    ) {
                                        Text("Setujui & Simpan")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { selectedJobForVerification = null }) {
                                        Text("Kembali")
                                    }
                                }
                            )
                        }
                    }

                    "Kemas" -> {
                        // --- FLOW KEMAS OPERATOR ---
                        var selectedSewerKemas by remember { mutableStateOf<User?>(null) }
                        var selectedProductKemas by remember { mutableStateOf<Product?>(null) }
                        var colorKemas by remember { mutableStateOf("") }
                        var fabricKemas by remember { mutableStateOf("") }
                        var quantityKemasText by remember { mutableStateOf("10") }
                        var rejectsKemasText by remember { mutableStateOf("0") }
                        var disparityReasonText by remember { mutableStateOf("") }

                        var expandedSewerDropdown by remember { mutableStateOf(false) }
                        var expandedProdDropdown by remember { mutableStateOf(false) }

                        val activeSewersForKemas = remember(allUsersList) {
                            allUsersList.filter { it.role == "Jahit" && it.status == "Aktif" }
                        }

                        LaunchedEffect(products) {
                            if (products.isNotEmpty() && selectedProductKemas == null) {
                                selectedProductKemas = products.first()
                            }
                        }

                        // Query matching Jahit logs dynamically to provide live reference quantity!
                        val matchingJahitLogs = remember(allJobsRec, selectedSewerKemas, selectedProductKemas, colorKemas) {
                            if (selectedSewerKemas == null || selectedProductKemas == null) emptyList()
                            else {
                                allJobsRec.filter {
                                    it.jobType == "Jahit" &&
                                    it.productId == selectedProductKemas?.id &&
                                    it.userName.contains(selectedSewerKemas?.name ?: "", ignoreCase = true) &&
                                    (colorKemas.isEmpty() || it.color.contains(colorKemas, ignoreCase = true))
                                }
                            }
                        }

                        val totalJahitQty = remember(matchingJahitLogs) {
                            matchingJahitLogs.sumOf { it.quantity }
                        }

                        val isDisparity = remember(quantityKemasText, totalJahitQty) {
                            val kemasQty = quantityKemasText.toIntOrNull() ?: 0
                            kemasQty != totalJahitQty
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = "Laporan Pekerjaan Kemas (Reconciliation)",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Sistem otomatis membandingkan jumlah pcs kemas dengan jatah penyelesaian jahit untuk pengawasan kualitas harian konveksi.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, Color.LightGray)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        OutlinedTextField(
                                            value = inputDate,
                                            onValueChange = { inputDate = it },
                                            label = { Text("Tanggal Kemas") },
                                            leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // PILIH PENJAHIT
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = selectedSewerKemas?.name ?: "Pilih Penjahit...",
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Pilih Penjahit") },
                                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                                trailingIcon = {
                                                    IconButton(onClick = { expandedSewerDropdown = true }) {
                                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { expandedSewerDropdown = true }
                                            )

                                            DropdownMenu(
                                                expanded = expandedSewerDropdown,
                                                onDismissRequest = { expandedSewerDropdown = false },
                                                modifier = Modifier.fillMaxWidth(0.9f)
                                            ) {
                                                activeSewersForKemas.forEach { user ->
                                                    DropdownMenuItem(
                                                        text = { Text(user.name) },
                                                        onClick = {
                                                            selectedSewerKemas = user
                                                            expandedSewerDropdown = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        // PILIH HIJAB
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = selectedProductKemas?.name ?: "Pilih Produk Hijab...",
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Pilih Hijab") },
                                                leadingIcon = { Icon(Icons.Default.DryCleaning, contentDescription = null) },
                                                trailingIcon = {
                                                    IconButton(onClick = { expandedProdDropdown = true }) {
                                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { expandedProdDropdown = true }
                                            )

                                            DropdownMenu(
                                                expanded = expandedProdDropdown,
                                                onDismissRequest = { expandedProdDropdown = false },
                                                modifier = Modifier.fillMaxWidth(0.9f)
                                            ) {
                                                products.forEach { prod ->
                                                    DropdownMenuItem(
                                                        text = { Text(prod.name) },
                                                        onClick = {
                                                            selectedProductKemas = prod
                                                            expandedProdDropdown = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = colorKemas,
                                            onValueChange = { colorKemas = it },
                                            label = { Text("Warna Hijab") },
                                            placeholder = { Text("Ketik warna, misal: Merah") },
                                            leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = fabricKemas,
                                            onValueChange = { fabricKemas = it },
                                            label = { Text("Bahan") },
                                            leadingIcon = { Icon(Icons.Default.Texture, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // DISPLAY JAHIT QUANTITY BANNER
                                        if (selectedSewerKemas != null && selectedProductKemas != null) {
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (totalJahitQty > 0) Color(0xFFF2FBF4) else Color(0xFFFFF9E6)
                                                ),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (totalJahitQty > 0) Color(0xFFC2E8D0) else Color(0xFFFFD580)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (totalJahitQty > 0) Icons.Default.CheckCircle else Icons.Default.Warning,
                                                        contentDescription = null,
                                                        tint = if (totalJahitQty > 0) Color(0xFF1E7E34) else Color(0xFFD39E00)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = "Referensi Hasil Kerja Jahit (${selectedSewerKemas?.name}):",
                                                            fontSize = 11.sp,
                                                            color = Color.DarkGray
                                                        )
                                                        Text(
                                                            text = "$totalJahitQty Pcs Hijab Terjahit",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 15.sp,
                                                            color = if (totalJahitQty > 0) Color(0xFF1E7E34) else Color(0xFF856404)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        OutlinedTextField(
                                            value = quantityKemasText,
                                            onValueChange = { quantityKemasText = it },
                                            label = { Text("Jumlah Hasil Kemas Sebenarnya (Pcs)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            leadingIcon = { Icon(Icons.Default.FormatListNumbered, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = rejectsKemasText,
                                            onValueChange = { rejectsKemasText = it },
                                            label = { Text("Jumlah Rijek Di Kemas (Pcs)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            leadingIcon = { Icon(Icons.Default.Cancel, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // Real-time comparison widget
                                        if (selectedSewerKemas != null && selectedProductKemas != null) {
                                            val currentKemasQty = quantityKemasText.toIntOrNull() ?: 0
                                            val difference = totalJahitQty - currentKemasQty
                                            
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (!isDisparity) Color(0xFFEAF9EE) else Color(0xFFFDF1F1)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                        Text(
                                                            text = if (!isDisparity) "✓ Jumlah SAMA (Cocok)" else "⚠ Ada Perbedaan Jumlah!",
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (!isDisparity) Color(0xFF2E7D32) else Color(0xFFC62828),
                                                            fontSize = 13.sp
                                                        )
                                                        if (isDisparity) {
                                                            Text(
                                                                text = "Selisih: $difference Pcs",
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = Color(0xFFC62828),
                                                                fontSize = 13.sp
                                                            )
                                                        }
                                                    }
                                                    
                                                    if (isDisparity) {
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        OutlinedTextField(
                                                            value = disparityReasonText,
                                                            onValueChange = { disparityReasonText = it },
                                                            label = { Text("Alasan Selisih / Kenapa Beda") },
                                                            placeholder = { Text("Contoh: cacat jahit 2 pcs dikesampingkan / hilang di jalan") },
                                                            shape = RoundedCornerShape(12.dp),
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                val prod = selectedProductKemas
                                                val kemasQty = quantityKemasText.toIntOrNull() ?: 0
                                                val acceptsSewer = selectedSewerKemas
                                                if (prod == null || acceptsSewer == null || kemasQty <= 0) {
                                                    viewModel.showToast("Lengkapi input penjahit, produk, dan jumlah kemas valid!")
                                                    return@Button
                                                }
                                                if (isDisparity && disparityReasonText.trim().isEmpty()) {
                                                    viewModel.showToast("Harap berikan alasan knp jumlah berbeda dengan jahit!")
                                                    return@Button
                                                }

                                                viewModel.logJob(
                                                    date = inputDate,
                                                    product = prod,
                                                    jobType = "Kemas",
                                                    qty = kemasQty,
                                                    color = colorKemas,
                                                    material = fabricKemas,
                                                    fabricYards = 0.0,
                                                    rejects = rejectsKemasText.toIntOrNull() ?: 0,
                                                    assistantSewer = acceptsSewer.name,
                                                    rolls = 0,
                                                    referenceQuantity = totalJahitQty,
                                                    disparityReason = disparityReasonText
                                                )

                                                // Reset
                                                colorKemas = ""
                                                fabricKemas = ""
                                                quantityKemasText = "10"
                                                rejectsKemasText = "0"
                                                disparityReasonText = ""
                                                selectedSewerKemas = null
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth().height(52.dp)
                                        ) {
                                            Icon(Icons.Default.Save, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Simpan Pekerjaan Kemas", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // --- STANDARD FLOW FOR OTHER ROLES (PAYET, RESI, ETC.) ---
                        var selectedProductManual by remember { mutableStateOf<Product?>(null) }
                        var quantityManualText by remember { mutableStateOf("10") }
                        var colorManualText by remember { mutableStateOf("") }
                        var fabricManualText by remember { mutableStateOf("") }
                        var rejectsManualText by remember { mutableStateOf("0") }
                        var expandedProdDropdown by remember { mutableStateOf(false) }

                        LaunchedEffect(products) {
                            if (products.isNotEmpty() && selectedProductManual == null) {
                                selectedProductManual = products.first()
                            }
                        }

                        val currentPrice = remember(selectedProductManual, currentRole) {
                            val prod = selectedProductManual
                            if (prod != null) {
                                when (currentRole) {
                                    "Payet" -> prod.payetPrice
                                    "Resi" -> prod.resiPrice
                                    else -> 0.0
                                }
                            } else 0.0
                        }

                        val computedTotal = remember(currentPrice, quantityManualText) {
                            val qty = quantityManualText.toIntOrNull() ?: 0
                            currentPrice * qty
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            item {
                                Text(
                                    text = "Laporan Pekerjaan $currentRole",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, Color.LightGray)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        OutlinedTextField(
                                            value = inputDate,
                                            onValueChange = { inputDate = it },
                                            label = { Text("Tanggal") },
                                            leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            OutlinedTextField(
                                                value = selectedProductManual?.name ?: "Pilih Produk Hijab...",
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Pilih Hijab") },
                                                leadingIcon = { Icon(Icons.Default.DryCleaning, contentDescription = null) },
                                                trailingIcon = {
                                                    IconButton(onClick = { expandedProdDropdown = true }) {
                                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { expandedProdDropdown = true }
                                            )

                                            DropdownMenu(
                                                expanded = expandedProdDropdown,
                                                onDismissRequest = { expandedProdDropdown = false },
                                                modifier = Modifier.fillMaxWidth(0.9f)
                                            ) {
                                                products.forEach { prod ->
                                                    DropdownMenuItem(
                                                        text = { Text(prod.name) },
                                                        onClick = {
                                                            selectedProductManual = prod
                                                            expandedProdDropdown = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = colorManualText,
                                            onValueChange = { colorManualText = it },
                                            label = { Text("Warna Kain") },
                                            leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = fabricManualText,
                                            onValueChange = { fabricManualText = it },
                                            label = { Text("Bahan") },
                                            leadingIcon = { Icon(Icons.Default.Texture, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = quantityManualText,
                                            onValueChange = { quantityManualText = it },
                                            label = { Text("Jumlah Pcs") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            leadingIcon = { Icon(Icons.Default.FormatListNumbered, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = rejectsManualText,
                                            onValueChange = { rejectsManualText = it },
                                            label = { Text("Jumlah Rijek Saat $currentRole (Pcs)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            leadingIcon = { Icon(Icons.Default.Cancel, contentDescription = null) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // Summary calculation Card
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(16.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Harga Satuan ($currentRole):", style = MaterialTheme.typography.bodySmall)
                                                    Text(numbering.format(currentPrice), fontWeight = FontWeight.Bold)
                                                }
                                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Total Bayaran Otomatis:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                                    Text(
                                                        numbering.format(computedTotal),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                val prod = selectedProductManual
                                                val qty = quantityManualText.toIntOrNull() ?: 0
                                                if (prod != null && qty > 0) {
                                                    viewModel.logJob(
                                                        date = inputDate,
                                                        product = prod,
                                                        jobType = currentRole,
                                                        qty = qty,
                                                        color = colorManualText,
                                                        material = fabricManualText,
                                                        fabricYards = 0.0,
                                                        rejects = rejectsManualText.toIntOrNull() ?: 0,
                                                        assistantSewer = ""
                                                    )
                                                    colorManualText = ""
                                                    fabricManualText = ""
                                                    quantityManualText = "10"
                                                    rejectsManualText = "0"
                                                } else {
                                                    viewModel.showToast("Lengkapi input produk dan jumlah!")
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth().height(50.dp)
                                        ) {
                                            Icon(Icons.Default.Save, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Simpan Pekerjaan", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // --- INPUT BELANJA MATERIAL ---
                var inputDateExp by remember { mutableStateOf("") }
                var descriptionText by remember { mutableStateOf("") }
                var nominalText by remember { mutableStateOf("") }

                if (inputDateExp.isEmpty()) {
                    inputDateExp = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Laporan Belanja Operasional",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Input pengeluaran pembelian bahan konveksi (seperti kancing, benang jahit, pita hiasan, dll.) untuk diklaim.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = inputDateExp,
                                    onValueChange = { inputDateExp = it },
                                    label = { Text("Tanggal Belanja") },
                                    leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = descriptionText,
                                    onValueChange = { descriptionText = it },
                                    label = { Text("Keterangan Barang Belanja") },
                                    leadingIcon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = nominalText,
                                    onValueChange = { nominalText = it },
                                    label = { Text("Nominal Pengeluaran Belanja (Rp)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    leadingIcon = { Icon(Icons.Default.Money, contentDescription = null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = {
                                        val nom = nominalText.toDoubleOrNull() ?: 0.0
                                        if (descriptionText.isNotEmpty() && nom > 0) {
                                            viewModel.logExpense(inputDateExp, descriptionText, nom)
                                            descriptionText = ""
                                            nominalText = ""
                                        } else {
                                            viewModel.showToast("Isi semua data belanja!")
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Simpan Belanjaan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Daftar Belanja Terakhir",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (myExpenses.isEmpty()) {
                        item {
                            Surface(
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Belum ada laporan belanja tambahan.",
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(myExpenses) { exp ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(exp.description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        Text("Tanggal: ${exp.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "- " + numbering.format(exp.nominal),
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        IconButton(onClick = { viewModel.deleteExpense(exp) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // --- AJUKAN CUTI ---
                var fromDate by remember { mutableStateOf("") }
                var toDate by remember { mutableStateOf("") }
                var reasonText by remember { mutableStateOf("") }
                var imageUrlStr by remember { mutableStateOf<String?>(null) } // Mock document proof URL

                if (fromDate.isEmpty()) {
                    fromDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    toDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Pengajuan Cuti Tahunan",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Isi formulir cuti di bawah ini lengkap dengan tanggal dan alasannya. Admin akan memvalidasi pengajuan Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = fromDate,
                                    onValueChange = { fromDate = it },
                                    label = { Text("Dari Tanggal") },
                                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = toDate,
                                    onValueChange = { toDate = it },
                                    label = { Text("Sampai Tanggal") },
                                    leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = reasonText,
                                    onValueChange = { reasonText = it },
                                    label = { Text("Alasan atau Keperluan Cuti") },
                                    leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Document proof simulation button
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    onClick = {
                                        imageUrlStr = "https://example.com/mock_leave_proof.jpg"
                                        viewModel.showToast("Bukti dokumen medis/surat berhasil diunggah!")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (imageUrlStr != null) Icons.Default.CloudDone else Icons.Default.CloudUpload,
                                            contentDescription = null,
                                            tint = if (imageUrlStr != null) Color.Green else MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = if (imageUrlStr != null) "Bukti Dokter/Surat Terunggah" else "Upload Foto/Surat Keterangan Cuti",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                text = if (imageUrlStr != null) "Mencakup berkas surat_sakit.jpg" else "Simulasi upload dokumen pendukung",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Button(
                                    onClick = {
                                        if (reasonText.isNotEmpty()) {
                                            viewModel.submitLeave(fromDate, toDate, reasonText, imageUrlStr)
                                            reasonText = ""
                                            imageUrlStr = null
                                        } else {
                                            viewModel.showToast("Tuliskan alasan cuti Anda!")
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(Icons.Default.LocalHospital, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Kirim Formulir Cuti", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Daftar Pengajuan Cuti Anda",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (myLeaves.isEmpty()) {
                        item {
                            Surface(
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Belum ada pengajuan cuti terakhir.",
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(myLeaves) { leave ->
                            LeaveRequestItemRow(leave = leave, onCancel = { viewModel.deleteLeaveRequest(leave) })
                        }
                    }
                }
            }

            4 -> {
                // --- RIWAYAT DAN SLIP GAJI OTOMATIS ---
                var isPrintedState by remember { mutableStateOf(false) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Slip Gaji Elektronik",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Slip gaji dikompilasi secara otomatis berdasarkan total pekerjaan jahit, payet, kemas, resi dan dikurangi biaya belanja material yang terdaftar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        // The Beautiful Printable Payslip Document Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color.LightGray),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp)
                                    .background(Color.White)
                            ) {
                                // Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "KONVEKSI HIJAB SEJAHTERA",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.Black,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            "Bandung, Soreang - Indonesia",
                                            fontSize = 10.sp,
                                            color = Color.DarkGray,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.DarkGray
                                    )
                                }

                                Text(
                                    "------------------------------------------",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.LightGray,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    "SLIP GAJI KARYAWAN OTOMATIS",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.Black,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Employee details
                                Text(
                                    "ID Karyawan : EMP-00${currentEmployee.id}",
                                    fontSize = 11.sp,
                                    color = Color.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    "Nama        : ${currentEmployee.name}",
                                    fontSize = 11.sp,
                                    color = Color.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    "Status      : Aktif (${currentEmployee.role})",
                                    fontSize = 11.sp,
                                    color = Color.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    "Periode     : Juni 2026",
                                    fontSize = 11.sp,
                                    color = Color.Black,
                                    fontFamily = FontFamily.Monospace
                                )

                                Text(
                                    "------------------------------------------",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.LightGray,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )

                                // Earnings breakdown
                                Text(" RINCIAN PENDAPATAN JASA PEKERJAAN:", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)

                                val typesOfJob = listOf("Jahit", "Payet", "Kemas", "Resi")
                                typesOfJob.forEach { type ->
                                    val filteredJobs = myJobs.filter { it.jobType == type }
                                    val totalQty = filteredJobs.sumOf { it.quantity }
                                    val totalVal = filteredJobs.sumOf { it.total }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(" - Total $type ($totalQty Pcs)", fontSize = 11.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                                        Text(numbering.format(totalVal), fontSize = 11.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Deductions (Belanja)
                                Text(" POTONGAN / KLAIM BELANJA Ditunda:", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(" - Belanja bahan luar", fontSize = 11.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                                    Text("-" + numbering.format(totalExpense), fontSize = 11.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                                }

                                Text(
                                    "------------------------------------------",
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.LightGray,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )

                                // Total Net
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(" TOTAL GAJI BERSIH (TAKE HOME):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black, fontFamily = FontFamily.Monospace)
                                    Text(numbering.format(netSalary), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black, fontFamily = FontFamily.Monospace)
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Penerima,", fontSize = 10.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                                        Spacer(modifier = Modifier.height(24.dp))
                                        Text("( ${currentEmployee.name} )", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Admin Konveksi,", fontSize = 10.sp, color = Color.Black, fontFamily = FontFamily.Monospace)
                                        Spacer(modifier = Modifier.height(24.dp))
                                        Text("( Bendahara Hijab )", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    isPrintedState = true
                                    viewModel.showToast("Membuka dialog simulasi cetak PDF slip gaji...")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Cetak Slip", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.showToast("Berhasil export laporan PDF & Excel ke penyimpanan Hp!")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ImportExport, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ekspor Gaji", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (isPrintedState) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Simulasi Pencetak Android Aktif",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                    Text(
                                        "Dokumen PDF berhasil dirakit secara aman. Semua data tersandi dan siap dikirim ke printer bluetooth konveksi.",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(top = 4.dp),
                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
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

// Subcomponents helper for Jobs
@Composable
fun JobItemCard(job: JobLog, onDelete: () -> Unit) {
    val numbers = remember { NumberFormat.getCurrencyInstance(Locale("id", "ID")) }
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(job.jobType) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        job.productName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (job.color.isNotEmpty() || job.material.isNotEmpty() || job.fabricYards > 0.0 || job.rejects > 0 || job.assistantSewer.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            if (job.color.isNotEmpty()) append("Warna: ${job.color} | ")
                            if (job.material.isNotEmpty()) append("Bahan: ${job.material} | ")
                            if (job.fabricYards > 0.0) append("Yard: ${job.fabricYards} | ")
                            if (job.rejects > 0) append("Rijek: ${job.rejects} Pcs | ")
                            if (job.assistantSewer.isNotEmpty()) append("Penjahit: ${job.assistantSewer}")
                        }.trim().removeSuffix("|").trim(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    Text(job.date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text(
                        "| Qty: ${job.quantity} Pcs x ${numbers.format(job.price)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    numbers.format(job.total),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

// Subcomponent helper for Leave request row
@Composable
fun LeaveRequestItemRow(leave: Leave, onCancel: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = leave.reason,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Periode: ${leave.dateFrom} s.d ${leave.dateTo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                if (leave.status == "Pending") {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Batal",
                            tint = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
