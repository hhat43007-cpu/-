package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LawGold,
    onPrimary = LawDeepNavy,
    secondary = LawGoldLight,
    onSecondary = LawTextWhite,
    tertiary = LawAccentEmerald,
    background = LawDeepNavy,
    onBackground = LawTextWhite,
    surface = LawSlateDark,
    onSurface = LawTextWhite,
    surfaceVariant = LawSlateMedium,
    onSurfaceVariant = LawTextGray
)

private val LightColorScheme = lightColorScheme(
    primary = LawDeepNavy,
    onPrimary = Color.White,
    secondary = LawGold,
    onSecondary = LawTextDark,
    tertiary = LawAccentEmerald,
    background = LawBgLight,
    onBackground = LawTextDark,
    surface = LawCardLight,
    onSurface = LawTextDark,
    surfaceVariant = LawBgLight,
    onSurfaceVariant = LawTextDark
)

@Composable
fun AlWutaihiLawTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
