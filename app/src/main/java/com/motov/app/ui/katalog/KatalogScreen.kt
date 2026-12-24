package com.motov.app.ui.katalog

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.motov.app.data.model.Motor
import com.motov.app.ui.components.*
import com.motov.app.ui.theme.*
import com.motov.app.util.formatFotoUrl
import java.text.NumberFormat
import java.util.Locale

@Composable
fun KatalogScreen(
    vm: KatalogViewModel,
    onKeluar: () -> Unit,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var bukaFilter by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.muat() }
    LaunchedEffect(vm.sesiHabis) { if (vm.sesiHabis) onKeluar() }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    "Katalog Motor",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                Text("Pilih motor impianmu", color = MaterialTheme.colorScheme.secondary)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = vm.cari,
                    onValueChange = vm::ubahCari,
                    label = "Cari nama atau merek...",
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                GlassButton(
                    onClick = { bukaFilter = true },
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Filter", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))

            // Quick type filters
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(null to "Semua", "matic" to "Matic", "bebek" to "Bebek", "sport" to "Sport")) { (nilai, label) ->
                    GlassChip(
                        text = label,
                        isSelected = vm.tipe == nilai,
                        onClick = { vm.pilihTipe(nilai) }
                    )
                }
            }
        }

        items(vm.daftar, key = { it.id }) { motor ->
            KartuMotor(motor, Modifier.clickable { onPilih(motor.id) })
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
                    vm.daftar.isEmpty() -> Text("Motor tidak ditemukan", fontWeight = FontWeight.SemiBold)
                    vm.adaLagi -> TextButton(onClick = { vm.muat(lanjut = true) }) {
                        Text("Muat lebih banyak", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (bukaFilter) {
        DialogFilterKatalog(
            vm = vm,
            onDismiss = { bukaFilter = false }
        )
    }
}

@Composable
private fun DialogFilterKatalog(
    vm: KatalogViewModel,
    onDismiss: () -> Unit
) {
    var tempMerek by remember { mutableStateOf(vm.merek ?: "") }
    var tempTipe by remember { mutableStateOf(vm.tipe) }
    var tempStatus by remember { mutableStateOf(vm.statusFilter) }
    var tempHargaMin by remember { mutableStateOf(vm.hargaMin?.toString() ?: "") }
    var tempHargaMax by remember { mutableStateOf(vm.hargaMax?.toString() ?: "") }
    var tempUrut by remember { mutableStateOf(vm.urut) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = {
                vm.aturFilter(
                    merekInput = tempMerek,
                    tipeInput = tempTipe,
                    statusInput = tempStatus,
                    minInput = tempHargaMin.toIntOrNull(),
                    maxInput = tempHargaMax.toIntOrNull(),
                    urutInput = tempUrut
                )
                onDismiss()
            }) { Text("Terapkan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = {
                vm.risetFilter()
                onDismiss()
            }) { Text("Reset") }
        },
        title = { Text("Filter & Pengurutan", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Merek", fontWeight = FontWeight.Bold)
                GlassTextField(
                    value = tempMerek,
                    onValueChange = { tempMerek = it },
                    label = "Contoh: Honda, Yamaha",
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Status Motor", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "Semua", "TERSEDIA" to "Tersedia", "DISEWA" to "Disewa").forEach { (valStatus, labelStatus) ->
                        GlassChip(
                            text = labelStatus,
                            isSelected = tempStatus == valStatus,
                            onClick = { tempStatus = valStatus }
                        )
                    }
                }

                Text("Tipe Motor", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "Semua", "matic" to "Matic", "bebek" to "Bebek", "sport" to "Sport").forEach { (valTipe, labelTipe) ->
                        GlassChip(
                            text = labelTipe,
                            isSelected = tempTipe == valTipe,
                            onClick = { tempTipe = valTipe }
                        )
                    }
                }

                Text("Rentang Harga / Hari (Rp)", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassTextField(
                        value = tempHargaMin,
                        onValueChange = { tempHargaMin = it },
                        label = "Harga Min",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    GlassTextField(
                        value = tempHargaMax,
                        onValueChange = { tempHargaMax = it },
                        label = "Harga Max",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Urutkan Berdasarkan", fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "terbaru" to "Terbaru",
                        "termurah" to "Harga Termurah",
                        "termahal" to "Harga Termahal",
                        "rating" to "Rating Tertinggi"
                    ).forEach { (valUrut, labelUrut) ->
                        GlassChip(
                            text = labelUrut,
                            isSelected = tempUrut == valUrut,
                            onClick = { tempUrut = valUrut },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun KartuMotor(motor: Motor, modifier: Modifier = Modifier) {
    val harga = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(motor.harga_per_hari)
    val tersedia = motor.status == "TERSEDIA"
    val fotoUrl = formatFotoUrl(motor.foto_path)

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Box {
            if (fotoUrl != null) {
                AsyncImage(
                    model = fotoUrl,
                    contentDescription = motor.nama,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(AbuMuda, RoundedCornerShape(16.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(Color(0xFFEFEFEF), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_motor),
                        contentDescription = motor.nama,
                        modifier = Modifier.size(80.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .padding(10.dp)
                    .align(Alignment.TopStart),
                color = if (tersedia) Color(0xFF2E7D32) else Hitam,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    if (tersedia) "● Tersedia" else "● Disewa",
                    Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    color = Putih,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(motor.nama, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("${motor.merek} · ${motor.tipe} · ★ ${motor.rating}", color = AbuTua)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Rp$harga/hari", Modifier.weight(1f), fontWeight = FontWeight.Black, style = MaterialTheme.typography.titleMedium)
            Text("📍 ${motor.lokasi ?: "Batang"}", style = MaterialTheme.typography.bodySmall, color = AbuTua)
        }
    }
}
