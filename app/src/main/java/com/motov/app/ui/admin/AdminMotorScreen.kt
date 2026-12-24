package com.motov.app.ui.admin

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.motov.app.R
import com.motov.app.data.model.MotorAdminItem
import com.motov.app.ui.components.*
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import com.motov.app.ui.theme.Putih
import com.motov.app.util.formatFotoUrl
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AdminMotorScreen(
    vm: AdminViewModel,
    onTambahMotor: () -> Unit,
    onEditMotor: (MotorAdminItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var errorDialogMessage by remember { mutableStateOf<String?>(null) }
    var gantiStatusTarget by remember { mutableStateOf<MotorAdminItem?>(null) }

    LaunchedEffect(Unit) { vm.muatMotorAdmin() }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Kelola Armada Motor",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black
                            )
                            Text("Kelola seluruh unit kendaraan & statusnya", color = MaterialTheme.colorScheme.secondary)
                        }
                        GlassButton(onClick = onTambahMotor) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tambah Motor", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    GlassTextField(
                        value = vm.cariMotor,
                        onValueChange = vm::ubahCariMotor,
                        label = "Cari nama, merek, atau pemilik...",
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(null to "Semua", "TERSEDIA" to "Tersedia", "DISEWA" to "Disewa", "NONAKTIF" to "Nonaktif")) { (vStatus, lStatus) ->
                            GlassChip(
                                text = lStatus,
                                isSelected = vm.statusMotorFilter == vStatus,
                                onClick = { vm.pilihStatusMotorFilter(vStatus) }
                            )
                        }
                    }
                }
            }

            items(vm.daftarMotor, key = { it.id }) { motor ->
                KartuMotorAdmin(
                    motor = motor,
                    onEdit = { onEditMotor(motor) },
                    onGantiStatus = { gantiStatusTarget = motor },
                    onHapus = {
                        vm.hapusMotor(motor.id) { msg ->
                            errorDialogMessage = msg
                        }
                    }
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
                            GlassButton(onClick = { vm.muatMotorAdmin() }) { Text("Coba lagi") }
                        }
                        vm.daftarMotor.isEmpty() -> Text("Tidak ada data motor", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // Dialog Ganti Status
    gantiStatusTarget?.let { motor ->
        AlertDialog(
            onDismissRequest = { gantiStatusTarget = null },
            confirmButton = {
                GlassButton(onClick = { gantiStatusTarget = null }) { Text("Tutup", fontWeight = FontWeight.Bold) }
            },
            title = { Text("Ganti Status: ${motor.nama}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("TERSEDIA" to "Tersedia", "DISEWA" to "Disewa", "NONAKTIF" to "Nonaktif").forEach { (vStat, lStat) ->
                        GlassChip(
                            text = lStat,
                            isSelected = motor.status == vStat,
                            onClick = {
                                vm.gantiStatusMotor(motor.id, vStat)
                                gantiStatusTarget = null
                                Toast.makeText(context, "Status diubah ke $lStat", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        )
    }

    // Dialog Rejection Error Hapus Motor
    errorDialogMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorDialogMessage = null },
            confirmButton = {
                GlassButton(onClick = { errorDialogMessage = null }) { Text("Paham", fontWeight = FontWeight.Bold) }
            },
            title = { Text("Hapus Motor Ditolak", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
            text = { Text(msg) }
        )
    }
}

@Composable
private fun KartuMotorAdmin(
    motor: MotorAdminItem,
    onEdit: () -> Unit,
    onGantiStatus: () -> Unit,
    onHapus: () -> Unit
) {
    val harga = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(motor.harga_per_hari)
    val colorBadge = when (motor.status) {
        "TERSEDIA" -> Color(0xFF2E7D32)
        "DISEWA" -> Color(0xFF1976D2)
        else -> Color.Gray
    }
    val fotoUrl = formatFotoUrl(motor.foto_path)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color.White.copy(alpha = 0.94f)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (fotoUrl != null) {
                AsyncImage(
                    model = fotoUrl,
                    contentDescription = motor.nama,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(90.dp).background(AbuMuda, RoundedCornerShape(14.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(Color(0xFFEFEFEF), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_motor),
                        contentDescription = motor.nama,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Surface(color = colorBadge, shape = RoundedCornerShape(50)) {
                    Text(
                        motor.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = Putih,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(motor.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("${motor.merek} · Rp$harga/hari", color = AbuTua, style = MaterialTheme.typography.bodyMedium)
                Text("Pemilik: ${motor.pemilik?.nama ?: "-"}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onGantiStatus) { Text("Status") }
            TextButton(onClick = onEdit) { Text("Ubah") }
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = onHapus) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
        }
    }
}
