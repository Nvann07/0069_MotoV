package com.motov.app.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motov.app.data.model.Pemilik
import com.motov.app.ui.components.*
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam

@Composable
fun AdminPemilikScreen(
    vm: AdminViewModel,
    modifier: Modifier = Modifier
) {
    var bukaTambah by remember { mutableStateOf(false) }
    var pemilikEditTarget by remember { mutableStateOf<Pemilik?>(null) }
    var errorDialogMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { vm.muatPemilik() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Kelola Pemilik Motor",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text("Daftar mitra pemilik kendaraan", color = MaterialTheme.colorScheme.secondary)
                    }
                    GlassButton(onClick = { bukaTambah = true }) {
                        Text("+ Pemilik", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(14.dp))
                GlassTextField(
                    value = vm.cariPemilik,
                    onValueChange = vm::ubahCariPemilik,
                    label = "Cari nama atau nomor WhatsApp...",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(vm.daftarPemilik, key = { it.id }) { p ->
            val countMotor = p.motors?.size ?: p.total_motor ?: 0
            KartuPemilikAdmin(
                pemilik = p,
                motorCount = countMotor,
                onEdit = { pemilikEditTarget = p },
                onHapus = {
                    vm.hapusPemilik(
                        id = p.id,
                        onSuccess = {},
                        onError = { msg -> errorDialogMessage = msg }
                    )
                }
            )
        }

        item {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when {
                    vm.loading -> CircularProgressIndicator(color = Hitam)
                    vm.error != null -> {
                        Text(vm.error!!, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        GlassButton(onClick = { vm.muatPemilik() }) { Text("Coba lagi") }
                    }
                    vm.daftarPemilik.isEmpty() -> Text("Tidak ada pemilik terdaftar", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (bukaTambah) {
        DialogFormPemilik(
            title = "Tambah Pemilik Baru",
            initialNama = "",
            initialWa = "",
            initialAlamat = "",
            onDismiss = { bukaTambah = false },
            onSimpan = { nama, wa, alamat ->
                vm.tambahPemilik(nama, wa, alamat) {
                    bukaTambah = false
                }
            }
        )
    }

    pemilikEditTarget?.let { p ->
        DialogFormPemilik(
            title = "Edit Data Pemilik",
            initialNama = p.nama,
            initialWa = p.no_wa,
            initialAlamat = p.alamat,
            onDismiss = { pemilikEditTarget = null },
            onSimpan = { nama, wa, alamat ->
                vm.ubahPemilik(p.id, nama, wa, alamat) {
                    pemilikEditTarget = null
                }
            }
        )
    }

    errorDialogMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorDialogMessage = null },
            confirmButton = {
                GlassButton(onClick = { errorDialogMessage = null }) { Text("Paham", fontWeight = FontWeight.Bold) }
            },
            title = { Text("Hapus Pemilik Ditolak", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
            text = { Text(msg) }
        )
    }
}

@Composable
private fun KartuPemilikAdmin(
    pemilik: Pemilik,
    motorCount: Int,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(pemilik.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Surface(color = Color.Black.copy(alpha = 0.08f), shape = RoundedCornerShape(50)) {
                Text(
                    "$motorCount Motor",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("WhatsApp: ${pemilik.no_wa}", style = MaterialTheme.typography.bodyMedium)
        Text("Alamat: ${pemilik.alamat}", style = MaterialTheme.typography.bodySmall, color = AbuTua)

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onEdit) { Text("Ubah") }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = onHapus) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun DialogFormPemilik(
    title: String,
    initialNama: String,
    initialWa: String,
    initialAlamat: String,
    onDismiss: () -> Unit,
    onSimpan: (String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf(initialNama) }
    var wa by remember { mutableStateOf(initialWa) }
    var alamat by remember { mutableStateOf(initialAlamat) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = {
                val cleanWa = wa.trim()
                if (cleanWa.startsWith("+")) {
                    localError = "Nomor WA tanpa tanda + (contoh: 6281234567890)"
                    return@GlassButton
                }
                onSimpan(nama, cleanWa, alamat)
            }) { Text("Simpan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(value = nama, onValueChange = { nama = it }, label = "Nama Lengkap Pemilik", modifier = Modifier.fillMaxWidth())
                GlassTextField(
                    value = wa,
                    onValueChange = { wa = it; localError = null },
                    label = "Nomor WhatsApp (Contoh: 6281234567890)",
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Format internasional tanpa tanda + (contoh: 6281234567890)", style = MaterialTheme.typography.bodySmall, color = AbuTua)
                GlassTextField(value = alamat, onValueChange = { alamat = it }, label = "Alamat Pemilik", modifier = Modifier.fillMaxWidth())

                localError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    )
}
