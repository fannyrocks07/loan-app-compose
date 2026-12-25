package com.example.loanapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlackYellowScheme = darkColorScheme(
    primary = Yellow,
    onPrimary = Ink,
    primaryContainer = YellowSoft,
    onPrimaryContainer = Yellow,

    secondary = Yellow,
    onSecondary = Ink,
    secondaryContainer = YellowSoft,
    onSecondaryContainer = Yellow,

    background = Ink,
    onBackground = TextPrimary,

    surface = Ink,
    onSurface = TextPrimary,
    surfaceVariant = Surface1,
    onSurfaceVariant = TextMuted,
    surfaceContainer = Surface1,
    surfaceContainerHigh = Surface2,
    surfaceContainerHighest = Surface2,

    outline = Line,
    outlineVariant = LineSoft,

    error = Danger,
    onError = TextPrimary,
    errorContainer = DangerSoft,
    onErrorContainer = Danger
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

/**
 * La app es siempre oscura: el negro/amarillo es la identidad, no un "modo".
 */
@Composable
fun LoanAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BlackYellowScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
