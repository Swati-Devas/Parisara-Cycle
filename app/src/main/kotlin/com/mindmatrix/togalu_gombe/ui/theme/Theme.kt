package com.mindmatrix.parisara_cycle.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ParisaraCycleDarkColorScheme = darkColorScheme(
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
fun ParisaraCycleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ParisaraCycleDarkColorScheme,
        typography  = ParisaraCycleTypography,
        content     = content
    )
}
