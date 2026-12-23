package com.motov.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val Warna = lightColorScheme(
    primary = Hitam, onPrimary = Putih,
    secondary = AbuTua, onSecondary = Putih,
    background = Putih, onBackground = Hitam,
    surface = Putih, onSurface = Hitam,
    surfaceVariant = AbuLatar, onSurfaceVariant = AbuTua,
    surfaceContainer = AbuLatar,
    outline = AbuMuda,
    error = Hitam
)

@Composable
fun MOTOVTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Warna, typography = Typography, content = content)
}