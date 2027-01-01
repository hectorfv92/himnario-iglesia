package com.himnario.iglesia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Wine,
    onPrimary = Color.White,
    primaryContainer = WineSoft,
    onPrimaryContainer = WineDark,
    secondary = Gold,
    onSecondary = Color.White,
    secondaryContainer = GoldLight,
    onSecondaryContainer = GoldDeep,
    tertiary = Teal,
    onTertiary = Color.White,
    tertiaryContainer = TealSoft,
    onTertiaryContainer = Teal,
    background = Parchment,
    onBackground = Ink,
    surface = Parchment,
    onSurface = Ink,
    surfaceVariant = ParchmentDim,
    onSurfaceVariant = InkSoft,
    surfaceContainer = Color(0xFFFFFBF4),
    surfaceContainerHigh = ParchmentDim,
    surfaceContainerLow = Color(0xFFFFFCF7),
    outline = OutlineSoft,
    outlineVariant = OutlineSoft,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = NightWine,
    onPrimary = Color(0xFF3E0F16),
    primaryContainer = NightWineContainer,
    onPrimaryContainer = Color(0xFFFFD9DC),
    secondary = NightGold,
    onSecondary = Color(0xFF3D2C00),
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = Color(0xFFFBE3B4),
    tertiary = NightTeal,
    onTertiary = Color(0xFF06363A),
    tertiaryContainer = Color(0xFF1F4548),
    onTertiaryContainer = Color(0xFFCDE9EB),
    background = NightBg,
    onBackground = NightInk,
    surface = NightBg,
    onSurface = NightInk,
    surfaceVariant = NightSurface,
    onSurfaceVariant = NightInkSoft,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerLow = Color(0xFF1C1612),
    outline = NightOutline,
    outlineVariant = NightOutline,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val HimnarioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HimnarioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HimnarioTypography,
        shapes = HimnarioShapes,
        content = content
    )
}
