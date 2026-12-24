package com.motov.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.motov.app.data.remote.ApiService
import com.motov.app.ui.components.FloatingPillBottomBar
import com.motov.app.ui.components.FloatingPillNavItem
import com.motov.app.ui.favorit.FavoritScreen
import com.motov.app.ui.favorit.FavoritViewModel
import com.motov.app.ui.katalog.KatalogScreen
import com.motov.app.ui.katalog.KatalogViewModel
import com.motov.app.ui.pesanan.*
import com.motov.app.ui.profil.ProfilScreen
import com.motov.app.ui.profil.ProfilViewModel

@Composable
fun PenyewaNav(api: ApiService, onKeluar: () -> Unit, modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    val navBackStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf(
        FloatingPillNavItem("katalog", "Katalog", Icons.Rounded.TwoWheeler, Icons.Outlined.TwoWheeler),
        FloatingPillNavItem("pesanan", "Pesanan", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
        FloatingPillNavItem("favorit", "Favorit", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
        FloatingPillNavItem("profil", "Profil", Icons.Rounded.Person, Icons.Outlined.Person)
    )

    val showBottomBar = items.any { it.route == currentRoute }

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
            startDestination = "katalog",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("katalog") {
                val vm: KatalogViewModel = viewModel(factory = viewModelFactory {
                    initializer { KatalogViewModel(api) }
                })
                KatalogScreen(vm, onKeluar, onPilih = { nav.navigate("detail/$it") })
            }
            composable("pesanan") {
                val vm: PesananViewModel = viewModel(factory = viewModelFactory {
                    initializer { PesananViewModel(api) }
                })
                PesananListScreen(
                    vm = vm,
                    onBukaBerkasSaya = { nav.navigate("berkas") },
                    onBukaDetailPesanan = { nav.navigate("detail-pesanan/$it") },
                    onCariMotor = { nav.navigate("katalog") }
                )
            }
            composable("favorit") {
                val vm: FavoritViewModel = viewModel(factory = viewModelFactory {
                    initializer { FavoritViewModel(api) }
                })
                FavoritScreen(
                    vm = vm,
                    onPilihMotor = { nav.navigate("detail/$it") },
                    onCariMotor = { nav.navigate("katalog") }
                )
            }
            composable("profil") {
                val vm: ProfilViewModel = viewModel(factory = viewModelFactory {
                    initializer { ProfilViewModel(api) }
                })
                ProfilScreen(
                    vm = vm,
                    onKeluar = onKeluar
                )
            }
            composable("detail/{id}") { entry ->
                val id = entry.arguments?.getString("id")!!.toInt()
                val vm: DetailViewModel = viewModel(factory = viewModelFactory {
                    initializer { DetailViewModel(api, id) }
                })
                DetailScreen(
                    vm = vm,
                    onKembali = { nav.popBackStack() },
                    onKeluar = onKeluar,
                    onPesanSekarang = { motorId -> nav.navigate("form-pesanan/$motorId") }
                )
            }
            composable("form-pesanan/{motorId}") { entry ->
                val motorId = entry.arguments?.getString("motorId")!!.toInt()
                FormPemesananScreen(
                    api = api,
                    motorId = motorId,
                    onKembali = { nav.popBackStack() },
                    onBerhasilSimpanDraft = { pesananId ->
                        nav.navigate("detail-pesanan/$pesananId") {
                            popUpTo("detail/$motorId") { inclusive = true }
                        }
                    }
                )
            }
            composable("form-pesanan-edit/{motorId}/{pesananId}") { entry ->
                val motorId = entry.arguments?.getString("motorId")!!.toInt()
                val pesananId = entry.arguments?.getString("pesananId")!!.toInt()
                FormPemesananScreen(
                    api = api,
                    motorId = motorId,
                    editPesananId = pesananId,
                    onKembali = { nav.popBackStack() },
                    onBerhasilSimpanDraft = { id ->
                        nav.navigate("detail-pesanan/$id") {
                            popUpTo("detail-pesanan/$pesananId") { inclusive = true }
                        }
                    }
                )
            }
            composable("detail-pesanan/{pesananId}") { entry ->
                val pesananId = entry.arguments?.getString("pesananId")!!.toInt()
                DetailPesananScreen(
                    api = api,
                    pesananId = pesananId,
                    onKembaliRiwayat = { nav.navigate("pesanan") },
                    onEditPesanan = { motorId, pId -> nav.navigate("form-pesanan-edit/$motorId/$pId") }
                )
            }
            composable("berkas") {
                BerkasSayaScreen(onKembali = { nav.popBackStack() })
            }
        }
    }
}
