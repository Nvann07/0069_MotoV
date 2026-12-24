package com.motov.app.ui.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.*
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class AdminViewModel(private val api: ApiService) : ViewModel() {
    var dashboardData by mutableStateOf<Dashboard?>(null)
        private set
    var daftarPemilik by mutableStateOf(listOf<Pemilik>())
        private set
    var daftarPengguna by mutableStateOf(listOf<User>())
        private set
    var daftarPesanan by mutableStateOf(listOf<PesananItem>())
        private set
    var daftarMotor by mutableStateOf(listOf<MotorAdminItem>())
        private set
    var daftarUlasan by mutableStateOf(listOf<UlasanItem>())
        private set

    var cariMotor by mutableStateOf("")
        private set
    var statusMotorFilter by mutableStateOf<String?>(null)
        private set
    var cariPemilik by mutableStateOf("")
        private set
    var cariPengguna by mutableStateOf("")
        private set
    var cariPesanan by mutableStateOf("")
        private set
    var cariUlasan by mutableStateOf("")
        private set

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var motorJob: Job? = null
    private var pemilikJob: Job? = null
    private var penggunaJob: Job? = null

    fun muatDashboard() {
        viewModelScope.launch {
            loading = true
            try {
                dashboardData = api.dashboard()
            } catch (e: Exception) {
                error = "Gagal memuat dashboard admin"
            } finally {
                loading = false
            }
        }
    }

    // --- Pemilik ---
    fun ubahCariPemilik(teks: String) {
        cariPemilik = teks
        muatPemilik(jeda = 300)
    }

    fun muatPemilik(jeda: Long = 0) {
        pemilikJob?.cancel()
        pemilikJob = viewModelScope.launch {
            delay(jeda)
            loading = true
            try {
                val res = api.daftarPemilik()
                daftarPemilik = if (cariPemilik.isBlank()) res else res.filter {
                    it.nama.contains(cariPemilik, ignoreCase = true) || it.no_wa.contains(cariPemilik)
                }
            } catch (e: Exception) {
                error = "Gagal memuat daftar pemilik"
            } finally {
                loading = false
            }
        }
    }

    fun tambahPemilik(nama: String, noWa: String, alamat: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                api.tambahPemilik(PemilikRequest(nama.trim(), noWa.trim(), alamat.trim()))
                muatPemilik()
                onSuccess()
            } catch (e: Exception) {
                error = "Gagal menambahkan pemilik"
            }
        }
    }

    fun ubahPemilik(id: Int, nama: String, noWa: String, alamat: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                api.ubahPemilik(id, PemilikRequest(nama.trim(), noWa.trim(), alamat.trim()))
                muatPemilik()
                onSuccess()
            } catch (e: Exception) {
                error = "Gagal mengedit pemilik"
            }
        }
    }

    fun hapusPemilik(id: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val target = daftarPemilik.find { it.id == id }
        val motorCount = target?.motors?.size ?: target?.total_motor ?: 0
        if (motorCount > 0) {
            onError("Tidak dapat menghapus pemilik yang masih memiliki motor ($motorCount motor).")
            return
        }
        viewModelScope.launch {
            try {
                api.hapusPemilik(id)
                daftarPemilik = daftarPemilik.filterNot { it.id == id }
                onSuccess()
            } catch (e: Exception) {
                onError("Gagal menghapus pemilik")
            }
        }
    }

    // --- Pengguna ---
    fun ubahCariPengguna(teks: String) {
        cariPengguna = teks
        muatPengguna(jeda = 300)
    }

    fun muatPengguna(jeda: Long = 0) {
        penggunaJob?.cancel()
        penggunaJob = viewModelScope.launch {
            delay(jeda)
            loading = true
            try {
                daftarPengguna = api.daftarPengguna(cariPengguna.trim().ifEmpty { null })
            } catch (e: Exception) {
                error = "Gagal memuat pengguna"
            } finally {
                loading = false
            }
        }
    }

    fun ubahStatusPengguna(id: Int, status: String) {
        viewModelScope.launch {
            try {
                api.ubahStatusPengguna(id, UbahStatusPenggunaRequest(status))
                muatPengguna()
            } catch (e: Exception) {
                error = "Gagal mengubah status pengguna"
            }
        }
    }

    fun hapusPengguna(id: Int) {
        viewModelScope.launch {
            try {
                api.hapusPengguna(id)
                daftarPengguna = daftarPengguna.filterNot { it.id == id }
            } catch (e: Exception) {
                error = "Gagal menghapus pengguna"
            }
        }
    }

    // --- Motor Admin ---
    fun ubahCariMotor(teks: String) {
        cariMotor = teks
        muatMotorAdmin(jeda = 300)
    }

    fun pilihStatusMotorFilter(status: String?) {
        statusMotorFilter = status
        muatMotorAdmin()
    }

    fun muatMotorAdmin(jeda: Long = 0) {
        motorJob?.cancel()
        motorJob = viewModelScope.launch {
            delay(jeda)
            loading = true
            try {
                daftarMotor = api.daftarMotorAdmin(
                    cari = cariMotor.trim().ifEmpty { null },
                    status = statusMotorFilter
                )
            } catch (e: Exception) {
                error = "Gagal memuat motor admin"
            } finally {
                loading = false
            }
        }
    }

    fun simpanMotor(
        editId: Int? = null,
        req: MotorRequest,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            loading = true
            try {
                if (editId == null) {
                    api.tambahMotorAdmin(req)
                } else {
                    api.ubahMotorAdmin(editId, req)
                }
                muatMotorAdmin()
                onSuccess()
            } catch (e: Exception) {
                onError("Gagal menyimpan data motor")
            } finally {
                loading = false
            }
        }
    }

    fun gantiStatusMotor(motorId: Int, statusBaru: String) {
        viewModelScope.launch {
            val existing = daftarMotor.find { it.id == motorId } ?: return@launch
            try {
                val req = MotorRequest(
                    pemilik_id = existing.pemilik_id,
                    nama = existing.nama,
                    merek = existing.merek,
                    tipe = existing.tipe,
                    tahun = existing.tahun,
                    cc = existing.cc,
                    transmisi = existing.transmisi,
                    warna = existing.warna,
                    deskripsi = existing.deskripsi,
                    lokasi = existing.lokasi,
                    harga_per_hari = existing.harga_per_hari,
                    status = statusBaru,
                    foto_path = existing.foto_path
                )
                api.ubahMotorAdmin(motorId, req)
                muatMotorAdmin()
            } catch (e: Exception) {
                error = "Gagal mengubah status motor"
            }
        }
    }

    fun hapusMotor(motorId: Int, onError: (String) -> Unit) {
        val existing = daftarMotor.find { it.id == motorId }
        if (existing?.status == "DISEWA") {
            onError("Motor yang sedang DISEWA tidak dapat dihapus. Silakan ubah statusnya menjadi NONAKTIF.")
            return
        }
        viewModelScope.launch {
            try {
                api.hapusMotorAdmin(motorId)
                daftarMotor = daftarMotor.filterNot { it.id == motorId }
            } catch (e: Exception) {
                onError("Motor ini memiliki pesanan aktif sehingga tidak dapat dihapus. Silakan ganti status menjadi NONAKTIF.")
            }
        }
    }

    // --- Pesanan Admin ---
    fun ubahCariPesanan(teks: String) {
        cariPesanan = teks
        muatPesananAdmin(jeda = 300)
    }

    fun muatPesananAdmin(jeda: Long = 0, status: String? = null) {
        viewModelScope.launch {
            delay(jeda)
            loading = true
            try {
                daftarPesanan = api.daftarPesananAdmin(
                    penyewa = cariPesanan.trim().ifEmpty { null },
                    status = status
                )
            } catch (e: Exception) {
                error = "Gagal memuat pesanan"
            } finally {
                loading = false
            }
        }
    }

    // --- Ulasan Admin ---
    fun ubahCariUlasan(teks: String) {
        cariUlasan = teks
        muatUlasanAdmin(jeda = 300)
    }

    fun muatUlasanAdmin(jeda: Long = 0) {
        viewModelScope.launch {
            delay(jeda)
            loading = true
            try {
                daftarUlasan = api.ulasan(cari = cariUlasan.trim().ifEmpty { null })
            } catch (e: Exception) {
                error = "Gagal memuat ulasan"
            } finally {
                loading = false
            }
        }
    }

    fun hapusUlasan(id: Int) {
        viewModelScope.launch {
            try {
                api.hapusUlasan(id)
                daftarUlasan = daftarUlasan.filterNot { it.id == id }
            } catch (e: Exception) {
                error = "Gagal menghapus ulasan"
            }
        }
    }
}
