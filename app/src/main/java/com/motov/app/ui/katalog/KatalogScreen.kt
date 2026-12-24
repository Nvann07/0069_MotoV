package com.motov.app.ui.katalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.motov.app.data.model.Motor
import com.motov.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun KatalogScreen(
    vm: KatalogViewModel,
    onKeluar: () -> Unit,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { vm.muat() }
    LaunchedEffect(vm.sesiHabis) { if (vm.sesiHabis) onKeluar() }

    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Katalog", Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                TextButton(onClick = onKeluar) { Text("Keluar") }
            }
            OutlinedTextField(
                value = vm.cari, onValueChange = vm::ubahCari, singleLine = true,
                label = { Text("Cari nama atau merek") },
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null to "Semua", "matic" to "Matic", "bebek" to "Bebek", "sport" to "Sport")
                    .forEach { (nilai, label) ->
                        FilterChip(selected = vm.tipe == nilai, onClick = { vm.pilihTipe(nilai) },
                            label = { Text(label) })
                    }
            }
        }
        items(vm.daftar, key = { it.id }) { motor ->
            KartuMotor(motor, Modifier.clickable { onPilih(motor.id) })
        }
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                when {
                    vm.loading -> CircularProgressIndicator()
                    vm.error != null -> {
                        Text(vm.error!!)
                        TextButton(onClick = { vm.muat() }) { Text("Coba lagi") }
                    }
                    vm.daftar.isEmpty() -> Text("Motor tidak ditemukan")
                    vm.adaLagi -> TextButton(onClick = { vm.muat(lanjut = true) }) { Text("Muat lebih banyak") }
                }
            }
        }
    }
}

@Composable
private fun KartuMotor(motor: Motor, modifier: Modifier = Modifier) {
    val harga = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(motor.harga_per_hari)
    val tersedia = motor.status == "TERSEDIA"

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AbuLatar)
    ) {
        AsyncImage(
            model = motor.foto_path, contentDescription = motor.nama,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(180.dp).background(AbuMuda)
        )
        Column(Modifier.padding(16.dp)) {
            Text(motor.nama, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("${motor.merek} · ${motor.tipe} · ★ ${motor.rating}", color = AbuTua)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Rp$harga/hari", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Surface(color = if (tersedia) Hitam else AbuMuda, shape = RoundedCornerShape(50)) {
                    Text(
                        if (tersedia) "Tersedia" else "Disewa",
                        Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = if (tersedia) Putih else Hitam,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}