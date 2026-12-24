package com.motov.app.data.model

import com.google.gson.annotations.SerializedName

data class UlasanRequest(
    val motor_id: Int,
    val rating: Int,
    val komentar: String
)

data class UlasanEditRequest(
    val rating: Int? = null,
    val komentar: String? = null
)

data class UlasanItem(
    val id: Int,
    val motor_id: Int,
    val pengguna_id: Int?,
    val rating: Int,
    val komentar: String,
    val createdAt: String?,
    @SerializedName("Pengguna") val pengguna: Nama?
)
