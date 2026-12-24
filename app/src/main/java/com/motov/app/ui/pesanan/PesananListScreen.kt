package com.motov.app.ui.pesanan

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.motov.app.data.model.PesananRequest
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
    onPilihMotor: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var bukaFilter by remember { mutableStateOf(false) }
    var pesananEditTarget by remember { mutableStateOf<PesananItem?>(null) }

    LaunchedEffect(Unit) { vm.muat() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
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
                TextButton(onClick = onBukaBerkasSaya) { Text("📁 Berkas Saya") }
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassChip(text = "Semua", isSelected = vm.statusFilter == null, onClick = { vm.aturFilter(null, vm.dariTanggal, vm.sampaiTanggal) })
                    GlassChip(text = "Draft", isSelected = vm.statusFilter == "DRAFT", onClick = { vm.aturFilter("DRAFT", vm.dariTanggal, vm.sampaiTanggal) })
                    GlassChip(text = "Terkirim", isSelected = vm.statusFilter == "TERKIRIM", onClick = { vm.aturFilter("TERKIRIM", vm.dariTanggal, vm.sampaiTanggal) })
                }
                TextButton(onClick = {
                    val fileExport = vm.eksporKeTxt(context)
                    if (fileExport != null) {
                        Toast.makeText(context, "Diekspor ke $fileExport", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Tidak ada pesanan untuk diekspor", Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("📥 Ekspor TXT")
                }
            }
        }

        items(vm.daftar, key = { it.id }) { p ->
            KartuPesanan(
                pesanan = p,
                onMotorClick = { onPilihMotor(p.motor_id) },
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
                },
                onEdit = { pesananEditTarget = p },
                onHapus = { vm.hapus(p.id) }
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
                        GlassButton(onClick = { vm.muat() }) { Text("Coba lagi") }
                    }
                    vm.daftar.isEmpty() -> Text("Belum ada riwayat pesanan", fontWeight = FontWeight.SemiBold)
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

    pesananEditTarget?.let { p ->
        DialogEditPesanan(
            pesanan = p,
            onDismiss = { pesananEditTarget = null },
            onSimpan = { request ->
                vm.ubahDraft(p.id, request) {
                    pesananEditTarget = null
                }
            }
        )
    }
}

@Composable
private fun KartuPesanan(
    pesanan: PesananItem,
    onMotorClick: () -> Unit,
    onKirim: () -> Unit,
    onSalinPesan: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    val isDraft = pesanan.status == "DRAFT"
    val harga = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(pesanan.estimasi_harga)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pesanan #${pesanan.id}", fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Surface(
                color = if (isDraft) AbuMuda else Hitam,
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
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.clickable { onMotorClick() }
        )
        Text("Tanggal Mulai: ${pesanan.tanggal_mulai} (${pesanan.durasi_hari} Hari)", color = AbuTua, style = MaterialTheme.typography.bodyMedium)
        Text("Alamat: ${pesanan.alamat_antar}", color = AbuTua, style = MaterialTheme.typography.bodySmall)
        pesanan.catatan?.let { if (it.isNotBlank()) Text("Catatan: $it", style = MaterialTheme.typography.bodySmall, color = Color.Gray) }

        Spacer(Modifier.height(6.dp))
        Text("Estimasi: Rp$harga", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isDraft) {
                TextButton(onClick = onEdit) { Text("Edit") }
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onHapus) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
                Spacer(Modifier.width(4.dp))
            }
            TextButton(onClick = onSalinPesan) { Text("Salin WA") }
            Spacer(Modifier.width(4.dp))
            GlassButton(onClick = onKirim) { Text(if (isDraft) "Kirim WA" else "Kirim Ulang WA", fontWeight = FontWeight.Bold) }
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

@Composable
private fun DialogEditPesanan(
    pesanan: PesananItem,
    onDismiss: () -> Unit,
    onSimpan: (PesananRequest) -> Unit
) {
    var tanggalMulai by remember { mutableStateOf(pesanan.tanggal_mulai) }
    var durasiHari by remember { mutableStateOf(pesanan.durasi_hari.toString()) }
    var alamatAntar by remember { mutableStateOf(pesanan.alamat_antar) }
    var catatan by remember { mutableStateOf(pesanan.catatan ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = {
                val durasi = durasiHari.toIntOrNull() ?: 1
                onSimpan(
                    PesananRequest(
                        motor_id = pesanan.motor_id,
                        tanggal_mulai = tanggalMulai,
                        durasi_hari = durasi,
                        alamat_antar = alamatAntar,
                        catatan = catatan
                    )
                )
            }) { Text("Simpan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = { Text("Edit Draft Pesanan #${pesanan.id}") },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassTextField(
                    value = tanggalMulai,
                    onValueChange = { tanggalMulai = it },
                    label = "Tanggal Mulai (YYYY-MM-DD)",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = durasiHari,
                    onValueChange = { durasiHari = it },
                    label = "Durasi Hari",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = alamatAntar,
                    onValueChange = { alamatAntar = it },
                    label = "Alamat Pengantaran",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = "Catatan",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}
