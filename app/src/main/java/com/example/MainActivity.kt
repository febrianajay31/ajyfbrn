package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.components.ToastNotification
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.EmployeeDashboard
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.PayrollHijabTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDark = viewModel.isDarkMode

            PayrollHijabTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        val sessionUser = viewModel.currentUser

                        if (sessionUser == null) {
                            // --- LOGIN / REGISTER AREA ---
                            LoginScreen(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            // --- MAIN APPLICATION AREA (DASHBOARD FOR ADMIN & EMPLOYEE) ---
                            MainAppContent(
                                viewModel = viewModel
                            )
                        }

                        // --- GLOBAL SYSTEM TOAST POPUP ---
                        ToastNotification(
                            message = viewModel.showToastMessage,
                            onDismiss = { viewModel.dismissToast() },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(
    viewModel: MainViewModel
) {
    val activeUser = viewModel.currentUser ?: return
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    var selectedIndex by remember { mutableIntStateOf(0) }

    // Navigation Labels depending on Role
    val tabs = remember(activeUser) {
        if (activeUser.role == "Admin") {
            listOf(
                Triple("Home", Icons.Default.Dashboard, "Home Admin"),
                Triple("Karyawan", Icons.Default.Group, "Manajemen Karyawan"),
                Triple("Produk Jasa", Icons.Default.SettingsSuggest, "Setup Harga Jasa"),
                Triple("Cuti", Icons.Default.EventNote, "Persetujuan Cuti"),
                Triple("Sistem Gaji", Icons.Default.Payments, "Laporan Gaji Otomatis"),
                Triple("Pencocokan", Icons.Default.SyncAlt, "Pencocokan Harian")
            )
        } else {
            listOf(
                Triple("Home", Icons.Default.Home, "Home Karyawan"),
                Triple("Lapor Kerja", Icons.Default.DryCleaning, "Lapor Hasil Jahit"),
                Triple("Belanja", Icons.Default.ShoppingCart, "Belanja Material"),
                Triple("Cuti Saya", Icons.Default.Badge, "Form Pengajuan Cuti"),
                Triple("Slip Gaji", Icons.Default.Payments, "Slip Gaji Anda")
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AllInclusive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Hijab Convection",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Role: ${activeUser.role} (${activeUser.name})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Dark theme toggle
                    IconButton(onClick = { viewModel.isDarkMode = !viewModel.isDarkMode }) {
                        Icon(
                            imageVector = if (viewModel.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Ganti Tema",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    // Logout button
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Keluar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        },
        bottomBar = {
            // Adaptive design placement: Bottom navigation on simple compact screens
            if (!isTablet) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                ) {
                    tabs.forEachIndexed { index, triple ->
                        NavigationBarItem(
                            selected = selectedIndex == index,
                            onClick = { selectedIndex = index },
                            icon = { Icon(triple.second, contentDescription = triple.first) },
                            label = { Text(triple.first, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.testTag("nav_item_$index")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Adaptive design placement: Responsive Navigation Rail / Sidebar on wider devices
            if (isTablet) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    tabs.forEachIndexed { index, triple ->
                        NavigationRailItem(
                            selected = selectedIndex == index,
                            onClick = { selectedIndex = index },
                            icon = { Icon(triple.second, contentDescription = triple.first) },
                            label = { Text(triple.first, fontWeight = FontWeight.SemiBold) },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                )
            }

            // Screen content area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                if (activeUser.role == "Admin") {
                    AdminDashboardScreen(
                        viewModel = viewModel,
                        activeTab = selectedIndex,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    EmployeeDashboard(
                        viewModel = viewModel,
                        activeTab = selectedIndex,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
