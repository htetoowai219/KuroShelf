package com.kuroshelf.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class KuroColorPalette(
    val background: Color,
    val surface: Color,
    val border: Color,
    val blushContainer: Color,
    val blushContainerStrong: Color,
    val roseAccent: Color,
    val roseAccentDark: Color,
    val onRoseAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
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
    val kuroBlack: Color,
    val kuroBlushCheek: Color,
    val kuroSheetMask: Color,
    val kuroDarkBackdrop: Color,
    val kuroDarkBackdropRing: Color,
    val kuroDarkRim: Color
)

val LightKuroPalette = KuroColorPalette(
    background = Color(0xFFFFF9FA),
    surface = Color(0xFFFFFFFF),
    border = Color(0xFFF4DCE3),
    blushContainer = Color(0xFFFDEBF0),
    blushContainerStrong = Color(0xFFF8D6E1),
    roseAccent = Color(0xFFD96B8A),
    roseAccentDark = Color(0xFFB84E6D),
    onRoseAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF241F21),
    textSecondary = Color(0xFF6B5E63),
    textMuted = Color(0xFF94858B),
    statusActiveBg = Color(0xFFEBF5EE),
    statusActiveText = Color(0xFF2F6B48),
    statusExpiringBg = Color(0xFFFFF3E0),
    statusExpiringText = Color(0xFF9A5B13),
    statusExpiredBg = Color(0xFFFCEAEA),
    statusExpiredText = Color(0xFFB23A48),
    statusUnopenedBg = Color(0xFFF3EEF6),
    statusUnopenedText = Color(0xFF5D4B6E),
    statusFinishedBg = Color(0xFFF2EFF0),
    statusFinishedText = Color(0xFF6B5E63),
    priorityHighBg = Color(0xFFFDEBF0),
    priorityHighText = Color(0xFFB84E6D),
    kuroBlack = Color(0xFF1A1718),
    kuroBlushCheek = Color(0xFFF2A7BC),
    kuroSheetMask = Color(0xFFFFF9FA),
    kuroDarkBackdrop = Color(0xFFFDEBF0),
    kuroDarkBackdropRing = Color(0xFFF4DCE3),
    kuroDarkRim = Color.Transparent
)

val DarkKuroPalette = KuroColorPalette(
    background = Color(0xFF161215),
    surface = Color(0xFF211B1F),
    border = Color(0xFF382D34),
    blushContainer = Color(0xFF2D2229),
    blushContainerStrong = Color(0xFF3C2B35),
    roseAccent = Color(0xFFE884A2),
    roseAccentDark = Color(0xFFF29EB8),
    onRoseAccent = Color(0xFF1E1317),
    textPrimary = Color(0xFFF5ECEF),
    textSecondary = Color(0xFFBDAEB4),
    textMuted = Color(0xFF8B7B82),
    statusActiveBg = Color(0xFF1D3026),
    statusActiveText = Color(0xFF8AD1A6),
    statusExpiringBg = Color(0xFF342818),
    statusExpiringText = Color(0xFFF0B96B),
    statusExpiredBg = Color(0xFF381E24),
    statusExpiredText = Color(0xFFF28B99),
    statusUnopenedBg = Color(0xFF2B2334),
    statusUnopenedText = Color(0xFFC2AFD6),
    statusFinishedBg = Color(0xFF272225),
    statusFinishedText = Color(0xFFA99BA1),
    priorityHighBg = Color(0xFF36222B),
    priorityHighText = Color(0xFFF29EB8),
    kuroBlack = Color(0xFF1A1718),
    kuroBlushCheek = Color(0xFFF2A7BC),
    kuroSheetMask = Color(0xFFF5ECEF),
    kuroDarkBackdrop = Color(0xFF3D2C35),
    kuroDarkBackdropRing = Color(0xFF563E4B),
    kuroDarkRim = Color(0xFF9A7886)
)

val LocalKuroColors = staticCompositionLocalOf { LightKuroPalette }
val LocalKuroIsDark = staticCompositionLocalOf { false }

object KuroColors {
    val Background: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.background
    val Surface: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.surface
    val Border: Color
        @Composable @ReadOnlyComposable get() = LocalKuroColors.current.border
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
