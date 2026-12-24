package com.motov.app.data.model

data class ProfilEditRequest(
    val nama: String? = null,
    val no_wa: String? = null
)

data class GantiPasswordRequest(
    val password_lama: String,
    val password_baru: String
)
