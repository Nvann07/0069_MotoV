package com.motov.app.ui.admin


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motov.app.data.model.Dashboard
import com.motov.app.data.remote.ApiService
import retrofit2.HttpException
import java.io.IOException

@Composable
fun DashboardScreen(api: ApiService, onKeluar: () -> Unit, modifier: Modifier = Modifier) {
    var data by remember { mutableStateOf<Dashboard?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            data = api.dashboard()
        } catch (e: HttpException) {
            if (e.code() == 401) onKeluar() else error = "Gagal memuat dashboard"
        } catch (e: IOException) {
            error = "Tidak dapat terhubung ke server"
        }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Dashboard Admin", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
        data?.let {
            listOf(
                "Motor tersedia" to it.motor.tersedia, "Motor disewa" to it.motor.disewa,
                "Motor nonaktif" to it.motor.nonaktif, "Penyewa" to it.penyewa,
                "Pesanan" to it.pesanan, "Ulasan" to it.ulasan
            ).forEach { (label, jumlah) ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(20.dp)) {
                        Text(label, Modifier.weight(1f))
                        Text("$jumlah", fontWeight = FontWeight.Black)
                    }
                }
            }
        }
        error?.let { Text(it) }
        OutlinedButton(onClick = onKeluar, modifier = Modifier.fillMaxWidth()) { Text("Keluar") }
    }
}