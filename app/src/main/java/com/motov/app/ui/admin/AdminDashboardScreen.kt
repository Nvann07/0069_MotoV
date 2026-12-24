package com.motov.app.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motov.app.data.model.Dashboard
import com.motov.app.data.remote.ApiService
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import retrofit2.HttpException
import java.io.IOException

@Composable
fun AdminDashboardScreen(
    api: ApiService,
    onKeluar: () -> Unit,
    onNavigasiTabMotor: (status: String?) -> Unit,
    onNavigasiTabPengguna: () -> Unit,
    onNavigasiPantauPesanan: () -> Unit,
    onNavigasiModerasiUlasan: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Panel Admin", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text("Ringkasan & Pengawasan Sistem", color = MaterialTheme.colorScheme.secondary)
            }
            GlassButton(onClick = onKeluar) { Text("Keluar", fontWeight = FontWeight.Bold) }
        }

        // Grid 2 Kolom 6 Kartu Statistik
        Text("Statistik Utama", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        data?.let { dash ->
            val statItems = listOf(
                StatCardItem("Motor Tersedia", "${dash.motor.tersedia}", Color(0xFF2E7D32)) { onNavigasiTabMotor("TERSEDIA") },
                StatCardItem("Motor Disewa", "${dash.motor.disewa}", Color(0xFF1976D2)) { onNavigasiTabMotor("DISEWA") },
                StatCardItem("Motor Nonaktif", "${dash.motor.nonaktif}", Color.Gray) { onNavigasiTabMotor("NONAKTIF") },
                StatCardItem("Total Penyewa", "${dash.penyewa}", Hitam) { onNavigasiTabPengguna() },
                StatCardItem("Total Pesanan", "${dash.pesanan}", Hitam) { onNavigasiPantauPesanan() },
                StatCardItem("Total Ulasan", "${dash.ulasan}", Hitam) { onNavigasiModerasiUlasan() }
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (i in statItems.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val item1 = statItems[i]
                        val item2 = if (i + 1 < statItems.size) statItems[i + 1] else null

                        Box(Modifier.weight(1f)) {
                            KartuStatGrid(item1)
                        }
                        if (item2 != null) {
                            Box(Modifier.weight(1f)) {
                                KartuStatGrid(item2)
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }

        // Section Pengawasan & Moderasi
        Text("Pengawasan & Moderasi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        GlassCard(
            modifier = Modifier.fillMaxWidth().clickable { onNavigasiPantauPesanan() },
            backgroundColor = Color.White.copy(alpha = 0.94f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("📋 Pantau Pesanan Masuk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Lihat seluruh pesanan Draft & Terkirim dari penyewa", style = MaterialTheme.typography.bodySmall, color = AbuTua)
                }
                Text("→", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth().clickable { onNavigasiModerasiUlasan() },
            backgroundColor = Color.White.copy(alpha = 0.94f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("⭐ Moderasi Ulasan Penyewa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Pantau ulasan & hapus ulasan tidak pantas", style = MaterialTheme.typography.bodySmall, color = AbuTua)
                }
                Text("→", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private data class StatCardItem(
    val title: String,
    val count: String,
    val accentColor: Color,
    val onClick: () -> Unit
)

@Composable
private fun KartuStatGrid(item: StatCardItem) {
    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable { item.onClick() },
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Text(item.title, style = MaterialTheme.typography.bodySmall, color = AbuTua)
        Spacer(Modifier.height(4.dp))
        Text(item.count, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = item.accentColor)
    }
}
