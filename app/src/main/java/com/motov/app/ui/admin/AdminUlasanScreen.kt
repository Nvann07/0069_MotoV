package com.motov.app.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motov.app.data.model.UlasanItem
import com.motov.app.ui.components.*
import com.motov.app.ui.theme.Hitam

@Composable
fun AdminUlasanScreen(
    vm: AdminViewModel,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    var ulasanHapusTarget by remember { mutableStateOf<UlasanItem?>(null) }

    LaunchedEffect(Unit) { vm.muatUlasanAdmin() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onKembali) {
                        Text("←", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        "Moderasi Ulasan",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.height(10.dp))
                GlassTextField(
                    value = vm.cariUlasan,
                    onValueChange = vm::ubahCariUlasan,
                    label = "Cari kata kunci ulasan...",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(vm.daftarUlasan, key = { it.id }) { u ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White.copy(alpha = 0.94f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        u.pengguna?.nama ?: "Penyewa",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "★ ".repeat(u.rating),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(u.komentar, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { ulasanHapusTarget = u }) {
                        Text("Hapus Ulasan", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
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
                        GlassButton(onClick = { vm.muatUlasanAdmin() }) { Text("Coba lagi") }
                    }
                    vm.daftarUlasan.isEmpty() -> Text("Tidak ada ulasan ditemukan", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    ulasanHapusTarget?.let { u ->
        AlertDialog(
            onDismissRequest = { ulasanHapusTarget = null },
            confirmButton = {
                GlassButton(onClick = {
                    vm.hapusUlasan(u.id)
                    ulasanHapusTarget = null
                }) { Text("Ya, Hapus", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { ulasanHapusTarget = null }) { Text("Batal") }
            },
            title = { Text("Konfirmasi Hapus Ulasan", fontWeight = FontWeight.Bold) },
            text = { Text("Apakah Anda yakin ingin menghapus ulasan ini secara permanen?") }
        )
    }
}
