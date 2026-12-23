package com.motov.app.data.model


data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val no_wa: String,
    val password: String,
    val konfirmasi_password: String,
    val setuju_syarat: Boolean
)

data class RefreshRequest(val refresh_token: String)

data class TokenResponse(val access_token: String, val refresh_token: String, val role: String)

data class User(val id: Int, val nama: String, val email: String, val no_wa: String?, val role: String?)