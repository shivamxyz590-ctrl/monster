package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KindredDarkColorScheme = darkColorScheme(
    primary = CoralRoseLight,
    onPrimary = Color(0xFF4F000A),
    primaryContainer = Color(0xFF7D2429),
    onPrimaryContainer = CoralRoseContainer,
    secondary = SaffronGoldLight,
    onSecondary = Color(0xFF422700),
    secondaryContainer = Color(0xFF5D3A00),
    onSecondaryContainer = SaffronContainer,
    tertiary = MintTeal,
    onTertiary = Color(0xFF003734),
    tertiaryContainer = Color(0xFF0F4F4D),
    onTertiaryContainer = SageContainer,
    background = MidnightPlum,
    onBackground = SoftCreamInk,
    surface = MidnightPlum,
    onSurface = SoftCreamInk,
    surfaceVariant = VelvetSurface,
    onSurfaceVariant = MutedRoseInk,
    surfaceContainer = VelvetSurface,
    surfaceContainerHigh = VelvetSurfaceHigh,
    outline = DarkOutline,
    error = Color(0xFFFF897D),
    onError = Color(0xFF680005)
)

private val KindredLightColorScheme = lightColorScheme(
    primary = CoralRose,
    onPrimary = Color.White,
    primaryContainer = CoralRoseContainer,
    onPrimaryContainer = OnCoralRoseContainer,
    secondary = SaffronAmber,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = SageTeal,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = OnSageContainer,
    background = IvoryCanvas,
    onBackground = EspressoInk,
    surface = IvoryCanvas,
    onSurface = EspressoInk,
    surfaceVariant = LinenSurface,
    onSurfaceVariant = WarmTaupe,
    surfaceContainer = LinenSurface,
    surfaceContainerHigh = LinenSurfaceHigh,
    outline = WarmOutline,
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

val KindredShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KindredTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KindredDarkColorScheme else KindredLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = KindredTypography,
        shapes = KindredShapes,
        content = content
    )
}
