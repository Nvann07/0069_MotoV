package com.motov.app.ui.katalog

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.Motor
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class KatalogViewModel(private val api: ApiService) : ViewModel() {
    var daftar by mutableStateOf(listOf<Motor>())
        private set
    var cari by mutableStateOf("")
        private set
    var merek by mutableStateOf<String?>(null)
        private set
    var tipe by mutableStateOf<String?>(null)
        private set
    var statusFilter by mutableStateOf<String?>(null)
        private set
    var hargaMin by mutableStateOf<Int?>(null)
        private set
    var hargaMax by mutableStateOf<Int?>(null)
        private set
    var urut by mutableStateOf("terbaru")
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var sesiHabis by mutableStateOf(false)
        private set
    var adaLagi by mutableStateOf(false)
        private set

    private var page = 1
    private var job: Job? = null

    fun ubahCari(teks: String) {
        cari = teks
        muat(jeda = 400)
    }

    fun pilihTipe(nilai: String?) {
        tipe = nilai
        muat()
    }

    fun aturFilter(
        merekInput: String?,
        tipeInput: String?,
        statusInput: String?,
        minInput: Int?,
        maxInput: Int?,
        urutInput: String
    ) {
        merek = merekInput?.trim()?.ifEmpty { null }
        tipe = tipeInput
        statusFilter = statusInput
        hargaMin = minInput
        hargaMax = maxInput
        urut = urutInput
        muat()
    }

    fun risetFilter() {
        merek = null
        tipe = null
        statusFilter = null
        hargaMin = null
        hargaMax = null
        urut = "terbaru"
        muat()
    }

    fun muat(jeda: Long = 0, lanjut: Boolean = false) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            loading = true
            error = null
            sesiHabis = false
            try {
                val nomor = if (lanjut) page + 1 else 1
                val hasil = api.motor(
                    cari = cari.trim().ifEmpty { null },
                    merek = merek,
                    tipe = tipe,
                    status = statusFilter,
                    hargaMin = hargaMin,
                    hargaMax = hargaMax,
                    urut = urut,
                    page = nomor
                )
                page = nomor
                daftar = if (lanjut) daftar + hasil.data else hasil.data
                adaLagi = daftar.size < hasil.total
            } catch (e: HttpException) {
                if (e.code() == 401) sesiHabis = true else error = "Gagal memuat katalog"
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
            }
        }
    }
}
