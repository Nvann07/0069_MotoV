package com.motov.app.ui.favorit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.FavoritEditRequest
import com.motov.app.data.model.FavoritItem
import com.motov.app.data.model.FavoritRequest
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class FavoritViewModel(private val api: ApiService) : ViewModel() {
    var daftar by mutableStateOf(listOf<FavoritItem>())
        private set
    var cari by mutableStateOf("")
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var job: Job? = null

    fun ubahCari(teks: String) {
        cari = teks
        muat(jeda = 300)
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            loading = true
            error = null
            try {
                daftar = api.favorit(cari.trim().ifEmpty { null })
            } catch (e: HttpException) {
                error = "Gagal memuat favorit"
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
            }
        }
    }

    fun tambah(motorId: Int, catatan: String?, label: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                api.tambahFavorit(FavoritRequest(motorId, catatan, label))
                muat()
                onSuccess()
            } catch (e: Exception) {
                error = "Gagal menambahkan ke favorit"
            }
        }
    }

    fun ubah(id: Int, catatan: String?, label: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                api.ubahFavorit(id, FavoritEditRequest(catatan, label))
                muat()
                onSuccess()
            } catch (e: Exception) {
                error = "Gagal mengubah favorit"
            }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            try {
                api.hapusFavorit(id)
                daftar = daftar.filterNot { it.id == id }
            } catch (e: Exception) {
                error = "Gagal menghapus favorit"
            }
        }
    }
}
