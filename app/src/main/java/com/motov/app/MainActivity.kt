package com.motov.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.motov.app.data.repository.AuthRepository
import com.motov.app.ui.admin.DashboardScreen
import com.motov.app.ui.auth.AuthViewModel
import com.motov.app.ui.navigation.AuthNav
import com.motov.app.ui.navigation.PenyewaNav
import com.motov.app.ui.theme.MOTOVTheme

private val authFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as MotovApp
        AuthViewModel(AuthRepository(app.api, app.tokenStore))
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val api = (application as MotovApp).api
        setContent {
            MOTOVTheme {
                val vm: AuthViewModel = viewModel(factory = authFactory)
                Scaffold { padding ->
                    val modifier = Modifier.fillMaxSize().padding(padding)
                    when {
                        vm.checking -> Box(modifier, Alignment.Center) { CircularProgressIndicator() }
                        vm.role == null -> AuthNav(vm)
                        vm.role == "ADMIN" -> DashboardScreen(api, vm::logout, modifier)
                        else -> PenyewaNav(api, vm::logout, modifier)
                    }
                }
            }
        }
    }
}