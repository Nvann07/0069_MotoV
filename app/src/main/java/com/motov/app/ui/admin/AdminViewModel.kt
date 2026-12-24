package com.motov.app.ui.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motov.app.data.model.*
import com.motov.app.data.remote.ApiService
import kotlinx.coroutines.launch

class AdminViewModel(private val api: ApiService) : ViewModel() {
    var dashboardData by mutableStateOf<Dashboard?>(null)
        private set
    var daftarPemilik by mutableStateOf(listOf<Pemilik>())
        private set
    var daftarPengguna by mutableStateOf(listOf<User>())
        private set
    var daftarPesanan by mutableStateOf(listOf<PesananItem>())
        private set

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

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

    fun muatPemilik() {
        viewModelScope.launch {
            loading = true
            try {
                daftarPemilik = api.daftarPemilik()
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

    fun hapusPemilik(id: Int) {
        viewModelScope.launch {
            try {
                api.hapusPemilik(id)
                daftarPemilik = daftarPemilik.filterNot { it.id == id }
            } catch (e: Exception) {
                error = "Gagal menghapus pemilik"
            }
        }
    }

    fun muatPengguna(cari: String? = null) {
        viewModelScope.launch {
            loading = true
            try {
                daftarPengguna = api.daftarPengguna(cari?.ifBlank { null })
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

    fun muatPesananAdmin(penyewa: String? = null, status: String? = null) {
        viewModelScope.launch {
            loading = true
            try {
                daftarPesanan = api.daftarPesananAdmin(penyewa?.ifBlank { null }, null, status)
            } catch (e: Exception) {
                error = "Gagal memuat pesanan"
            } finally {
                loading = false
            }
        }
    }
}
