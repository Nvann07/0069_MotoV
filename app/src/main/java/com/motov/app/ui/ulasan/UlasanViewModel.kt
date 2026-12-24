package com.motov.app.ui.ulasan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.UlasanEditRequest
import com.motov.app.data.model.UlasanItem
import com.motov.app.data.model.UlasanRequest
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class UlasanViewModel(private val api: ApiService) : ViewModel() {
    var daftar by mutableStateOf(listOf<UlasanItem>())
        private set
    var cari by mutableStateOf("")
        private set
    var ratingFilter by mutableStateOf<Int?>(null)
        private set
    var motorIdFilter by mutableStateOf<Int?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var job: Job? = null

    fun initMotor(motorId: Int?) {
        motorIdFilter = motorId
        muat()
    }

    fun ubahCari(teks: String) {
        cari = teks
        muat(jeda = 300)
    }

    fun pilihRatingFilter(rating: Int?) {
        ratingFilter = rating
        muat()
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            loading = true
            error = null
            try {
                daftar = api.ulasan(
                    motorId = motorIdFilter,
                    rating = ratingFilter,
                    cari = cari.trim().ifEmpty { null }
                )
            } catch (e: HttpException) {
                error = "Gagal memuat ulasan"
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
            }
        }
    }

    fun tambah(motorId: Int, rating: Int, komentar: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                api.tambahUlasan(UlasanRequest(motorId, rating, komentar))
                muat()
                onSuccess()
            } catch (e: Exception) {
                error = "Gagal menambahkan ulasan"
            }
        }
    }

    fun ubah(id: Int, rating: Int?, komentar: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                api.ubahUlasan(id, UlasanEditRequest(rating, komentar))
                muat()
                onSuccess()
            } catch (e: Exception) {
                error = "Gagal mengedit ulasan"
            }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            try {
                api.hapusUlasan(id)
                daftar = daftar.filterNot { it.id == id }
            } catch (e: Exception) {
                error = "Gagal menghapus ulasan"
            }
        }
    }
}
