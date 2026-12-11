package com.example.rangolegal

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

private val RangoColors = lightColorScheme(
    primary = Color(0xFF285943),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6EEE5),
    onPrimaryContainer = Color(0xFF244534),
    secondary = Color(0xFF874325),
    secondaryContainer = Color(0xFFF4E6DB),
    onSecondaryContainer = Color(0xFF60361F),
    background = Color(0xFFFAF8F2),
    onBackground = Color(0xFF25372C),
    surface = Color.White,
    onSurface = Color(0xFF25372C),
    surfaceVariant = Color(0xFFF0EEE5),
    onSurfaceVariant = Color(0xFF526157),
    outline = Color(0xFF727F74),
    outlineVariant = Color(0xFFDCE3D8),
)

private val Defaults = Typography()
private val RangoTypography = Typography(
    displaySmall = Defaults.displaySmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    headlineMedium = Defaults.headlineMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    headlineSmall = Defaults.headlineSmall.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold),
    titleLarge = Defaults.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = Defaults.titleMedium.copy(fontWeight = FontWeight.Bold),
)

@Composable
internal fun RangoLegalTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RangoColors, typography = RangoTypography, content = content)
}
