package com.motov.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.motov.app.data.model.RegisterRequest
import com.motov.app.ui.components.AuthLayout
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassTextField

@Composable
private fun Isian(
    value: String, label: String, onChange: (String) -> Unit,
    type: KeyboardType = KeyboardType.Text
) {
    GlassTextField(
        value = value, onValueChange = onChange, label = label,
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        keyboardOptions = KeyboardOptions(keyboardType = type),
        visualTransformation = if (type == KeyboardType.Password) PasswordVisualTransformation()
        else VisualTransformation.None
    )
}

@Composable
fun RegisterScreen(vm: AuthViewModel, onMasuk: () -> Unit, onRegistered: () -> Unit) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var wa by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var konfirmasi by remember { mutableStateOf("") }
    var setuju by rememberSaveable { mutableStateOf(false) }
    var lihatSyarat by rememberSaveable { mutableStateOf(false) }

    AuthLayout {
        Text("Daftar", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(20.dp))
        Isian(nama, "Nama lengkap", { nama = it })
        Isian(email, "Email", { email = it }, KeyboardType.Email)
        Isian(wa, "Nomor WhatsApp", { wa = it }, KeyboardType.Phone)
        Isian(password, "Kata sandi", { password = it }, KeyboardType.Password)
        Isian(konfirmasi, "Ulangi kata sandi", { konfirmasi = it }, KeyboardType.Password)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = setuju, onCheckedChange = { setuju = it })
            TextButton(onClick = { lihatSyarat = true }) { Text("Saya setuju syarat dan ketentuan") }
        }
        vm.error?.let { Text(it, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(16.dp))
        GlassButton(
            onClick = {
                vm.register(
                    RegisterRequest(nama.trim(), email.trim(), wa.trim(), password, konfirmasi, setuju),
                    onSuccess = onRegistered
                )
            },
            enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text(if (vm.loading) "Memproses..." else "Daftar", fontWeight = FontWeight.Bold) }
        TextButton(onClick = onMasuk) { Text("Sudah punya akun? Masuk") }
    }

    if (lihatSyarat) AlertDialog(
        onDismissRequest = { lihatSyarat = false },
        confirmButton = { TextButton(onClick = { lihatSyarat = false }) { Text("Tutup") } },
        title = { Text("Syarat dan ketentuan") },
        text = {
            Text("MOTOV tidak memproses pembayaran dan tidak bertanggung jawab atas kesepakatan " +
                    "penyewa dan pemilik. Data pribadi Anda dipakai untuk akun dan pemesanan, " +
                    "sesuai UU Pelindungan Data Pribadi.")
        }
    )
}
