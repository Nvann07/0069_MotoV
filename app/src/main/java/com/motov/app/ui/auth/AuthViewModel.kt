package com.motov.app.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.RegisterRequest
import com.motov.app.data.repository.AuthRepository
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    var role by mutableStateOf<String?>(null)
        private set
    var checking by mutableStateOf(true)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            role = repo.role()
            checking = false
        }
    }

    fun clearError() {
        error = null
    }

    fun login(email: String, password: String, dipilih: String) {
        if (email.isBlank() || password.isBlank()) {
            error = "Email dan kata sandi wajib diisi"
            return
        }
        kirim {
            val asli = repo.login(email.trim(), password)
            if (asli == dipilih) {
                asli
            } else {
                repo.logout()
                error = "Akun ini bukan akun ${dipilih.lowercase()}"
                null
            }
        }
    }

    fun register(data: RegisterRequest, onSuccess: () -> Unit) {
        val namaClean = data.nama.trim()
        val emailClean = data.email.trim().lowercase()
        val isNamaValid = namaClean.matches(Regex("^[a-zA-Z\\s]+$"))
        val isEmailValid = emailClean.endsWith("@gmail.com")
        val isPasswordValid = data.password.length >= 8 && data.password.any { it.isLetter() } && data.password.any { it.isDigit() }

        error = when {
            data.nama.isBlank() || data.email.isBlank() || data.no_wa.isBlank() -> "Semua isian wajib diisi"
            !isNamaValid -> "Nama lengkap tidak boleh mengandung simbol atau angka"
            !isEmailValid -> "Email harus menggunakan alamat @gmail.com"
            !isPasswordValid -> "Kata sandi minimal 8 karakter dan harus mengandung kombinasi huruf dan angka"
            data.password != data.konfirmasi_password -> "Konfirmasi kata sandi tidak sama"
            !data.setuju_syarat -> "Setujui syarat dan ketentuan dahulu"
            else -> null
        }
        if (error == null) {
            if (loading) return
            loading = true
            error = null
            viewModelScope.launch {
                try {
                    repo.register(data)
                    onSuccess()
                } catch (e: HttpException) {
                    error = runCatching {
                        JSONObject(e.response()!!.errorBody()!!.string()).getString("message")
                    }.getOrDefault("Permintaan gagal")
                } catch (e: IOException) {
                    error = "Tidak dapat terhubung ke server"
                } finally {
                    loading = false
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                repo.logout()
            } catch (e: IOException) {
                // Sesi lokal tetap dihapus
            }
            role = null
        }
    }

    private fun kirim(aksi: suspend () -> String?) {
        if (loading) return
        loading = true
        error = null
        viewModelScope.launch {
            try {
                role = aksi()
            } catch (e: HttpException) {
                error = runCatching {
                    JSONObject(e.response()!!.errorBody()!!.string()).getString("message")
                }.getOrDefault("Permintaan gagal")
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
            }
        }
    }
}
