package com.motov.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.motov.app.data.model.MotorAdminItem
import com.motov.app.data.remote.ApiService
import com.motov.app.ui.admin.*
import com.motov.app.ui.theme.Hitam

private data class AdminBottomNavItem(
    val route: String,
    val title: String,
    val iconText: String
)

@Composable
fun AdminNav(api: ApiService, onKeluar: () -> Unit, modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    val navBackStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val vm: AdminViewModel = viewModel(factory = viewModelFactory {
        initializer { AdminViewModel(api) }
    })

    val items = listOf(
        AdminBottomNavItem("dashboard", "Dashboard", "📊"),
        AdminBottomNavItem("motor", "Motor", "🛵"),
        AdminBottomNavItem("pemilik", "Pemilik", "🤝"),
        AdminBottomNavItem("pengguna", "Pengguna", "👥")
    )

    val showBottomBar = items.any { it.route == currentRoute }
    var motorEditTarget by remember { mutableStateOf<MotorAdminItem?>(null) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White.copy(alpha = 0.94f),
                    tonalElevation = 8.dp
                ) {
                    items.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    nav.navigate(item.route) {
                                        popUpTo(nav.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Text(item.iconText) },
                            label = {
                                Text(
                                    item.title,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) Hitam else Color.Gray
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Black.copy(alpha = 0.08f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                AdminDashboardScreen(
                    api = api,
                    onKeluar = onKeluar,
                    onNavigasiTabMotor = { status ->
                        vm.pilihStatusMotorFilter(status)
                        nav.navigate("motor")
                    },
                    onNavigasiTabPengguna = { nav.navigate("pengguna") },
                    onNavigasiPantauPesanan = { nav.navigate("admin-pesanan") },
                    onNavigasiModerasiUlasan = { nav.navigate("admin-ulasan") }
                )
            }
            composable("motor") {
                AdminMotorScreen(
                    vm = vm,
                    onTambahMotor = {
                        motorEditTarget = null
                        nav.navigate("form-motor")
                    },
                    onEditMotor = { m ->
                        motorEditTarget = m
                        nav.navigate("form-motor")
                    }
                )
            }
            composable("pemilik") {
                AdminPemilikScreen(vm = vm)
            }
            composable("pengguna") {
                AdminPenggunaScreen(vm = vm)
            }
            composable("form-motor") {
                FormMotorScreen(
                    vm = vm,
                    motorEdit = motorEditTarget,
                    onKembali = { nav.popBackStack() }
                )
            }
            composable("admin-pesanan") {
                AdminPesananScreen(
                    vm = vm,
                    onKembali = { nav.popBackStack() }
                )
            }
            composable("admin-ulasan") {
                AdminUlasanScreen(
                    vm = vm,
                    onKembali = { nav.popBackStack() }
                )
            }
        }
    }
}
