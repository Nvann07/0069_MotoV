package com.motov.app.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.motov.app.ui.components.AuthLayout

@Composable
fun LoginScreen(vm: AuthViewModel, onDaftar: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val bentuk = RoundedCornerShape(16.dp)
    var role by rememberSaveable { mutableStateOf("PENYEWA") }
    var buka by remember { mutableStateOf(false) }

    AuthLayout {
        Text("MOTOV", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
        Text("Sewa motor, pesan lewat WhatsApp", color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(32.dp))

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
        }   // Button ditutup di sini

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onDaftar) {
            Text("Belum punya akun? Daftar")

            Box(Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { buka = true }, shape = bentuk,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Masuk sebagai: ${if (role == "ADMIN") "Admin" else "Penyewa"} ▾")
                }
                DropdownMenu(expanded = buka, onDismissRequest = { buka = false }) {
                    listOf("PENYEWA" to "Penyewa", "ADMIN" to "Admin").forEach { (nilai, label) ->
                        DropdownMenuItem(text = { Text(label) }, onClick = { role = nilai; buka = false })
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }   // tutup AuthLayout
}       // tutup LoginScreen