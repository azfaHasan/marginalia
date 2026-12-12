package com.example.marginalia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MarginaliaColors = lightColorScheme(
    primary = PrimaryPeach,
    background = SecondaryCream,
    onBackground = DeepNavyText,
    surface = OffWhiteSurface,
    tertiary = TertiaryTerracotta
)

/**
 * Tema aplikasi Marginalia. Untuk saat ini hanya mode terang sesuai desain,
 * dan warna dinamis (Material You) sengaja dimatikan agar warna merek konsisten.
 */
@Composable
fun MarginaliaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MarginaliaColors,
        typography = MarginaliaTypography,
        content = content
    )
}
