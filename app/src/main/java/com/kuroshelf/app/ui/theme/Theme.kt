package com.kuroshelf.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val KuroLightColorScheme = lightColorScheme(
    primary = KuroColors.RoseAccent,
    onPrimary = KuroColors.OnRoseAccent,
    primaryContainer = KuroColors.BlushContainer,
    onPrimaryContainer = KuroColors.TextPrimary,
    secondary = KuroColors.RoseAccentDark,
    onSecondary = KuroColors.OnRoseAccent,
    secondaryContainer = KuroColors.BlushContainer,
    onSecondaryContainer = KuroColors.TextPrimary,
    background = KuroColors.Background,
    onBackground = KuroColors.TextPrimary,
    surface = KuroColors.Surface,
    onSurface = KuroColors.TextPrimary,
    surfaceVariant = KuroColors.BlushContainer,
    onSurfaceVariant = KuroColors.TextSecondary,
    outline = KuroColors.Border,
    outlineVariant = KuroColors.Border,
    error = KuroColors.StatusExpiredText,
    onError = KuroColors.OnRoseAccent,
    errorContainer = KuroColors.StatusExpiredBg,
    onErrorContainer = KuroColors.StatusExpiredText
)

@Composable
fun KuroShelfTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KuroLightColorScheme,
        typography = KuroTypography,
        content = content
    )
}
