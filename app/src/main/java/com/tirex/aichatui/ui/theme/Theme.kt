package com.tirex.aichatui.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import com.tirex.aichatui.model.AccentPalette
import com.tirex.aichatui.model.ThemeMode

fun AccentPalette.seedColor(): Color = when (this) {
    AccentPalette.VIOLET -> Color(0xFF6750A4)
    AccentPalette.BLUE -> Color(0xFF1E6FD9)
    AccentPalette.GREEN -> Color(0xFF2E7D32)
    AccentPalette.ORANGE -> Color(0xFFC45A16)
    AccentPalette.PINK -> Color(0xFFB33B6B)
    AccentPalette.TEAL -> Color(0xFF00796B)
}

@Composable
fun AuraTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    accentPalette: AccentPalette,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        useDynamic -> if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> accentScheme(accentPalette, darkTheme)
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

private fun accentScheme(palette: AccentPalette, dark: Boolean): ColorScheme {
    val seed = palette.seedColor()
    return if (dark) darkAccentScheme(seed) else lightAccentScheme(seed)
}

private fun lightAccentScheme(seed: Color): ColorScheme {
    val onPrimary = if (seed.luminance() > 0.55f) Color(0xFF1C1B1F) else Color.White
    val primaryContainer = lerp(seed, Color.White, 0.82f)
    val onPrimaryContainer = lerp(seed, Color.Black, 0.62f)
    val secondary = lerp(seed, Color.Black, 0.12f)
    val secondaryContainer = lerp(seed, Color.White, 0.86f)
    val onSecondaryContainer = lerp(seed, Color.Black, 0.62f)
    val tertiary = lerp(seed, Color(0xFF8E24AA), 0.4f)
    val tertiaryContainer = lerp(tertiary, Color.White, 0.8f)
    val onTertiaryContainer = lerp(tertiary, Color.Black, 0.62f)
    return lightColorScheme(
        primary = seed,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = Color.White,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        surfaceTint = seed,
        inversePrimary = lerp(seed, Color.White, 0.6f),
    )
}

private fun darkAccentScheme(seed: Color): ColorScheme {
    val primary = lerp(seed, Color.White, 0.42f)
    val onPrimary = lerp(seed, Color.Black, 0.78f)
    val primaryContainer = lerp(seed, Color.Black, 0.32f)
    val onPrimaryContainer = lerp(seed, Color.White, 0.84f)
    val secondary = lerp(seed, Color.White, 0.3f)
    val onSecondary = lerp(seed, Color.Black, 0.78f)
    val secondaryContainer = lerp(seed, Color.Black, 0.45f)
    val onSecondaryContainer = lerp(seed, Color.White, 0.86f)
    val tertiary = lerp(lerp(seed, Color(0xFF8E24AA), 0.4f), Color.White, 0.35f)
    val tertiaryContainer = lerp(seed, Color.Black, 0.55f)
    val onTertiaryContainer = lerp(seed, Color.White, 0.86f)
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onSecondary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        surfaceTint = primary,
        inversePrimary = seed,
    )
}
