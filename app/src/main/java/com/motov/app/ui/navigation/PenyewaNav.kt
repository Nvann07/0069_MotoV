package com.motov.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.motov.app.data.remote.ApiService
import com.motov.app.ui.katalog.KatalogScreen
import com.motov.app.ui.katalog.KatalogViewModel
import com.motov.app.ui.pesanan.DetailScreen
import com.motov.app.ui.pesanan.DetailViewModel

@Composable
fun PenyewaNav(api: ApiService, onKeluar: () -> Unit, modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "katalog", modifier = modifier) {
        composable("katalog") {
            val vm: KatalogViewModel = viewModel(factory = viewModelFactory {
                initializer { KatalogViewModel(api) }
            })
            KatalogScreen(vm, onKeluar, onPilih = { nav.navigate("detail/$it") })
        }
        composable("detail/{id}") { entry ->
            val id = entry.arguments?.getString("id")!!.toInt()
            val vm: DetailViewModel = viewModel(factory = viewModelFactory {
                initializer { DetailViewModel(api, id) }
            })
            DetailScreen(vm, onKembali = { nav.popBackStack() }, onKeluar = onKeluar)
        }
    }
}

