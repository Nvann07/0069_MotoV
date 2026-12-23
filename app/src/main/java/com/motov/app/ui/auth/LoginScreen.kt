package com.motov.app.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun LoginScreen(vm: AuthViewModel, onDaftar: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("PENYEWA") }
    var buka by remember { mutableStateOf(false) }
    val bentuk = RoundedCornerShape(16.dp)

    AuthLayout {
        Text("MOTOV", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
        Text("Sewa motor, pesan lewat WhatsApp", color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(32.dp))

        // Dropdown role
        Box(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = if (role == "ADMIN") "Admin" else "Penyewa",
                onValueChange = {}, readOnly = true, label = { Text("Masuk sebagai") },
                trailingIcon = { Icon(painterResource(R.drawable.ic_arrow_down), "Pilih role") },
                shape = bentuk, modifier = Modifier.fillMaxWidth()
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

        OutlinedTextField(
            value = email, onValueChange = { email = it }, label = { Text("Email") },
            singleLine = true, shape = bentuk, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it }, label = { Text("Kata sandi") },
            singleLine = true, shape = bentuk, modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        vm.error?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { vm.login(email, password, role) },
            enabled = !vm.loading,
            shape = bentuk,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (vm.loading) "Memproses..." else "Masuk")
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onDaftar) { Text("Belum punya akun? Daftar") }
    }
}