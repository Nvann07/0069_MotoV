package com.motov.app.ui.pesanan

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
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
import com.motov.app.data.model.KirimResponse
import com.motov.app.data.model.PesananItem
import com.motov.app.data.remote.ApiService
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import com.motov.app.ui.theme.Putih
import kotlinx.coroutines.launch
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetailPesananScreen(
    api: ApiService,
    pesananId: Int,
    onKembaliRiwayat: () -> Unit,
    onEditPesanan: (motorId: Int, pesananId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var pesanan by remember { mutableStateOf<PesananItem?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var kirimData by remember { mutableStateOf<KirimResponse?>(null) }

    fun muat() {
        scope.launch {
            loading = true
            error = null
            try {
                pesanan = api.detailPesanan(pesananId)
            } catch (e: Exception) {
                error = "Gagal memuat detail pesanan"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(pesananId) { muat() }

    fun bukaWhatsApp(url: String, pesan: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            clipboardManager.setText(AnnotatedString(pesan))
            Toast.makeText(context, "WhatsApp tidak ditemukan. Pesan berhasil disalin!", Toast.LENGTH_LONG).show()
        }
    }

    fun eksporPesananIniKeTxt(p: PesananItem) {
        try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "pesanan_motov_${p.id}_$timeStamp.txt"
            val file = File(context.filesDir, fileName)

            val sb = StringBuilder()
            sb.appendLine("=== MOTOV - DETAIL PESANAN #${p.id} ===")
            sb.appendLine("Status        : ${p.status}")
            sb.appendLine("Motor         : ${p.motor?.nama ?: "ID ${p.motor_id}"}")
            sb.appendLine("Tanggal Mulai : ${p.tanggal_mulai}")
            sb.appendLine("Durasi Hari   : ${p.durasi_hari} Hari")
            sb.appendLine("Alamat Antar  : ${p.alamat_antar}")
            sb.appendLine("Estimasi Total: Rp${p.estimasi_harga}")
            p.catatan?.let { if (it.isNotBlank()) sb.appendLine("Catatan       : $it") }
            sb.appendLine("=========================================")

            file.writeText(sb.toString())
            Toast.makeText(context, "Berhasil diekspor ke $fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal mengekspor pesanan", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onKembaliRiwayat) {
                    Text("←", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                }
                Text("Detail Pesanan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
            }
            pesanan?.let { p ->
                TextButton(onClick = { eksporPesananIniKeTxt(p) }) {
                    Text("📄 Ekspor TXT", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (pesanan == null) {
            if (loading) CircularProgressIndicator(color = Hitam, modifier = Modifier.align(Alignment.CenterHorizontally))
            else {
                Text(error ?: "Gagal memuat pesanan", fontWeight = FontWeight.Bold)
                GlassButton(onClick = { muat() }) { Text("Coba lagi") }
            }
        } else {
            val p = pesanan!!
            val isDraft = p.status == "DRAFT"
            val totalStr = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(p.estimasi_harga)

            // Status Badge Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White.copy(alpha = 0.94f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pesanan #${p.id}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Surface(
                        color = if (isDraft) AbuMuda else Color(0xFF2E7D32),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            p.status,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            color = if (isDraft) Hitam else Putih,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Ringkasan Pesanan Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White.copy(alpha = 0.94f)
            ) {
                Text("Ringkasan Motor & Sewa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Motor: ${p.motor?.nama ?: "ID ${p.motor_id}"}", fontWeight = FontWeight.Bold)
                Text("Merek/Tipe: ${p.motor?.merek ?: "-"} (${p.motor?.tipe ?: "-"})", color = AbuTua)
                Spacer(Modifier.height(8.dp))
                Text("Tanggal Mulai: ${p.tanggal_mulai}", style = MaterialTheme.typography.bodyMedium)
                Text("Durasi Sewa: ${p.durasi_hari} Hari", style = MaterialTheme.typography.bodyMedium)
                Text("Alamat Pengantaran: ${p.alamat_antar}", style = MaterialTheme.typography.bodyMedium, color = AbuTua)
                p.catatan?.let {
                    if (it.isNotBlank()) {
                        Text("Catatan: $it", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))
                Spacer(Modifier.height(10.dp))
                Text("Estimasi Total: Rp$totalStr", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                Text("*Harga akhir disepakati langsung dengan pemilik motor", style = MaterialTheme.typography.bodySmall, color = AbuTua)
            }

            Spacer(Modifier.height(12.dp))

            // Tombol Aksi
            Button(
                onClick = {
                    scope.launch {
                        try {
                            val res = api.kirimPesanan(p.id)
                            kirimData = res
                            muat()
                            bukaWhatsApp(res.url, res.pesan)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Gagal mengirim pesanan", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = Putih),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(
                    if (isDraft) "💬 Pesan via WhatsApp" else "💬 Kirim Ulang WA",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (isDraft) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEditPesanan(p.motor_id, p.id) },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Ubah Pesanan", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                try {
                                    api.hapusPesanan(p.id)
                                    onKembaliRiwayat()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Gagal menghapus draft", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Hapus Draft", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
