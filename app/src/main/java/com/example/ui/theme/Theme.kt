package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TetouanBlue,
    onPrimary = PureChalk,
    primaryContainer = TetouanBlueContainer,
    onPrimaryContainer = OnTetouanBlueContainer,
    secondary = RifSage,
    onSecondary = PureChalk,
    secondaryContainer = RifSageContainer,
    onSecondaryContainer = OnRifSageContainer,
    tertiary = HeritageBrass,
    onTertiary = PureChalk,
    tertiaryContainer = HeritageBrassContainer,
    onTertiaryContainer = OnHeritageBrassContainer,
    background = PlasterWhite,
    onBackground = InkPrimary,
    surface = PureChalk,
    onSurface = InkPrimary,
    surfaceVariant = SoftLimestone,
    onSurfaceVariant = InkSecondary,
    outline = OutlineStrong,
    outlineVariant = OutlineSubtle,
    error = StatusError,
    onError = PureChalk,
    errorContainer = StatusErrorContainer,
    onErrorContainer = OnStatusErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = NightBluePrimary,
    onPrimary = NightCanvas,
    primaryContainer = NightBlueContainer,
    onPrimaryContainer = NightText,
    secondary = NightSageSecondary,
    onSecondary = NightCanvas,
    secondaryContainer = NightSageContainer,
    onSecondaryContainer = NightText,
    tertiary = HeritageBrass,
    onTertiary = NightCanvas,
    tertiaryContainer = OnHeritageBrassContainer,
    onTertiaryContainer = HeritageBrassContainer,
    background = NightCanvas,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightTextSecondary,
    outline = NightTextSecondary,
    outlineVariant = NightSurfaceVariant,
    error = StatusErrorContainer,
    onError = OnStatusErrorContainer
)

val TetouanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TetouanTourismTheme(
    isArabic: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = tetouanTypography(isArabic),
        shapes = TetouanShapes,
        content = content
    )
}
