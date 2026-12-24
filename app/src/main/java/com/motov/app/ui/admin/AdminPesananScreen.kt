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
import com.motov.app.ui.components.*
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import com.motov.app.ui.theme.Putih
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminPesananScreen(
    vm: AdminViewModel,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { vm.muatPesananAdmin() }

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
                        "Pantau Pesanan Masuk",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.height(10.dp))
                GlassTextField(
                    value = vm.cariPesanan,
                    onValueChange = vm::ubahCariPesanan,
                    label = "Cari nama penyewa / motor...",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(vm.daftarPesanan, key = { it.id }) { p ->
            val isDraft = p.status == "DRAFT"
            val harga = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(p.estimasi_harga)

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White.copy(alpha = 0.94f)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pesanan #${p.id}", fontWeight = FontWeight.Black)
                    Surface(color = if (isDraft) AbuMuda else Color(0xFF2E7D32), shape = RoundedCornerShape(50)) {
                        Text(
                            p.status,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            color = if (isDraft) Hitam else Putih,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(p.motor?.nama ?: "Motor ID ${p.motor_id}", fontWeight = FontWeight.Bold)
                Text("Tanggal Mulai: ${p.tanggal_mulai} (${p.durasi_hari} Hari)", style = MaterialTheme.typography.bodySmall, color = AbuTua)
                Text("Alamat: ${p.alamat_antar}", style = MaterialTheme.typography.bodySmall, color = AbuTua)
                p.catatan?.let { if (it.isNotBlank()) Text("Catatan: $it", style = MaterialTheme.typography.bodySmall, color = Color.Gray) }
                Spacer(Modifier.height(6.dp))
                Text("Estimasi Total: Rp$harga", fontWeight = FontWeight.Bold)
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
                        GlassButton(onClick = { vm.muatPesananAdmin() }) { Text("Coba lagi") }
                    }
                    vm.daftarPesanan.isEmpty() -> Text("Tidak ada pesanan masuk", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
