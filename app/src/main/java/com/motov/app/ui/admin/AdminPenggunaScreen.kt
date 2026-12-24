package com.motov.app.ui.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motov.app.data.model.User
import com.motov.app.ui.components.*
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import com.motov.app.ui.theme.Putih

@Composable
fun AdminPenggunaScreen(
    vm: AdminViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) { vm.muatPengguna() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Text(
                    "Kelola Pengguna",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                Text("Daftar akun penyewa & status akses", color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(14.dp))
                GlassTextField(
                    value = vm.cariPengguna,
                    onValueChange = vm::ubahCariPengguna,
                    label = "Cari nama atau email penyewa...",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(vm.daftarPengguna, key = { it.id }) { user ->
            KartuPenggunaAdmin(
                user = user,
                onUbahStatus = { statusBaru ->
                    if (user.role == "ADMIN") {
                        Toast.makeText(context, "Akun ADMIN tidak dapat diblokir", Toast.LENGTH_SHORT).show()
                    } else {
                        vm.ubahStatusPengguna(user.id, statusBaru)
                    }
                },
                onHapus = {
                    if (user.role == "ADMIN") {
                        Toast.makeText(context, "Akun ADMIN tidak dapat dihapus", Toast.LENGTH_SHORT).show()
                    } else {
                        vm.hapusPengguna(user.id)
                    }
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
                        GlassButton(onClick = { vm.muatPengguna() }) { Text("Coba lagi") }
                    }
                    vm.daftarPengguna.isEmpty() -> Text("Tidak ada pengguna ditemukan", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun KartuPenggunaAdmin(
    user: User,
    onUbahStatus: (String) -> Unit,
    onHapus: () -> Unit
) {
    val isDiblokir = false
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(user.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Surface(
                color = if (user.role == "ADMIN") Hitam else Color(0xFF2E7D32),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    user.role ?: "PENYEWA",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    color = Putih,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("Email: ${user.email}", style = MaterialTheme.typography.bodyMedium)
        Text("WhatsApp: ${user.no_wa ?: "-"}", style = MaterialTheme.typography.bodySmall, color = AbuTua)

        Spacer(Modifier.height(8.dp))
        if (user.role != "ADMIN") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { onUbahStatus(if (isDiblokir) "AKTIF" else "DIBLOKIR") }) {
                    Text(if (isDiblokir) "Aktifkan" else "Blokir")
                }
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onHapus) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
