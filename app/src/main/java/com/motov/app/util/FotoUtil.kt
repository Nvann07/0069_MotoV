package com.motov.app.util

import com.motov.app.BuildConfig

fun formatFotoUrl(path: String?): String? {
    val clean = path?.trim() ?: return null
    if (clean.isBlank()) return null
    return when {
        clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true) -> clean
        clean.startsWith("/") -> BuildConfig.BASE_URL.removeSuffix("/") + clean
        else -> BuildConfig.BASE_URL.removeSuffix("/") + "/" + clean
    }
}
