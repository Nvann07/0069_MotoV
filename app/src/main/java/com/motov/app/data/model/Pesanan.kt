package com.motov.app.data.model

import com.google.gson.annotations.SerializedName

data class Nama(val nama: String)
data class Ulasan(
    val id: Int, val rating: Int, val komentar: String,
    @SerializedName("Pengguna") val pengguna: Nama?
)
data class MotorDetail(
    val id: Int, val nama: String, val merek: String, val tipe: String,
    val tahun: Int, val cc: Int, val transmisi: String, val warna: String,
    val deskripsi: String, val lokasi: String, val harga_per_hari: Int,
    val status: String, val foto_path: String?, val rating: Double, val peringatan: String,
    @SerializedName("Pemilik") val pemilik: Nama?,
    @SerializedName("Ulasans") val ulasan: List<Ulasan>
)
data class PesananRequest(
    val motor_id: Int, val tanggal_mulai: String, val durasi_hari: Int,
    val alamat_antar: String, val catatan: String
)
data class Pesanan(val id: Int, val estimasi_harga: Int, val status: String)
data class KirimResponse(val pesanan: Pesanan, val pesan: String, val url: String)

data class PesananItem(
    val id: Int,
    val motor_id: Int,
    val pengguna_id: Int?,
    val tanggal_mulai: String,
    val durasi_hari: Int,
    val alamat_antar: String,
    val catatan: String?,
    val estimasi_harga: Int,
    val status: String,
    val createdAt: String?,
    @SerializedName("Motor") val motor: MotorDetail?
)
