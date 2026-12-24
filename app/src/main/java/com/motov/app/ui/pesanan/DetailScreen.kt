package com.motov.app.ui.pesanan

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import com.motov.app.ui.components.GlassChip
import com.motov.app.ui.theme.AbuMuda
import com.motov.app.ui.theme.AbuTua
import com.motov.app.ui.theme.Hitam
import com.motov.app.util.formatFotoUrl
import java.text.NumberFormat
import java.util.Locale

private fun rupiah(nilai: Int) =
    "Rp" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nilai)

@Composable
fun DetailScreen(
    vm: DetailViewModel,
    onKembali: () -> Unit,
    onKeluar: () -> Unit,
    onPesanSekarang: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isFavorit by remember { mutableStateOf(false) }

    LaunchedEffect(vm.sesiHabis) { if (vm.sesiHabis) onKeluar() }

    val motor = vm.motor
    val fotoUrl = formatFotoUrl(motor?.foto_path)

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 90.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                if (fotoUrl != null) {
                    AsyncImage(
                        model = fotoUrl,
                        contentDescription = motor?.nama ?: "Motor",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().background(AbuMuda)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFEFEFEF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_motor),
                            contentDescription = motor?.nama ?: "Motor",
                            modifier = Modifier.size(100.dp)
                        )
                    }
                }

                // Navigation Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onKembali,
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.85f))
                    ) {
                        Text("←", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    }

                    IconButton(
                        onClick = {
                            isFavorit = !isFavorit
                            Toast.makeText(
                                context,
                                if (isFavorit) "Ditambahkan ke Favorit ❤️" else "Dihapus dari Favorit",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.85f))
                    ) {
                        Text(if (isFavorit) "❤️" else "🤍", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (motor == null) {
                    if (vm.loading) CircularProgressIndicator(color = Hitam, modifier = Modifier.align(Alignment.CenterHorizontally))
                    else {
                        Text(vm.error ?: "Gagal memuat detail motor", fontWeight = FontWeight.Bold)
                        GlassButton(onClick = { vm.muat() }) { Text("Coba lagi") }
                    }
                } else {
                    // Header Info
                    Column {
                        Text("${motor.nama} (${motor.tahun})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("★ ${motor.rating} (${motor.ulasan.size} Ulasan)", color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Text("· ${motor.merek} · ${motor.tipe}", color = AbuTua)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("${rupiah(motor.harga_per_hari)}/hari", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    }

                    // Chips Spesifikasi
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlassChip(text = "${motor.cc} cc", onClick = {})
                        GlassChip(text = motor.transmisi, onClick = {})
                        GlassChip(text = motor.warna, onClick = {})
                        GlassChip(text = "📍 ${motor.lokasi}", onClick = {})
                    }

                    // Deskripsi & Pemilik
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = Color.White.copy(alpha = 0.94f)
                    ) {
                        Text("Deskripsi & Pemilik", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Pemilik: ${motor.pemilik?.nama ?: "-"}", fontWeight = FontWeight.SemiBold)
                        if (motor.deskripsi.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(motor.deskripsi, style = MaterialTheme.typography.bodyMedium, color = AbuTua)
                        }
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Status: ${if (motor.status == "TERSEDIA") "Tersedia (Perlu konfirmasi ke pemilik)" else "Sedang Disewa"}",
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                        }
                    }

                    // Ulasan Penyewa
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Ulasan Penyewa (${motor.ulasan.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        if (motor.ulasan.isEmpty()) {
                            Text("Belum ada ulasan untuk motor ini", color = AbuTua, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            motor.ulasan.forEach { u ->
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    backgroundColor = Color.White.copy(alpha = 0.94f)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(u.pengguna?.nama ?: "Penyewa", fontWeight = FontWeight.Bold)
                                        Text("★ ${u.rating}", fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(u.komentar, style = MaterialTheme.typography.bodySmall, color = AbuTua)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Button "Pesan Sekarang"
        motor?.let { m ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 16.dp,
                border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.08f))
            ) {
                Box(Modifier.padding(16.dp)) {
                    GlassButton(
                        onClick = { onPesanSekarang(m.id) },
                        enabled = m.status == "TERSEDIA",
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(
                            if (m.status == "TERSEDIA") "Pesan Sekarang" else "Motor Sedang Disewa",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
