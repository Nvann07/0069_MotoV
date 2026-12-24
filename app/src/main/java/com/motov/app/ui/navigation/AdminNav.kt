package com.motov.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import com.motov.app.ui.components.FloatingPillBottomBar
import com.motov.app.ui.components.FloatingPillNavItem

@Composable
fun AdminNav(api: ApiService, onKeluar: () -> Unit, modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    val navBackStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val vm: AdminViewModel = viewModel(factory = viewModelFactory {
        initializer { AdminViewModel(api) }
    })

    val items = listOf(
        FloatingPillNavItem("dashboard", "Dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
        FloatingPillNavItem("motor", "Motor", Icons.Rounded.TwoWheeler, Icons.Outlined.TwoWheeler),
        FloatingPillNavItem("pemilik", "Pemilik", Icons.Rounded.Badge, Icons.Outlined.Badge),
        FloatingPillNavItem("pengguna", "Pengguna", Icons.Rounded.Group, Icons.Outlined.Group)
    )

    val showBottomBar = items.any { it.route == currentRoute }
    var motorEditTarget by remember { mutableStateOf<MotorAdminItem?>(null) }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                FloatingPillBottomBar(
                    items = items,
                    currentRoute = currentRoute,
                    onItemClick = { route ->
                        if (currentRoute != route) {
                            nav.navigate(route) {
                                popUpTo(nav.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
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
