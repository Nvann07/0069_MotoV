package com.motov.app.data.model

data class PemilikRequest(
    val nama: String,
    val no_wa: String,
    val alamat: String
)

data class Pemilik(
    val id: Int,
    val nama: String,
    val no_wa: String,
    val alamat: String,
    val createdAt: String? = null
)

data class UbahStatusPenggunaRequest(
    val status_akun: String
)
