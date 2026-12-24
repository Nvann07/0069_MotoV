package com.motov.app.data.model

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

data class MotorPage(val page: Int, val limit: Int, val total: Int, val data: List<Motor>)

data class JumlahMotor(val tersedia: Int, val disewa: Int, val nonaktif: Int)

data class Dashboard(val motor: JumlahMotor, val penyewa: Int, val pesanan: Int, val ulasan: Int)
