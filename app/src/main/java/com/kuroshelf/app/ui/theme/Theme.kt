package com.kuroshelf.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

private val KuroLightColorScheme = lightColorScheme(
    primary = LightKuroPalette.primary,
    onPrimary = LightKuroPalette.onPrimary,
    primaryContainer = LightKuroPalette.primaryContainer,
    onPrimaryContainer = LightKuroPalette.onPrimaryContainer,
    secondary = LightKuroPalette.secondary,
    onSecondary = LightKuroPalette.onSecondary,
    secondaryContainer = LightKuroPalette.secondaryContainer,
    onSecondaryContainer = LightKuroPalette.onSecondaryContainer,
    tertiary = LightKuroPalette.tertiary,
    onTertiary = LightKuroPalette.onTertiary,
    tertiaryContainer = LightKuroPalette.tertiaryContainer,
    onTertiaryContainer = LightKuroPalette.onTertiaryContainer,
    background = LightKuroPalette.background,
    onBackground = LightKuroPalette.textPrimary,
    surface = LightKuroPalette.surface,
    onSurface = LightKuroPalette.textPrimary,
    surfaceVariant = LightKuroPalette.surfaceContainerHigh,
    onSurfaceVariant = LightKuroPalette.textSecondary,
    surfaceContainerLowest = LightKuroPalette.surfaceContainerLowest,
    surfaceContainerLow = LightKuroPalette.surfaceContainerLow,
    surfaceContainer = LightKuroPalette.surfaceContainer,
    surfaceContainerHigh = LightKuroPalette.surfaceContainerHigh,
    surfaceContainerHighest = LightKuroPalette.surfaceContainerHighest,
    outline = LightKuroPalette.outline,
    outlineVariant = LightKuroPalette.outlineVariant,
    error = LightKuroPalette.error,
    onError = LightKuroPalette.onPrimary,
    errorContainer = LightKuroPalette.errorContainer,
    onErrorContainer = LightKuroPalette.error
)

private val KuroDarkColorScheme = darkColorScheme(
    primary = DarkKuroPalette.primary,
    onPrimary = DarkKuroPalette.onPrimary,
    primaryContainer = DarkKuroPalette.primaryContainer,
    onPrimaryContainer = DarkKuroPalette.onPrimaryContainer,
    secondary = DarkKuroPalette.secondary,
    onSecondary = DarkKuroPalette.onSecondary,
    secondaryContainer = DarkKuroPalette.secondaryContainer,
    onSecondaryContainer = DarkKuroPalette.onSecondaryContainer,
    tertiary = DarkKuroPalette.tertiary,
    onTertiary = DarkKuroPalette.onTertiary,
    tertiaryContainer = DarkKuroPalette.tertiaryContainer,
    onTertiaryContainer = DarkKuroPalette.onTertiaryContainer,
    background = DarkKuroPalette.background,
    onBackground = DarkKuroPalette.textPrimary,
    surface = DarkKuroPalette.surface,
    onSurface = DarkKuroPalette.textPrimary,
    surfaceVariant = DarkKuroPalette.surfaceContainerHigh,
    onSurfaceVariant = DarkKuroPalette.textSecondary,
    surfaceContainerLowest = DarkKuroPalette.surfaceContainerLowest,
    surfaceContainerLow = DarkKuroPalette.surfaceContainerLow,
    surfaceContainer = DarkKuroPalette.surfaceContainer,
    surfaceContainerHigh = DarkKuroPalette.surfaceContainerHigh,
    surfaceContainerHighest = DarkKuroPalette.surfaceContainerHighest,
    outline = DarkKuroPalette.outline,
    outlineVariant = DarkKuroPalette.outlineVariant,
    error = DarkKuroPalette.error,
    onError = DarkKuroPalette.onPrimary,
    errorContainer = DarkKuroPalette.errorContainer,
    onErrorContainer = DarkKuroPalette.error
)

val KuroShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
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
            shapes = KuroShapes,
            content = content
        )
    }
}
