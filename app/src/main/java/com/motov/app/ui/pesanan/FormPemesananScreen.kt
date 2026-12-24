package com.motov.app.ui.pesanan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.motov.app.data.model.MotorDetail
import com.motov.app.data.model.PesananRequest
import com.motov.app.data.remote.ApiService
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import com.motov.app.ui.components.GlassTextField
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPemesananScreen(
    api: ApiService,
    motorId: Int,
    editPesananId: Int? = null,
    onKembali: () -> Unit,
    onBerhasilSimpanDraft: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var motor by remember { mutableStateOf<MotorDetail?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val hariIni = remember { dateFormat.format(Date()) }
    var tanggalMulai by rememberSaveable { mutableStateOf(hariIni) }
    var durasiHariText by rememberSaveable { mutableStateOf("1") }
    var alamatAntar by rememberSaveable { mutableStateOf("") }
    var catatan by rememberSaveable { mutableStateOf("") }

    var bukaDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    LaunchedEffect(motorId) {
        loading = true
        try {
            motor = api.detailMotor(motorId)
            if (editPesananId != null) {
                val existing = api.detailPesanan(editPesananId)
                tanggalMulai = existing.tanggal_mulai
                durasiHariText = existing.durasi_hari.toString()
                alamatAntar = existing.alamat_antar
                catatan = existing.catatan ?: ""
            }
        } catch (e: Exception) {
            error = "Gagal memuat informasi motor"
        } finally {
            loading = false
        }
    }

    val durasi = durasiHariText.toIntOrNull() ?: 1
    val estimasiTotal = (motor?.harga_per_hari ?: 0) * durasi

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onKembali) {
                Text("←", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            }
            Text(
                if (editPesananId == null) "Form Pemesanan" else "Edit Draft Pesanan",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black
            )
        }

        motor?.let { m ->
            val hargaStr = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(m.harga_per_hari)
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = Color.White.copy(alpha = 0.94f)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = m.foto_path,
                        contentDescription = m.nama,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(70.dp).background(AbuMuda, RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(m.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Rp$hargaStr/hari", color = AbuTua, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Text("Detail Sewa & Pengantaran", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(
                value = tanggalMulai,
                onValueChange = { tanggalMulai = it },
                label = "Tanggal Mulai",
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { bukaDatePicker = true }) {
                        Text("📅")
                    }
                },
                modifier = Modifier.weight(1f).clickable { bukaDatePicker = true }
            )
            GlassTextField(
                value = durasiHariText,
                onValueChange = { durasiHariText = it },
                label = "Durasi (Hari)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.8f)
            )
        }

        GlassTextField(
            value = alamatAntar,
            onValueChange = { alamatAntar = it },
            label = "Alamat Pengantaran (Wajib)",
            modifier = Modifier.fillMaxWidth()
        )

        GlassTextField(
            value = catatan,
            onValueChange = { catatan = it },
            label = "Catatan Opsional (misal: jam antar)",
            modifier = Modifier.fillMaxWidth()
        )

        // Estimasi Harga Box
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color(0xFFF5F5F5)
        ) {
            val hargaUnit = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(motor?.harga_per_hari ?: 0)
            val totalStr = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(estimasiTotal)
            Text(
                "Estimasi Harga: Rp$hargaUnit x $durasi hari = Rp$totalStr",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text("*Harga akhir disepakati langsung dengan pemilik motor", style = MaterialTheme.typography.bodySmall, color = AbuTua)
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        GlassButton(
            onClick = {
                if (alamatAntar.isBlank()) {
                    error = "Alamat pengantaran wajib diisi"
                    return@GlassButton
                }
                scope.launch {
                    loading = true
                    error = null
                    try {
                        val request = PesananRequest(
                            motor_id = motorId,
                            tanggal_mulai = tanggalMulai,
                            durasi_hari = durasi,
                            alamat_antar = alamatAntar.trim(),
                            catatan = catatan.trim()
                        )
                        val pesananHasil = if (editPesananId == null) {
                            api.buatPesanan(request)
                        } else {
                            api.ubahPesanan(editPesananId, request)
                        }
                        onBerhasilSimpanDraft(pesananHasil.id)
                    } catch (e: Exception) {
                        error = "Gagal menyimpan pesanan"
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(
                if (loading) "Memproses..." else "Simpan sebagai Draft",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }

    if (bukaDatePicker) {
        DatePickerDialog(
            onDismissRequest = { bukaDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { ms ->
                        val calSelected = Calendar.getInstance().apply { timeInMillis = ms }
                        val calToday = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        if (calSelected.before(calToday)) {
                            error = "Tanggal mulai tidak boleh sebelum hari ini"
                        } else {
                            tanggalMulai = dateFormat.format(Date(ms))
                            error = null
                        }
                    }
                    bukaDatePicker = false
                }) { Text("Pilih", fontWeight = FontWeight.Bold) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
