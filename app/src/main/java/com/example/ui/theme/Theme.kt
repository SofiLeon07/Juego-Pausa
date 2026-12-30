package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PausaDarkColorScheme = darkColorScheme(
    primary = EucalyptusDarkPrimary,
    onPrimary = OnEucalyptusDarkPrimary,
    primaryContainer = EucalyptusDarkContainer,
    onPrimaryContainer = OnEucalyptusDarkContainer,
    secondary = TerracottaDarkSecondary,
    onSecondary = OnTerracottaDarkSecondary,
    secondaryContainer = TerracottaDarkContainer,
    onSecondaryContainer = OnTerracottaDarkContainer,
    tertiary = OliveDarkTertiary,
    onTertiary = OnOliveDarkTertiary,
    tertiaryContainer = OliveDarkContainer,
    onTertiaryContainer = OnOliveDarkContainer,
    background = CypressNightBackground,
    onBackground = WarmIvoryInk,
    surface = CypressSurface,
    onSurface = WarmIvoryInk,
    surfaceVariant = CypressSurfaceVariant,
    onSurfaceVariant = MistSage,
    surfaceContainerLowest = CypressNightBackground,
    surfaceContainerLow = CypressSurface,
    surfaceContainer = CypressSurfaceVariant,
    surfaceContainerHigh = CypressOutlineVariant,
    surfaceContainerHighest = CypressOutline,
    outline = CypressOutline,
    outlineVariant = CypressOutlineVariant,
    error = SoftDarkError,
    errorContainer = SoftDarkErrorContainer,
)

private val PausaLightColorScheme = lightColorScheme(
    primary = EucalyptusPrimary,
    onPrimary = OnEucalyptusPrimary,
    primaryContainer = EucalyptusContainer,
    onPrimaryContainer = OnEucalyptusContainer,
    secondary = TerracottaSecondary,
    onSecondary = OnTerracottaSecondary,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = OnTerracottaContainer,
    tertiary = OliveTertiary,
    onTertiary = OnOliveTertiary,
    tertiaryContainer = OliveContainer,
    onTertiaryContainer = OnOliveContainer,
    background = LinenBackground,
    onBackground = MossInk,
    surface = CreamSurface,
    onSurface = MossInk,
    surfaceVariant = TravertineSurfaceVariant,
    onSurfaceVariant = MutedMoss,
    surfaceContainerLowest = CreamSurface,
    surfaceContainerLow = ColorTokens.SurfaceLow,
    surfaceContainer = TravertineSurfaceVariant,
    surfaceContainerHigh = SandOutlineVariant,
    surfaceContainerHighest = SandOutline,
    outline = SandOutline,
    outlineVariant = SandOutlineVariant,
    error = SoftError,
    errorContainer = SoftErrorContainer,
)

private object ColorTokens {
    val SurfaceLow = androidx.compose.ui.graphics.Color(0xFFF3EEE4)
}

val PausaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun PausaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PausaDarkColorScheme else PausaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PausaTypography,
        shapes = PausaShapes,
        content = content,
    )
}
