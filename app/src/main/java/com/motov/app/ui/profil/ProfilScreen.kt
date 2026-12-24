package com.motov.app.ui.profil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import com.motov.app.ui.components.GlassTextField
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam

@Composable
fun ProfilScreen(
    vm: ProfilViewModel,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bukaEditProfil by remember { mutableStateOf(false) }
    var bukaGantiPassword by remember { mutableStateOf(false) }
    var dialogLegal by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { vm.muat() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Profil Saya",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                modifier = Modifier.weight(1f)
            )
            GlassButton(onClick = onKeluar) { Text("Keluar", fontWeight = FontWeight.Bold) }
        }

        vm.pesanSukses?.let {
            Text(it, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
        }
        vm.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }

        val u = vm.user
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White.copy(alpha = 0.94f)
        ) {
            Text(u?.nama ?: "Pengguna MOTOV", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text(u?.email ?: "-", color = AbuTua)
            Spacer(Modifier.height(6.dp))
            Text("No WhatsApp: ${u?.no_wa ?: "-"}", style = MaterialTheme.typography.bodyMedium)
            Text("Peran Akun: ${u?.role ?: "PENYEWA"}", style = MaterialTheme.typography.bodySmall, color = AbuTua)

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassButton(onClick = { bukaEditProfil = true }, modifier = Modifier.weight(1f)) {
                    Text("Edit Profil")
                }
                GlassButton(onClick = { bukaGantiPassword = true }, modifier = Modifier.weight(1f)) {
                    Text("Ganti Password")
                }
            }
        }

        Text("Informasi & Bantuan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White.copy(alpha = 0.94f)
        ) {
            TextButton(onClick = { dialogLegal = "syarat" }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Text("📄 Syarat dan Ketentuan", color = Hitam, fontWeight = FontWeight.SemiBold)
                }
            }
            HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))
            TextButton(onClick = { dialogLegal = "privasi" }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Text("🔒 Kebijakan Privasi", color = Hitam, fontWeight = FontWeight.SemiBold)
                }
            }
            HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))
            TextButton(onClick = { dialogLegal = "bantuan" }, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Text("⚠️ Bantuan & Peringatan Keselamatan", color = Hitam, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (bukaEditProfil && vm.user != null) {
        DialogEditProfil(
            initialNama = vm.user!!.nama,
            initialWa = vm.user!!.no_wa ?: "",
            onDismiss = { bukaEditProfil = false },
            onSimpan = { nama, wa ->
                vm.ubahProfil(nama, wa)
                bukaEditProfil = false
            }
        )
    }

    if (bukaGantiPassword) {
        DialogGantiPassword(
            onDismiss = { bukaGantiPassword = false },
            onSimpan = { lama, baru ->
                vm.gantiPassword(lama, baru) {
                    bukaGantiPassword = false
                }
            }
        )
    }

    dialogLegal?.let { tipe ->
        val (judul, isi) = when (tipe) {
            "syarat" -> "Syarat & Ketentuan" to "MOTOV adalah platform penyedia informasi penyewaan motor. Transaksi dan pembayaran dilakukan secara langsung antara penyewa dan pemilik motor. Pengguna wajib mematuhi UU Pelindungan Data Pribadi."
            "privasi" -> "Kebijakan Privasi" to "Data pribadi seperti nama, email, dan nomor WhatsApp disimpan secara aman dan hanya digunakan untuk keperluan layanan akun dan komunikasi pemesanan kendaraan."
            else -> "Bantuan & Peringatan Keselamatan" to "Selalu periksa kondisi fisik dan kelengkapan surat kendaraan (STNK & Helm) sebelum menyewa. Utamakan keselamatan berkendara dengan helm standar SNI."
        }
        AlertDialog(
            onDismissRequest = { dialogLegal = null },
            confirmButton = {
                GlassButton(onClick = { dialogLegal = null }) { Text("Tutup", fontWeight = FontWeight.Bold) }
            },
            title = { Text(judul, fontWeight = FontWeight.Bold) },
            text = { Text(isi, style = MaterialTheme.typography.bodyMedium) }
        )
    }
}

@Composable
private fun DialogEditProfil(
    initialNama: String,
    initialWa: String,
    onDismiss: () -> Unit,
    onSimpan: (String, String) -> Unit
) {
    var nama by remember { mutableStateOf(initialNama) }
    var wa by remember { mutableStateOf(initialWa) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = { onSimpan(nama, wa) }) { Text("Simpan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = { Text("Edit Profil Saya", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = "Nama Lengkap",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = wa,
                    onValueChange = { wa = it },
                    label = "Nomor WhatsApp",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}

@Composable
private fun DialogGantiPassword(
    onDismiss: () -> Unit,
    onSimpan: (String, String) -> Unit
) {
    var lama by remember { mutableStateOf("") }
    var baru by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = { onSimpan(lama, baru) }) { Text("Simpan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = { Text("Ganti Kata Sandi", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = lama,
                    onValueChange = { lama = it },
                    label = "Kata Sandi Lama",
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = baru,
                    onValueChange = { baru = it },
                    label = "Kata Sandi Baru (Min. 8 Karakter)",
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}
