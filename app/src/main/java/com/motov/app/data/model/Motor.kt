package com.motov.app.data.model

import com.google.gson.annotations.SerializedName

data class Motor(
    val id: Int,
    val nama: String,
    val merek: String,
    val tipe: String,
    val harga_per_hari: Int,
    val status: String,
    val foto_path: String?,
    val rating: Double,
    val lokasi: String? = null
)

data class MotorAdminItem(
    val id: Int,
    val pemilik_id: Int,
    val nama: String,
    val merek: String,
    val tipe: String,
    val tahun: Int,
    val cc: Int,
    val transmisi: String,
    val warna: String,
    val deskripsi: String?,
    val lokasi: String,
    val harga_per_hari: Int,
    val status: String,
    val foto_path: String?,
    val rating: Double?,
    @SerializedName("Pemilik") val pemilik: Nama?
)

data class MotorRequest(
    val pemilik_id: Int,
    val nama: String,
    val merek: String,
    val tipe: String,
    val tahun: Int,
    val cc: Int,
    val transmisi: String,
    val warna: String,
    val deskripsi: String? = null,
    val lokasi: String,
    val harga_per_hari: Int,
    val status: String = "TERSEDIA",
    val foto_path: String? = null,
    val foto_url: String? = null
)

data class MotorPage(val page: Int, val limit: Int, val total: Int, val data: List<Motor>)

data class JumlahMotor(val tersedia: Int, val disewa: Int, val nonaktif: Int)

data class Dashboard(val motor: JumlahMotor, val penyewa: Int, val pesanan: Int, val ulasan: Int)
