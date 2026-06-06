package com.mindmatrix.togalu_gombe.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ToGaluDarkColorScheme = darkColorScheme(
    primary          = AccentGold,
    onPrimary        = TextOnAccent,
    primaryContainer = AccentGoldDim,
    secondary        = AccentGoldDim,
    onSecondary      = TextOnAccent,
    background       = BackgroundDeep,
    onBackground     = TextPrimary,
    surface          = BackgroundCard,
    onSurface        = TextPrimary,
    surfaceVariant   = SurfaceOverlay,
    onSurfaceVariant = TextSecondary,
    error            = ErrorColor,
    onError          = TextPrimary,
    outline          = DividerColor
)

@Composable
fun ToGaluGombeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ToGaluDarkColorScheme,
        typography  = ToGaluTypography,
        content     = content
    )
}
