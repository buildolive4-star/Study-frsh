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
    primary = SaffronPrimary,
    onPrimary = OnSaffronPrimary,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = AcademicNavy,
    onSecondary = OnAcademicNavy,
    secondaryContainer = NavyContainer,
    onSecondaryContainer = OnNavyContainer,
    tertiary = EmeraldAccent,
    onTertiary = OnEmeraldAccent,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    background = WarmIvoryBackground,
    onBackground = InkOnSurface,
    surface = WarmPaperSurface,
    onSurface = InkOnSurface,
    surfaceVariant = WarmPaperVariant,
    onSurfaceVariant = MutedInk,
    outline = SubtleOutline,
    outlineVariant = SoftDivider,
    error = ErrorCrimson,
    onError = OnErrorCrimson,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = SaffronPrimaryDark,
    onPrimary = OnSaffronPrimaryDark,
    primaryContainer = SaffronContainerDark,
    onPrimaryContainer = OnSaffronContainerDark,
    secondary = NavySecondaryDark,
    onSecondary = OnNavySecondaryDark,
    secondaryContainer = NavyContainerDark,
    onSecondaryContainer = OnNavyContainerDark,
    tertiary = EmeraldDark,
    onTertiary = OnEmeraldDark,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = DeepSlateBackground,
    onBackground = OffWhiteInk,
    surface = DeepSlateSurface,
    onSurface = OffWhiteInk,
    surfaceVariant = DeepSlateVariant,
    onSurfaceVariant = MutedSlateInk,
    outline = DarkOutline
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShikshaPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
