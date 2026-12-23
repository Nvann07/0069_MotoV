package com.motov.app.ui.auth



import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            error = "Email dan kata sandi wajib diisi"
            return
        }
        viewModelScope.launch {
            loading = true
            error = null
            try {
                role = repo.login(email.trim(), password)
            } catch (e: HttpException) {
                error = runCatching {
                    JSONObject(e.response()!!.errorBody()!!.string()).getString("message")
                }.getOrDefault("Login gagal")
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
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
}