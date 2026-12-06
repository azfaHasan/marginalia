package com.example.marginalia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MarginaliaColors = lightColorScheme(
    primary = Olive,
    onPrimary = Paper,
    secondary = OliveText,
    onSecondary = Paper,
    background = Cream,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    onSurfaceVariant = InkMuted,
    outline = FieldBorder,
    outlineVariant = Line
)

/**
 * Tema aplikasi Marginalia. Untuk saat ini hanya mode terang sesuai desain,
 * dan warna dinamis (Material You) sengaja dimatikan agar warna merek konsisten.
 */
@Composable
fun MarginaliaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MarginaliaColors,
        typography = Typography,
        content = content
    )
}
