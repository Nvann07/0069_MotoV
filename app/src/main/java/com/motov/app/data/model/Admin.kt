package com.motov.app.data.model

import com.google.gson.annotations.SerializedName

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
    val total_motor: Int? = 0,
    val createdAt: String? = null,
    @SerializedName("Motors") val motors: List<MotorAdminItem>? = null
)

data class UbahStatusPenggunaRequest(
    val status_akun: String
)
