package com.motov.app.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.motov.app.R
import com.motov.app.data.model.MotorAdminItem
import com.motov.app.data.model.MotorRequest
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import com.motov.app.ui.components.GlassChip
import com.motov.app.ui.components.GlassTextField
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormMotorScreen(
    vm: AdminViewModel,
    motorEdit: MotorAdminItem? = null,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fotoUrl by remember { mutableStateOf(motorEdit?.foto_path ?: "") }
    var nama by remember { mutableStateOf(motorEdit?.nama ?: "") }
    var merek by remember { mutableStateOf(motorEdit?.merek ?: "") }
    var tipe by remember { mutableStateOf(motorEdit?.tipe ?: "matic") }
    var tahunText by remember { mutableStateOf(motorEdit?.tahun?.toString() ?: "2024") }
    var ccText by remember { mutableStateOf(motorEdit?.cc?.toString() ?: "110") }
    var transmisi by remember { mutableStateOf(motorEdit?.transmisi ?: "Otomatis") }
    var warna by remember { mutableStateOf(motorEdit?.warna ?: "Hitam") }
    var deskripsi by remember { mutableStateOf(motorEdit?.deskripsi ?: "") }
    var lokasi by remember { mutableStateOf(motorEdit?.lokasi ?: "Batang") }
    var hargaText by remember { mutableStateOf(motorEdit?.harga_per_hari?.toString() ?: "75000") }
    var status by remember { mutableStateOf(motorEdit?.status ?: "TERSEDIA") }
    var pemilikIdSelected by remember { mutableStateOf(motorEdit?.pemilik_id ?: 0) }

    var bukaDropdownPemilik by remember { mutableStateOf(false) }
    var isImageError by remember { mutableStateOf(false) }
    var isImageLoading by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (vm.daftarPemilik.isEmpty()) {
            vm.muatPemilik()
        }
    }

    LaunchedEffect(vm.daftarPemilik) {
        if (pemilikIdSelected == 0 && vm.daftarPemilik.isNotEmpty()) {
            pemilikIdSelected = vm.daftarPemilik.first().id
        }
    }

    val pemilikTerpilih = vm.daftarPemilik.find { it.id == pemilikIdSelected }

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
                if (motorEdit == null) "Tambah Motor Baru" else "Edit Data Motor",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black
            )
        }

        // --- Live Preview Foto Motor ---
        Text("Foto Motor (Live Preview)", fontWeight = FontWeight.Bold)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Color.White.copy(alpha = 0.94f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(AbuMuda, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (fotoUrl.isBlank()) {
                    Text("Tempelkan link URL foto motor di bawah", color = AbuTua)
                } else {
                    AsyncImage(
                        model = fotoUrl,
                        contentDescription = "Pratinjau Foto Motor",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        onLoading = { isImageLoading = true; isImageError = false },
                        onSuccess = { isImageLoading = false; isImageError = false },
                        onError = { isImageLoading = false; isImageError = true }
                    )
                    if (isImageLoading) {
                        CircularProgressIndicator(color = Color.Black)
                    }
                    if (isImageError) {
                        Text(
                            "Gambar tidak dapat dimuat, pastikan link mengarah langsung ke file gambar.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            GlassTextField(
                value = fotoUrl,
                onValueChange = { fotoUrl = it; isImageError = false; localError = null },
                label = "URL Foto Motor",
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Salin link gambar (direct URL) dari browser lalu tempel di sini.",
                style = MaterialTheme.typography.bodySmall,
                color = AbuTua
            )
        }

        Text("Informasi Kendaraan", fontWeight = FontWeight.Bold)

        // Dropdown Pemilik
        Box(Modifier.fillMaxWidth()) {
            GlassTextField(
                value = pemilikTerpilih?.nama ?: "Pilih Pemilik Motor",
                onValueChange = {},
                readOnly = true,
                label = "Pemilik Motor",
                trailingIcon = { Icon(painterResource(R.drawable.ic_arrow_down), "Pilih pemilik") },
                modifier = Modifier.fillMaxWidth()
            )
            Box(Modifier.matchParentSize().clickable { bukaDropdownPemilik = true })
            DropdownMenu(expanded = bukaDropdownPemilik, onDismissRequest = { bukaDropdownPemilik = false }) {
                vm.daftarPemilik.forEach { p ->
                    DropdownMenuItem(
                        text = { Text("${p.nama} (${p.no_wa})") },
                        onClick = { pemilikIdSelected = p.id; bukaDropdownPemilik = false }
                    )
                }
            }
        }

        GlassTextField(value = nama, onValueChange = { nama = it }, label = "Nama Motor (misal: Honda Vario 125)", modifier = Modifier.fillMaxWidth())
        GlassTextField(value = merek, onValueChange = { merek = it }, label = "Merek (Honda, Yamaha, Suzuki)", modifier = Modifier.fillMaxWidth())

        Text("Tipe Motor", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("matic" to "Matic", "bebek" to "Bebek", "sport" to "Sport").forEach { (valTipe, labelTipe) ->
                GlassChip(
                    text = labelTipe,
                    isSelected = tipe == valTipe,
                    onClick = { tipe = valTipe }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(
                value = tahunText, onValueChange = { tahunText = it }, label = "Tahun",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            GlassTextField(
                value = ccText, onValueChange = { ccText = it }, label = "Kapasitas (cc)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassTextField(value = transmisi, onValueChange = { transmisi = it }, label = "Transmisi", modifier = Modifier.weight(1f))
            GlassTextField(value = warna, onValueChange = { warna = it }, label = "Warna", modifier = Modifier.weight(1f))
        }

        GlassTextField(value = lokasi, onValueChange = { lokasi = it }, label = "Lokasi Kendaraan", modifier = Modifier.fillMaxWidth())
        GlassTextField(
            value = hargaText, onValueChange = { hargaText = it }, label = "Harga Sewa / Hari (Rp)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        GlassTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = "Deskripsi (Opsional)", singleLine = false, modifier = Modifier.fillMaxWidth())

        Text("Status Motor", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("TERSEDIA" to "Tersedia", "DISEWA" to "Disewa", "NONAKTIF" to "Nonaktif").forEach { (valStatus, labelStatus) ->
                GlassChip(
                    text = labelStatus,
                    isSelected = status == valStatus,
                    onClick = { status = valStatus }
                )
            }
        }

        (localError ?: vm.error)?.let {
            Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        GlassButton(
            onClick = {
                if (fotoUrl.isNotBlank() && !fotoUrl.startsWith("http://") && !fotoUrl.startsWith("https://")) {
                    localError = "URL foto harus diawali http:// atau https://"
                    return@GlassButton
                }
                val req = MotorRequest(
                    pemilik_id = pemilikIdSelected,
                    nama = nama.trim(),
                    merek = merek.trim(),
                    tipe = tipe,
                    tahun = tahunText.toIntOrNull() ?: 2024,
                    cc = ccText.toIntOrNull() ?: 110,
                    transmisi = transmisi.trim(),
                    warna = warna.trim(),
                    deskripsi = deskripsi.trim(),
                    lokasi = lokasi.trim(),
                    harga_per_hari = hargaText.toIntOrNull() ?: 75000,
                    status = status,
                    foto_path = fotoUrl.trim().ifEmpty { null }
                )
                vm.simpanMotor(
                    editId = motorEdit?.id,
                    req = req,
                    onSuccess = onKembali,
                    onError = { localError = it }
                )
            },
            enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (vm.loading) "Memproses..." else "Simpan Kendaraan", fontWeight = FontWeight.Bold)
        }
    }
}
