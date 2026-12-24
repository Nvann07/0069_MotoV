package com.motov.app.ui.pesanan

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.KirimResponse
import com.motov.app.data.model.PesananItem
import com.motov.app.data.model.PesananRequest
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PesananViewModel(private val api: ApiService) : ViewModel() {
    var daftar by mutableStateOf(listOf<PesananItem>())
        private set
    var cari by mutableStateOf("")
        private set
    var statusFilter by mutableStateOf<String?>(null)
        private set
    var dariTanggal by mutableStateOf<String?>(null)
        private set
    var sampaiTanggal by mutableStateOf<String?>(null)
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

    fun aturFilter(status: String?, dari: String?, sampai: String?) {
        statusFilter = status
        dariTanggal = dari?.ifBlank { null }
        sampaiTanggal = sampai?.ifBlank { null }
        muat()
    }

    fun risetFilter() {
        statusFilter = null
        dariTanggal = null
        sampaiTanggal = null
        muat()
    }

    fun muat(jeda: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            delay(jeda)
            loading = true
            error = null
            try {
                daftar = api.daftarPesanan(
                    cari = cari.trim().ifEmpty { null },
                    status = statusFilter,
                    dari = dariTanggal,
                    sampai = sampaiTanggal
                )
            } catch (e: HttpException) {
                error = "Gagal memuat pesanan"
            } catch (e: IOException) {
                error = "Tidak dapat terhubung ke server"
            } finally {
                loading = false
            }
        }
    }

    fun ubahDraft(id: Int, body: PesananRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                api.ubahPesanan(id, body)
                muat()
                onSuccess()
            } catch (e: Exception) {
                error = "Gagal mengedit pesanan"
            }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            try {
                api.hapusPesanan(id)
                daftar = daftar.filterNot { it.id == id }
            } catch (e: Exception) {
                error = "Gagal menghapus pesanan"
            }
        }
    }

    fun kirim(id: Int, onSuccess: (KirimResponse) -> Unit) {
        viewModelScope.launch {
            try {
                val resp = api.kirimPesanan(id)
                muat()
                onSuccess(resp)
            } catch (e: Exception) {
                error = "Gagal mengirim pesanan"
            }
        }
    }

    fun eksporKeTxt(context: Context): String? {
        if (daftar.isEmpty()) return null
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "pesanan_motov_$timeStamp.txt"
            val file = File(context.filesDir, fileName)

            val sb = StringBuilder()
            sb.appendLine("=== MOTOV - RIWAYAT PESANAN ===")
            sb.appendLine("Tanggal Ekspor: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}")
            sb.appendLine("Total Pesanan: ${daftar.size}")
            sb.appendLine("=========================================\n")

            daftar.forEachIndexed { index, p ->
                sb.appendLine("Pesanan #${index + 1} (ID: ${p.id})")
                sb.appendLine("Motor         : ${p.motor?.nama ?: "ID ${p.motor_id}"}")
                sb.appendLine("Status        : ${p.status}")
                sb.appendLine("Tanggal Mulai : ${p.tanggal_mulai}")
                sb.appendLine("Durasi Hari   : ${p.durasi_hari} Hari")
                sb.appendLine("Alamat Antar  : ${p.alamat_antar}")
                sb.appendLine("Estimasi Harga: Rp${p.estimasi_harga}")
                p.catatan?.let { if (it.isNotBlank()) sb.appendLine("Catatan       : $it") }
                sb.appendLine("-----------------------------------------")
            }

            file.writeText(sb.toString())
            fileName
        } catch (e: Exception) {
            null
        }
    }
}
