package com.motov.app.ui.profil

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.GantiPasswordRequest
import com.motov.app.data.model.ProfilEditRequest
import com.motov.app.data.model.User
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class ProfilViewModel(private val api: ApiService) : ViewModel() {
    var user by mutableStateOf<User?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var pesanSukses by mutableStateOf<String?>(null)
        private set

    fun muat() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                user = api.me()
            } catch (e: Exception) {
                error = "Gagal memuat profil"
            } finally {
                loading = false
            }
        }
    }

    fun ubahProfil(nama: String, noWa: String) {
        viewModelScope.launch {
            loading = true
            error = null
            pesanSukses = null
            try {
                user = api.ubahProfil(ProfilEditRequest(nama.trim(), noWa.trim()))
                pesanSukses = "Profil berhasil diperbarui"
            } catch (e: HttpException) {
                error = runCatching {
                    JSONObject(e.response()!!.errorBody()!!.string()).getString("message")
                }.getOrDefault("Gagal memperbarui profil")
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
            }
        }
    }

    fun gantiPassword(passwordLama: String, passwordBaru: String, onSuccess: () -> Unit) {
        if (passwordLama.isBlank() || passwordBaru.isBlank()) {
            error = "Semua bidang kata sandi wajib diisi"
            return
        }
        if (passwordBaru.length < 8) {
            error = "Kata sandi baru minimal 8 karakter"
            return
        }
        viewModelScope.launch {
            loading = true
            error = null
            pesanSukses = null
            try {
                api.ubahPassword(GantiPasswordRequest(passwordLama, passwordBaru))
                pesanSukses = "Kata sandi berhasil diubah"
                onSuccess()
            } catch (e: HttpException) {
                error = runCatching {
                    JSONObject(e.response()!!.errorBody()!!.string()).getString("message")
                }.getOrDefault("Gagal mengubah kata sandi")
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
            }
        }
    }

    fun bersihkanPesan() {
        error = null
        pesanSukses = null
    }
}
