package com.motov.app.ui.pesanan

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motov.app.data.model.PesananItem
import com.motov.app.ui.components.*
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import com.motov.app.ui.theme.Putih
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PesananListScreen(
    vm: PesananViewModel,
    onBukaBerkasSaya: () -> Unit,
    onBukaDetailPesanan: (Int) -> Unit,
    onCariMotor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var bukaFilter by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.muat() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Riwayat Pesanan",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black
                    )
                    Text("Kelola draft & pesanan terkirim", color = MaterialTheme.colorScheme.secondary)
                }
                TextButton(onClick = onBukaBerkasSaya) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Berkas Saya")
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = vm.cari,
                    onValueChange = vm::ubahCari,
                    label = "Cari pesanan...",
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                GlassButton(onClick = { bukaFilter = true }, modifier = Modifier.height(56.dp)) {
                    Text("Filter", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GlassChip(text = "Semua", isSelected = vm.statusFilter == null, onClick = { vm.aturFilter(null, vm.dariTanggal, vm.sampaiTanggal) })
                GlassChip(text = "Draft", isSelected = vm.statusFilter == "DRAFT", onClick = { vm.aturFilter("DRAFT", vm.dariTanggal, vm.sampaiTanggal) })
                GlassChip(text = "Terkirim", isSelected = vm.statusFilter == "TERKIRIM", onClick = { vm.aturFilter("TERKIRIM", vm.dariTanggal, vm.sampaiTanggal) })
            }
        }

        items(vm.daftar, key = { it.id }) { p ->
            KartuPesanan(
                pesanan = p,
                onClick = { onBukaDetailPesanan(p.id) },
                onKirim = {
                    vm.kirim(p.id) { resp ->
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resp.url))
                        context.startActivity(intent)
                    }
                },
                onSalinPesan = {
                    vm.kirim(p.id) { resp ->
                        clipboardManager.setText(AnnotatedString(resp.pesan))
                        Toast.makeText(context, "Pesan WA berhasil disalin!", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        item {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when {
                    vm.loading -> CircularProgressIndicator(color = Hitam)
                    vm.error != null -> {
                        Text(vm.error!!, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        GlassButton(onClick = { vm.muat() }) { Text("Coba lagi") }
                    }
                    vm.daftar.isEmpty() -> {
                        Text("Belum ada riwayat pesanan", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        GlassButton(onClick = onCariMotor) {
                            Text("Cari Motor Sekarang", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (bukaFilter) {
        DialogFilterPesanan(
            vm = vm,
            onDismiss = { bukaFilter = false }
        )
    }
}

@Composable
private fun KartuPesanan(
    pesanan: PesananItem,
    onClick: () -> Unit,
    onKirim: () -> Unit,
    onSalinPesan: () -> Unit
) {
    val isDraft = pesanan.status == "DRAFT"
    val harga = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(pesanan.estimasi_harga)

    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pesanan #${pesanan.id}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Surface(
                color = if (isDraft) AbuMuda else Color(0xFF2E7D32),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    pesanan.status,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color = if (isDraft) Hitam else Putih,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            pesanan.motor?.nama ?: "Motor ID ${pesanan.motor_id}",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge
        )
        Text("Tanggal Mulai: ${pesanan.tanggal_mulai} (${pesanan.durasi_hari} Hari)", color = AbuTua, style = MaterialTheme.typography.bodyMedium)
        Text("Alamat: ${pesanan.alamat_antar}", color = AbuTua, style = MaterialTheme.typography.bodySmall)

        Spacer(Modifier.height(6.dp))
        Text("Estimasi Total: Rp$harga", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onSalinPesan) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Salin WA")
            }
            Spacer(Modifier.width(4.dp))
            GlassButton(onClick = onKirim) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isDraft) "Kirim WA" else "Kirim Ulang WA", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DialogFilterPesanan(
    vm: PesananViewModel,
    onDismiss: () -> Unit
) {
    var tempStatus by remember { mutableStateOf(vm.statusFilter) }
    var tempDari by remember { mutableStateOf(vm.dariTanggal ?: "") }
    var tempSampai by remember { mutableStateOf(vm.sampaiTanggal ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = {
                vm.aturFilter(tempStatus, tempDari, tempSampai)
                onDismiss()
            }) { Text("Terapkan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = {
                vm.risetFilter()
                onDismiss()
            }) { Text("Reset") }
        },
        title = { Text("Filter Pesanan", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Status", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "Semua", "DRAFT" to "Draft", "TERKIRIM" to "Terkirim").forEach { (vStatus, lStatus) ->
                        GlassChip(
                            text = lStatus,
                            isSelected = tempStatus == vStatus,
                            onClick = { tempStatus = vStatus }
                        )
                    }
                }
                Text("Rentang Tanggal (YYYY-MM-DD)", fontWeight = FontWeight.Bold)
                GlassTextField(
                    value = tempDari,
                    onValueChange = { tempDari = it },
                    label = "Dari Tanggal",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = tempSampai,
                    onValueChange = { tempSampai = it },
                    label = "Sampai Tanggal",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}
