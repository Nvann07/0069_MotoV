package com.motov.app.ui.admin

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
import com.motov.app.ui.components.GlassChip
import com.motov.app.ui.theme.Hitam
import retrofit2.HttpException
import java.io.IOException

@Composable
fun DashboardScreen(api: ApiService, onKeluar: () -> Unit, modifier: Modifier = Modifier) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0: Ringkasan, 1: Pemilik, 2: Pengguna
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
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Panel Admin", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text("Kelola armada, pengguna, & mitra", color = MaterialTheme.colorScheme.secondary)
            }
            GlassButton(onClick = onKeluar) { Text("Keluar", fontWeight = FontWeight.Bold) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassChip(text = "Ringkasan", isSelected = tabIndex == 0, onClick = { tabIndex = 0 })
            GlassChip(text = "Kelola Pemilik", isSelected = tabIndex == 1, onClick = { tabIndex = 1 })
            GlassChip(text = "Kelola Pengguna", isSelected = tabIndex == 2, onClick = { tabIndex = 2 })
        }

        when (tabIndex) {
            0 -> {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    data?.let {
                        listOf(
                            "Motor tersedia" to it.motor.tersedia,
                            "Motor disewa" to it.motor.disewa,
                            "Motor nonaktif" to it.motor.nonaktif,
                            "Total Penyewa" to it.penyewa,
                            "Total Pesanan" to it.pesanan,
                            "Total Ulasan" to it.ulasan
                        ).forEach { (label, jumlah) ->
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                backgroundColor = Color.White.copy(alpha = 0.94f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                                    Text("$jumlah", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) }
                }
            }
            1 -> KelolaPemilikView(api)
            2 -> KelolaPenggunaView(api)
        }
    }
}

@Composable
private fun KelolaPemilikView(api: ApiService) {
    val vm = remember { AdminViewModel(api) }
    var bukaTambah by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.muatPemilik() }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Daftar Pemilik Motor", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            GlassButton(onClick = { bukaTambah = true }) { Text("+ Pemilik", fontWeight = FontWeight.Bold) }
        }

        if (vm.daftarPemilik.isEmpty()) {
            Text("Belum ada pemilik terdaftar", color = Color.Gray)
        } else {
            vm.daftarPemilik.forEach { p ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = Color.White.copy(alpha = 0.94f)
                ) {
                    Text(p.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("WA: ${p.no_wa}", style = MaterialTheme.typography.bodyMedium)
                    Text("Alamat: ${p.alamat}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { vm.hapusPemilik(p.id, onSuccess = {}, onError = {}) }) {
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (bukaTambah) {
        DialogTambahPemilik(
            onDismiss = { bukaTambah = false },
            onSimpan = { nama, wa, alamat ->
                vm.tambahPemilik(nama, wa, alamat) { bukaTambah = false }
            }
        )
    }
}

@Composable
private fun DialogTambahPemilik(
    onDismiss: () -> Unit,
    onSimpan: (String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var wa by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = { onSimpan(nama, wa, alamat) }) { Text("Simpan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        title = { Text("Tambah Pemilik Motor", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap") })
                OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("Nomor WhatsApp") })
                OutlinedTextField(value = alamat, onValueChange = { alamat = it }, label = { Text("Alamat Pemilik") })
            }
        }
    )
}

@Composable
private fun KelolaPenggunaView(api: ApiService) {
    val vm = remember { AdminViewModel(api) }

    LaunchedEffect(Unit) { vm.muatPengguna() }

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Daftar Pengguna / Penyewa", fontWeight = FontWeight.Bold)

        if (vm.daftarPengguna.isEmpty()) {
            Text("Belum ada pengguna terdaftar", color = Color.Gray)
        } else {
            vm.daftarPengguna.forEach { user ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = Color.White.copy(alpha = 0.94f)
                ) {
                    Text(user.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Email: ${user.email}", style = MaterialTheme.typography.bodyMedium)
                    Text("WhatsApp: ${user.no_wa ?: "-"}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { vm.hapusPengguna(user.id) }) {
                            Text("Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}
