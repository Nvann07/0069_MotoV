package com.motov.app.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.motov.app.R
import com.motov.app.ui.components.AuthLayout
import com.motov.app.ui.components.GlassButton
import com.motov.app.ui.components.GlassTextField

@Composable
fun LoginScreen(vm: AuthViewModel, onDaftar: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("PENYEWA") }
    var buka by remember { mutableStateOf(false) }

    AuthLayout {
        Text("MOTOV", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
        Text("Sewa motor, pesan lewat WhatsApp", color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(32.dp))

        // Dropdown role dengan style Liquid Glass
        Box(Modifier.fillMaxWidth()) {
            GlassTextField(
                value = if (role == "ADMIN") "Admin" else "Penyewa",
                onValueChange = {}, readOnly = true, label = "Masuk sebagai",
                trailingIcon = { Icon(painterResource(R.drawable.ic_arrow_down), "Pilih role") },
                modifier = Modifier.fillMaxWidth()
            )
            // Lapisan agar seluruh kolom bisa ditekan
            Box(Modifier.matchParentSize().clickable { buka = true })
            DropdownMenu(expanded = buka, onDismissRequest = { buka = false }) {
                listOf("PENYEWA" to "Penyewa", "ADMIN" to "Admin").forEach { (nilai, label) ->
                    DropdownMenuItem(text = { Text(label) }, onClick = { role = nilai; buka = false })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        GlassTextField(
            value = email, onValueChange = { email = it }, label = "Email",
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(12.dp))
        GlassTextField(
            value = password, onValueChange = { password = it }, label = "Kata sandi",
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        vm.error?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
        GlassButton(
            onClick = { vm.login(email, password, role) },
            enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (vm.loading) "Memproses..." else "Masuk", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onDaftar) { Text("Belum punya akun? Daftar") }
    }
}
