package com.kuroshelf.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class KuroColorPalette(
    // Surface hierarchy (Sakura Porcelain / Midnight Berry)
    val background: Color,
    val surface: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val border: Color,
    val outline: Color,
    val outlineVariant: Color,

    // Brand accents & containers
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val blushContainer: Color,
    val blushContainerStrong: Color,
    val roseAccent: Color,
    val roseAccentDark: Color,
    val onRoseAccent: Color,

    // Ink hierarchy
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,

    // Semantic statuses
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val error: Color,
    val errorContainer: Color,

    // Status pills & priority badges
    val statusActiveBg: Color,
    val statusActiveText: Color,
    val statusExpiringBg: Color,
    val statusExpiringText: Color,
    val statusExpiredBg: Color,
    val statusExpiredText: Color,
    val statusUnopenedBg: Color,
    val statusUnopenedText: Color,
    val statusFinishedBg: Color,
    val statusFinishedText: Color,
    val priorityHighBg: Color,
    val priorityHighText: Color,

    // Kuro mascot palette
    val kuroBlack: Color,
    val kuroBlushCheek: Color,
    val kuroSheetMask: Color,
    val kuroDarkBackdrop: Color,
    val kuroDarkBackdropRing: Color,
    val kuroDarkRim: Color
)

/** Light palette: Sakura Porcelain */
val LightKuroPalette = KuroColorPalette(
    background = Color(0xFFF8F9FC),
    surface = Color(0xFFF8F9FC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCEAF1),
    surfaceContainer = Color(0xFFF9D5E5),
    surfaceContainerHigh = Color(0xFFF1F4F9),
    surfaceContainerHighest = Color(0xFFE4E8F0),
    border = Color(0xFFE4E8F0),
    outline = Color(0xFF64748B),
    outlineVariant = Color(0xFFE4E8F0),

    primary = Color(0xFFB81D56),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD92B6B),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF9D2455),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF9D5E5),
    onSecondaryContainer = Color(0xFF181D27),
    blushContainer = Color(0xFFFCEAF1),
    blushContainerStrong = Color(0xFFF9D5E5),
    roseAccent = Color(0xFFB81D56),
    roseAccentDark = Color(0xFF9D2455),
    onRoseAccent = Color(0xFFFFFFFF),

    textPrimary = Color(0xFF181D27),
    textSecondary = Color(0xFF475569),
    textMuted = Color(0xFF64748B),

    tertiary = Color(0xFF0D7A5F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE6F4EF),
    onTertiaryContainer = Color(0xFF0D7A5F),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    error = Color(0xFFBE123C),
    errorContainer = Color(0xFFFFE4E6),

    statusActiveBg = Color(0xFFE6F4EF),
    statusActiveText = Color(0xFF0D7A5F),
    statusExpiringBg = Color(0xFFFEF3C7),
    statusExpiringText = Color(0xFFB45309),
    statusExpiredBg = Color(0xFFFFE4E6),
    statusExpiredText = Color(0xFFBE123C),
    statusUnopenedBg = Color(0xFFF1F4F9),
    statusUnopenedText = Color(0xFF475569),
    statusFinishedBg = Color(0xFFE4E8F0),
    statusFinishedText = Color(0xFF475569),
    priorityHighBg = Color(0xFFFCEAF1),
    priorityHighText = Color(0xFFB81D56),

    kuroBlack = Color(0xFF1A1718),
    kuroBlushCheek = Color(0xFFF2A7BC),
    kuroSheetMask = Color(0xFFFFFFFF),
    kuroDarkBackdrop = Color(0xFFFCEAF1),
    kuroDarkBackdropRing = Color(0xFFE4E8F0),
    kuroDarkRim = Color.Transparent
)

/** Dark palette: Midnight Berry */
val DarkKuroPalette = KuroColorPalette(
    background = Color(0xFF0E101A),
    surface = Color(0xFF0E101A),
    surfaceContainerLowest = Color(0xFF0B0D15),
    surfaceContainerLow = Color(0xFF161927),
    surfaceContainer = Color(0xFF281C33),
    surfaceContainerHigh = Color(0xFF1E2235),
    surfaceContainerHighest = Color(0xFF282E45),
    border = Color(0xFF282E45),
    outline = Color(0xFF6E7899),
    outlineVariant = Color(0xFF282E45),

    primary = Color(0xFFF472B6),
    onPrimary = Color(0xFF2E071B),
    primaryContainer = Color(0xFFEC4899),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFF9A8D4),
    onSecondary = Color(0xFF2E071B),
    secondaryContainer = Color(0xFF3B1D36),
    onSecondaryContainer = Color(0xFFFCE7F3),
    blushContainer = Color(0xFF281C33),
    blushContainerStrong = Color(0xFF3B1D36),
    roseAccent = Color(0xFFF472B6),
    roseAccentDark = Color(0xFFF9A8D4),
    onRoseAccent = Color(0xFF2E071B),

    textPrimary = Color(0xFFF4F6FB),
    textSecondary = Color(0xFF9EA6BF),
    textMuted = Color(0xFF6E7899),

    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF0B2926),
    tertiaryContainer = Color(0xFF112A28),
    onTertiaryContainer = Color(0xFF5EEAD4),
    warning = Color(0xFFFBBF24),
    warningContainer = Color(0xFF342818),
    error = Color(0xFFFDA4AF),
    errorContainer = Color(0xFF881337),

    statusActiveBg = Color(0xFF112A28),
    statusActiveText = Color(0xFF5EEAD4),
    statusExpiringBg = Color(0xFF342818),
    statusExpiringText = Color(0xFFFBBF24),
    statusExpiredBg = Color(0xFF881337),
    statusExpiredText = Color(0xFFFDA4AF),
    statusUnopenedBg = Color(0xFF1E2235),
    statusUnopenedText = Color(0xFF9EA6BF),
    statusFinishedBg = Color(0xFF161927),
    statusFinishedText = Color(0xFF9EA6BF),
    priorityHighBg = Color(0xFF3B1D36),
    priorityHighText = Color(0xFFF9A8D4),

    kuroBlack = Color(0xFF1A1718),
    kuroBlushCheek = Color(0xFFF2A7BC),
    kuroSheetMask = Color(0xFFF4F6FB),
    kuroDarkBackdrop = Color(0xFF281C33),
    kuroDarkBackdropRing = Color(0xFF282E45),
    kuroDarkRim = Color(0xFFF472B6)
)

val LocalKuroColors = staticCompositionLocalOf { LightKuroPalette }
val LocalKuroIsDark = staticCompositionLocalOf { false }

object KuroColors {
    val Background: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.background
    val Surface: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.surface
    val SurfaceContainerLowest: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.surfaceContainerLowest
    val SurfaceContainerLow: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.surfaceContainerLow
    val SurfaceContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.surfaceContainer
    val SurfaceContainerHigh: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.surfaceContainerHigh
    val SurfaceContainerHighest: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.surfaceContainerHighest
    val Border: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.border
    val Outline: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.outline
    val OutlineVariant: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.outlineVariant

    val Primary: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.primary
    val OnPrimary: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.onPrimary
    val PrimaryContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.primaryContainer
    val OnPrimaryContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.onPrimaryContainer
    val Secondary: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.secondary
    val OnSecondary: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.onSecondary
    val SecondaryContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.secondaryContainer
    val OnSecondaryContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.onSecondaryContainer

    val BlushContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.blushContainer
    val BlushContainerStrong: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.blushContainerStrong
    val RoseAccent: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.roseAccent
    val RoseAccentDark: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.roseAccentDark
    val OnRoseAccent: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.onRoseAccent

    val TextPrimary: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.textPrimary
    val TextSecondary: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.textSecondary
    val TextMuted: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.textMuted

    val Tertiary: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.tertiary
    val TertiaryContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.tertiaryContainer
    val Warning: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.warning
    val WarningContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.warningContainer
    val Error: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.error
    val ErrorContainer: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.errorContainer

    val StatusActiveBg: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusActiveBg
    val StatusActiveText: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusActiveText
    val StatusExpiringBg: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusExpiringBg
    val StatusExpiringText: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusExpiringText
    val StatusExpiredBg: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusExpiredBg
    val StatusExpiredText: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusExpiredText
    val StatusUnopenedBg: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusUnopenedBg
    val StatusUnopenedText: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusUnopenedText
    val StatusFinishedBg: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusFinishedBg
    val StatusFinishedText: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.statusFinishedText
    val PriorityHighBg: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.priorityHighBg
    val PriorityHighText: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.priorityHighText

    val KuroBlack: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.kuroBlack
    val KuroBlushCheek: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.kuroBlushCheek
    val KuroSheetMask: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.kuroSheetMask
    val KuroDarkBackdrop: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.kuroDarkBackdrop
    val KuroDarkBackdropRing: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.kuroDarkBackdropRing
    val KuroDarkRim: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.kuroDarkRim
}
