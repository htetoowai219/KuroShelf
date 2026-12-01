package com.kuroshelf.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

private val KuroLightColorScheme = lightColorScheme(
    primary = LightKuroPalette.roseAccent,
    onPrimary = LightKuroPalette.onRoseAccent,
    primaryContainer = LightKuroPalette.blushContainer,
    onPrimaryContainer = LightKuroPalette.textPrimary,
    secondary = LightKuroPalette.roseAccentDark,
    onSecondary = LightKuroPalette.onRoseAccent,
    secondaryContainer = LightKuroPalette.blushContainer,
    onSecondaryContainer = LightKuroPalette.textPrimary,
    background = LightKuroPalette.background,
    onBackground = LightKuroPalette.textPrimary,
    surface = LightKuroPalette.surface,
    onSurface = LightKuroPalette.textPrimary,
    surfaceVariant = LightKuroPalette.blushContainer,
    onSurfaceVariant = LightKuroPalette.textSecondary,
    outline = LightKuroPalette.border,
    outlineVariant = LightKuroPalette.border,
    error = LightKuroPalette.statusExpiredText,
    onError = LightKuroPalette.onRoseAccent,
    errorContainer = LightKuroPalette.statusExpiredBg,
    onErrorContainer = LightKuroPalette.statusExpiredText
)

private val KuroDarkColorScheme = darkColorScheme(
    primary = DarkKuroPalette.roseAccent,
    onPrimary = DarkKuroPalette.onRoseAccent,
    primaryContainer = DarkKuroPalette.blushContainer,
    onPrimaryContainer = DarkKuroPalette.textPrimary,
    secondary = DarkKuroPalette.roseAccentDark,
    onSecondary = DarkKuroPalette.onRoseAccent,
    secondaryContainer = DarkKuroPalette.blushContainer,
    onSecondaryContainer = DarkKuroPalette.textPrimary,
    background = DarkKuroPalette.background,
    onBackground = DarkKuroPalette.textPrimary,
    surface = DarkKuroPalette.surface,
    onSurface = DarkKuroPalette.textPrimary,
    surfaceVariant = DarkKuroPalette.blushContainer,
    onSurfaceVariant = DarkKuroPalette.textSecondary,
    outline = DarkKuroPalette.border,
    outlineVariant = DarkKuroPalette.border,
    error = DarkKuroPalette.statusExpiredText,
    onError = DarkKuroPalette.onRoseAccent,
    errorContainer = DarkKuroPalette.statusExpiredBg,
    onErrorContainer = DarkKuroPalette.statusExpiredText
)

@Composable
fun KuroShelfTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkKuroPalette else LightKuroPalette
    val colorScheme = if (darkTheme) KuroDarkColorScheme else KuroLightColorScheme
    val typography = remember(palette) { kuroTypography(palette) }

    CompositionLocalProvider(
        LocalKuroColors provides palette,
        LocalKuroIsDark provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
