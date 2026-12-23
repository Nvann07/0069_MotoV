package com.motov.app.ui.pesanan


import android.content.*
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

private fun rupiah(nilai: Int) =
    "Rp" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nilai)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    vm: DetailViewModel, onKembali: () -> Unit, onKeluar: () -> Unit, modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var tanggal by rememberSaveable { mutableStateOf("") }
    var durasi by rememberSaveable { mutableStateOf("1") }
    var alamat by rememberSaveable { mutableStateOf("") }
    var catatan by rememberSaveable { mutableStateOf("") }
    var pilihTanggal by remember { mutableStateOf(false) }
    val kalender = rememberDatePickerState()

    fun bukaWhatsApp(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            // Tombol Salin pesan tetap tersedia
        }
    }

    LaunchedEffect(vm.sesiHabis) { if (vm.sesiHabis) onKeluar() }
    LaunchedEffect(vm.terkirim) { vm.terkirim?.let { bukaWhatsApp(it.url) } }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onKembali) { Text("‹ Kembali") }
        val motor = vm.motor
        if (motor == null) {
            if (vm.loading) CircularProgressIndicator()
            else TextButton(onClick = { vm.muat() }) { Text("Coba lagi") }
        } else {
            AsyncImage(
                model = motor.foto_path, contentDescription = motor.nama,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(220.dp)
            )
            Text(motor.nama, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text("${motor.merek} · ${motor.tipe} · ★ ${motor.rating}")
            Text("${rupiah(motor.harga_per_hari)}/hari", fontWeight = FontWeight.Bold)
            Text("${motor.tahun} · ${motor.cc} cc · ${motor.transmisi} · ${motor.warna}")
            Text("Lokasi: ${motor.lokasi}\nPemilik: ${motor.pemilik?.nama ?: "-"}")
            if (motor.deskripsi.isNotBlank()) Text(motor.deskripsi)
            Text(motor.peringatan, color = MaterialTheme.colorScheme.secondary)
            HorizontalDivider()

            val draft = vm.draft
            when {
                motor.status != "TERSEDIA" -> Text("Motor sedang disewa", fontWeight = FontWeight.Bold)
                draft == null -> {
                    OutlinedButton(onClick = { pilihTanggal = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (tanggal.isEmpty()) "Pilih tanggal mulai" else "Mulai: $tanggal")
                    }
                    OutlinedTextField(durasi, { durasi = it }, Modifier.fillMaxWidth(),
                        label = { Text("Durasi (hari)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(alamat, { alamat = it }, Modifier.fillMaxWidth(),
                        label = { Text("Alamat antar") })
                    OutlinedTextField(catatan, { catatan = it }, Modifier.fillMaxWidth(),
                        label = { Text("Catatan (opsional)") })
                    Button(
                        onClick = { vm.simpan(tanggal, durasi, alamat, catatan) },
                        enabled = !vm.loading, modifier = Modifier.fillMaxWidth()
                    ) { Text("Buat pesanan") }
                }
                else -> {
                    Text("Estimasi: ${rupiah(draft.estimasi_harga)}", fontWeight = FontWeight.Bold)
                    Text("Harga akhir disepakati dengan pemilik.")
                    Button(
                        onClick = { vm.terkirim?.let { bukaWhatsApp(it.url) } ?: vm.kirim() },
                        enabled = !vm.loading, modifier = Modifier.fillMaxWidth()
                    ) { Text("Pesan via WhatsApp") }
                    vm.terkirim?.let { hasil ->
                        TextButton(onClick = {
                            context.getSystemService(ClipboardManager::class.java)
                                .setPrimaryClip(ClipData.newPlainText("Pesanan", hasil.pesan))
                        }) { Text("Salin pesan") }
                    }
                }
            }
            vm.error?.let { Text(it, fontWeight = FontWeight.Bold) }

            HorizontalDivider()
            Text("Ulasan", style = MaterialTheme.typography.titleMedium)
            if (motor.ulasan.isEmpty()) Text("Belum ada ulasan")
            motor.ulasan.forEach {
                Text("★ ${it.rating} · ${it.pengguna?.nama ?: "Penyewa"}\n${it.komentar}")
            }
        }
    }

    if (pilihTanggal) DatePickerDialog(
        onDismissRequest = { pilihTanggal = false },
        confirmButton = {
            TextButton(onClick = {
                kalender.selectedDateMillis?.let {
                    tanggal = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()
                }
                pilihTanggal = false
            }) { Text("Pilih") }
        }
    ) { DatePicker(state = kalender) }
}