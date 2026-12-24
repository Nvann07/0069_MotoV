package com.motov.app.ui.ulasan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
fun UlasanScreen(
    vm: UlasanViewModel,
    motorId: Int? = null,
    onKembali: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var bukaTambah by remember { mutableStateOf(false) }
    var ulasanEditTarget by remember { mutableStateOf<UlasanItem?>(null) }

    LaunchedEffect(motorId) { vm.initMotor(motorId) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Ulasan Pengguna",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f)
                )
                onKembali?.let {
                    TextButton(onClick = it) { Text("Kembali") }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassTextField(
                    value = vm.cari,
                    onValueChange = vm::ubahCari,
                    label = "Cari kata kunci ulasan...",
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                if (motorId != null) {
                    GlassButton(onClick = { bukaTambah = true }, modifier = Modifier.height(56.dp)) {
                        Text("Tulis", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Rating Filter Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf(null to "Semua", 5 to "5 ★", 4 to "4 ★", 3 to "3 ★", 2 to "2 ★", 1 to "1 ★")) { (valRating, labelRating) ->
                    GlassChip(
                        text = labelRating,
                        isSelected = vm.ratingFilter == valRating,
                        onClick = { vm.pilihRatingFilter(valRating) }
                    )
                }
            }
        }

        items(vm.daftar, key = { it.id }) { u ->
            KartuUlasan(
                ulasan = u,
                onEdit = { ulasanEditTarget = u },
                onHapus = { vm.hapus(u.id) }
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
                    vm.daftar.isEmpty() -> Text("Belum ada ulasan untuk opsi ini", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (bukaTambah && motorId != null) {
        DialogFormUlasan(
            title = "Tulis Ulasan",
            initialRating = 5,
            initialKomentar = "",
            onDismiss = { bukaTambah = false },
            onSimpan = { rating, komentar ->
                vm.tambah(motorId, rating, komentar) {
                    bukaTambah = false
                }
            }
        )
    }

    ulasanEditTarget?.let { u ->
        DialogFormUlasan(
            title = "Edit Ulasan",
            initialRating = u.rating,
            initialKomentar = u.komentar,
            onDismiss = { ulasanEditTarget = null },
            onSimpan = { rating, komentar ->
                vm.ubah(u.id, rating, komentar) {
                    ulasanEditTarget = null
                }
            }
        )
    }
}

@Composable
private fun KartuUlasan(
    ulasan: UlasanItem,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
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
                ulasan.pengguna?.nama ?: "Pengguna MOTOV",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "★ ".repeat(ulasan.rating),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE65100)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(ulasan.komentar, style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onEdit) { Text("Edit") }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = onHapus) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun DialogFormUlasan(
    title: String,
    initialRating: Int,
    initialKomentar: String,
    onDismiss: () -> Unit,
    onSimpan: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(initialRating) }
    var komentar by remember { mutableStateOf(initialKomentar) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = { onSimpan(rating, komentar) }) { Text("Simpan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pilih Rating Bintang", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { b ->
                        GlassChip(
                            text = "$b ★",
                            isSelected = rating == b,
                            onClick = { rating = b }
                        )
                    }
                }
                GlassTextField(
                    value = komentar,
                    onValueChange = { komentar = it },
                    label = "Komentar / Pengalaman Sewa",
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )
            }
        }
    )
}
