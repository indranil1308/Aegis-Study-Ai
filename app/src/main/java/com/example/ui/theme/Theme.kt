package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AegisExtendedColors(
    val flashcardFrontStart: Color,
    val flashcardFrontEnd: Color,
    val flashcardBackStart: Color,
    val flashcardBackEnd: Color,
    val flashcardOnCard: Color,
    val flashcardLabel: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val noticeContainer: Color,
    val onNoticeContainer: Color,
    val errorSoftContainer: Color,
    val onErrorSoftContainer: Color,
    val accentBlueContainer: Color,
    val onAccentBlueContainer: Color,
    val heroScrim: Color,
)

private val LightExtendedColors = AegisExtendedColors(
    flashcardFrontStart = AegisIndigoNight,
    flashcardFrontEnd = AegisPlum,
    flashcardBackStart = AegisEmeraldDeep,
    flashcardBackEnd = AegisEmeraldDark,
    flashcardOnCard = Color(0xFFF5F3FF),
    flashcardLabel = Color(0xFFC7D2FE),
    successContainer = AegisEmeraldSoft,
    onSuccessContainer = AegisEmeraldDeep,
    noticeContainer = AegisAmberSoft,
    onNoticeContainer = AegisAmberDark,
    errorSoftContainer = AegisRoseSoft,
    onErrorSoftContainer = AegisRoseDark,
    accentBlueContainer = AegisIndigoSoft,
    onAccentBlueContainer = AegisIndigoDeep,
    heroScrim = Color(0xFF0E0D1A),
)

private val DarkExtendedColors = AegisExtendedColors(
    flashcardFrontStart = Color(0xFF231F59),
    flashcardFrontEnd = Color(0xFF431C5E),
    flashcardBackStart = Color(0xFF064E3B),
    flashcardBackEnd = Color(0xFF0F766E),
    flashcardOnCard = Color(0xFFF5F3FF),
    flashcardLabel = Color(0xFFC7D2FE),
    successContainer = Color(0xFF0B3B2E),
    onSuccessContainer = Color(0xFF86EFAC),
    noticeContainer = Color(0xFF3A2807),
    onNoticeContainer = Color(0xFFFCD34D),
    errorSoftContainer = Color(0xFF45161A),
    onErrorSoftContainer = Color(0xFFFCA5A5),
    accentBlueContainer = Color(0xFF25225C),
    onAccentBlueContainer = Color(0xFFC7D2FE),
    heroScrim = Color(0xFF090814),
)

val LocalAegisColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = AegisIndigo,
    onPrimary = Color.White,
    primaryContainer = AegisIndigoSoft,
    onPrimaryContainer = AegisIndigoDeep,
    secondary = AegisViolet,
    onSecondary = Color.White,
    secondaryContainer = AegisVioletSoft,
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = AegisEmerald,
    onTertiary = Color.White,
    tertiaryContainer = AegisEmeraldSoft,
    onTertiaryContainer = AegisEmeraldDeep,
    error = AegisRose,
    onError = Color.White,
    errorContainer = AegisRoseSoft,
    onErrorContainer = AegisRoseDark,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

@Composable
fun AegisStudyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalAegisColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AegisTypography,
            shapes = AegisShapes,
            content = content,
        )
    }
}

object AegisTheme {
    val colors: AegisExtendedColors
        @Composable get() = LocalAegisColors.current
}
