package com.motov.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.motov.app.ui.auth.AuthViewModel
import com.motov.app.ui.auth.LoginScreen
import com.motov.app.ui.auth.RegisterScreen

@Composable
fun AuthNav(vm: AuthViewModel) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "login") {
        composable("login") {
            LoginScreen(vm, onDaftar = { vm.clearError(); nav.navigate("daftar") })
        }
        composable("daftar") {
            RegisterScreen(
                vm = vm,
                onMasuk = { vm.clearError(); nav.popBackStack() },
                onRegistered = { vm.clearError(); nav.popBackStack() }
            )
        }
    }
}
