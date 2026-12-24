package com.motov.app.ui.pesanan

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassCard
import java.io.File

@Composable
fun BerkasSayaScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var daftarBerkas by remember { mutableStateOf(dapatkanDaftarBerkas(context)) }
    var berkasTerpilih by remember { mutableStateOf<File?>(null) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Berkas Saya",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onKembali) { Text("Kembali") }
        }

        Text(
            "Daftar file riwayat pesanan yang telah diekspor ke penyimpanan lokal",
            color = MaterialTheme.colorScheme.secondary
        )

        if (daftarBerkas.isEmpty()) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("Belum ada berkas ekspor", fontWeight = FontWeight.SemiBold)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(daftarBerkas, key = { it.name }) { file ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().clickable { berkasTerpilih = file },
                        backgroundColor = Color.White.copy(alpha = 0.94f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(file.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("${file.length() / 1024 + 1} KB", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            IconButton(onClick = {
                                file.delete()
                                daftarBerkas = dapatkanDaftarBerkas(context)
                            }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Hapus berkas", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    berkasTerpilih?.let { file ->
        val isiContent = remember(file) {
            try { file.readText() } catch (e: Exception) { "Gagal membaca berkas" }
        }
        AlertDialog(
            onDismissRequest = { berkasTerpilih = null },
            confirmButton = {
                GlassButton(onClick = { berkasTerpilih = null }) { Text("Tutup", fontWeight = FontWeight.Bold) }
            },
            title = { Text(file.name, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 350.dp).verticalScroll(rememberScrollState())
                ) {
                    Text(isiContent, style = MaterialTheme.typography.bodySmall)
                }
            }
        )
    }
}

private fun dapatkanDaftarBerkas(context: Context): List<File> {
    return context.filesDir.listFiles { file ->
        file.isFile && file.name.startsWith("pesanan_motov_") && file.name.endsWith(".txt")
    }?.sortedByDescending { it.lastModified() } ?: emptyList()
}
