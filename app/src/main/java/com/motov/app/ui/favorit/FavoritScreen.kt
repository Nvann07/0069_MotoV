package com.motov.app.ui.favorit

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.motov.app.data.model.FavoritItem
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import com.motov.app.ui.components.GlassChip
import com.motov.app.ui.components.GlassTextField
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FavoritScreen(
    vm: FavoritViewModel,
    onPilihMotor: (Int) -> Unit,
    onCariMotor: () -> Unit,
    modifier: Modifier = Modifier
) {
    var favoritEditTarget by remember { mutableStateOf<FavoritItem?>(null) }

    LaunchedEffect(Unit) { vm.muat() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Text(
                    "Motor Favorit Saya",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                Text("Daftar motor impian yang disimpan", color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(14.dp))
                GlassTextField(
                    value = vm.cari,
                    onValueChange = vm::ubahCari,
                    label = "Cari favorit...",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        items(vm.daftar, key = { it.id }) { item ->
            KartuFavorit(
                item = item,
                onClick = { item.motor?.let { onPilihMotor(it.id) } },
                onEdit = { favoritEditTarget = item },
                onHapus = { vm.hapus(item.id) }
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
                        Text("Belum ada favorit disimpan", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(12.dp))
                        GlassButton(onClick = onCariMotor) {
                            Text("Cari Motor Sekarang", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    favoritEditTarget?.let { item ->
        DialogEditFavorit(
            item = item,
            onDismiss = { favoritEditTarget = null },
            onSimpan = { catatan, label ->
                vm.ubah(item.id, catatan, label) {
                    favoritEditTarget = null
                }
            }
        )
    }
}

@Composable
private fun KartuFavorit(
    item: FavoritItem,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    val motor = item.motor
    val harga = motor?.let { NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(it.harga_per_hari) } ?: "0"

    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = motor?.foto_path,
                contentDescription = motor?.nama ?: "Motor",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(90.dp).background(AbuMuda, RoundedCornerShape(14.dp))
            )
            Column(Modifier.weight(1f)) {
                item.label?.let {
                    if (it.isNotBlank()) {
                        GlassChip(text = it, isSelected = true, onClick = {}, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
                Text(motor?.nama ?: "Motor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Rp$harga/hari", color = AbuTua, style = MaterialTheme.typography.bodyMedium)
                item.catatan?.let {
                    if (it.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Catatan: $it", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onEdit) { Text("Ubah Catatan") }
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = onHapus) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun DialogEditFavorit(
    item: FavoritItem,
    onDismiss: () -> Unit,
    onSimpan: (String?, String?) -> Unit
) {
    var catatan by remember { mutableStateOf(item.catatan ?: "") }
    var label by remember { mutableStateOf(item.label ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            GlassButton(onClick = { onSimpan(catatan, label) }) { Text("Simpan", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        title = { Text("Ubah Catatan Favorit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = "Label (misal: Impian, Liburan)",
                    modifier = Modifier.fillMaxWidth()
                )
                GlassTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = "Catatan pribadi",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}
