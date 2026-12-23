package com.motov.app.ui.pesanan


import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.*
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class DetailViewModel(private val api: ApiService, private val id: Int) : ViewModel() {
    var motor by mutableStateOf<MotorDetail?>(null)
        private set
    var draft by mutableStateOf<Pesanan?>(null)
        private set
    var terkirim by mutableStateOf<KirimResponse?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var sesiHabis by mutableStateOf(false)
        private set

    init { muat() }

    fun muat() = jalankan { motor = api.detailMotor(id) }

    fun simpan(tanggal: String, durasi: String, alamat: String, catatan: String) {
        val hari = durasi.toIntOrNull()
        if (tanggal.isBlank() || hari == null || hari < 1 || alamat.isBlank()) {
            error = "Tanggal, durasi, dan alamat wajib diisi"
            return
        }
        jalankan { draft = api.buatPesanan(PesananRequest(id, tanggal, hari, alamat.trim(), catatan.trim())) }
    }

    fun kirim() {
        val pesanan = draft ?: return
        jalankan { terkirim = api.kirimPesanan(pesanan.id) }
    }

    private fun jalankan(aksi: suspend () -> Unit) {
        if (loading) return
        loading = true
        error = null
        viewModelScope.launch {
            try {
                aksi()
            } catch (e: HttpException) {
                if (e.code() == 401) sesiHabis = true
                else error = runCatching {
                    JSONObject(e.response()!!.errorBody()!!.string()).getString("message")
                }.getOrDefault("Permintaan gagal")
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            }
            loading = false
        }
    }
}