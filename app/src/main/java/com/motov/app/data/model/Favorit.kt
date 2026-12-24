package com.motov.app.data.model

import com.google.gson.annotations.SerializedName

data class FavoritRequest(
    val motor_id: Int,
    val catatan: String? = null,
    val label: String? = null
)

data class FavoritEditRequest(
    val catatan: String? = null,
    val label: String? = null
)

data class FavoritItem(
    val id: Int,
    val motor_id: Int,
    val catatan: String?,
    val label: String?,
    @SerializedName("Motor") val motor: MotorDetail?
)
