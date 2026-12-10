package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * DROVA Brand Color Tokens - the owner's approved Flow palette
 * - Primary: #1E9078 (teal green: buttons, active nav, accents)
 * - Accent: #2F9E6E (green accent)
 * - Deep: #1F2A26 (ink)
 * - Background: #F6EBD8 (cream, under the mint -> cream page gradient)
 */
@Immutable
data class DrovaCustomColors(
    val primary: Color,
    val accent: Color,
    val deep: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val borderFocused: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val primaryHover: Color,
    val primaryLight: Color,
    val primaryContainer: Color,
    val success: Color,
    val successContainer: Color,
    val successText: Color,
    val warning: Color,
    val warningContainer: Color,
    val warningText: Color,
    val error: Color,
    val errorContainer: Color,
    val errorText: Color,
    val info: Color,
    val infoContainer: Color,
    val infoText: Color
)

val DrovaLightColors = DrovaCustomColors(
    primary = DrovaPrimary,               // #1E9078
    accent = DrovaAccent,                 // #2F9E6E
    deep = DrovaDeep,                     // #1F2A26
    background = DrovaBackground,         // #F6EBD8
    surface = DrovaSurface,               // #FFFFFF
    surfaceVariant = DrovaSurfaceVariant, // #F1F5F9
    border = DrovaBorder,                 // #E2E8F0
    borderFocused = DrovaBorderFocused,   // #1E9078
    textPrimary = DrovaTextPrimary,       // #0F172A
    textSecondary = DrovaTextSecondary,   // #64748B
    textMuted = DrovaTextMuted,           // #94A3B8
    primaryHover = DrovaTurquoiseHover,   // #028090
    primaryLight = DrovaTurquoiseLight,   // #E6F7F5
    primaryContainer = DrovaTurquoiseContainer, // #CCF2ED
    success = DrovaSuccess,               // #10B981
    successContainer = DrovaSuccessContainer,
    successText = DrovaSuccessText,
    warning = DrovaWarning,               // #F59E0B
    warningContainer = DrovaWarningContainer,
    warningText = DrovaWarningText,
    error = DrovaError,                   // #EF4444
    errorContainer = DrovaErrorContainer,
    errorText = DrovaErrorText,
    info = DrovaInfo,                     // #0284C7
    infoContainer = DrovaInfoContainer,
    infoText = DrovaInfoText
)

val DrovaDarkColors = DrovaCustomColors(
    primary = DrovaPrimary,
    accent = DrovaAccent,
    deep = DrovaDeep,
    background = DrovaDeep,
    surface = DrovaSurface,
    surfaceVariant = DrovaSurfaceVariant,
    border = DrovaBorder,
    borderFocused = DrovaPrimary,
    textPrimary = DrovaTextPrimary,
    textSecondary = DrovaTextSecondary,
    textMuted = DrovaTextMuted,
    primaryHover = DrovaTurquoiseHover,
    primaryLight = DrovaCharcoalLight,
    primaryContainer = DrovaDeepTeal,
    success = DrovaSuccess,
    successContainer = Color(0xFF064E3B),
    successText = Color(0xFF6EE7B7),
    warning = DrovaWarning,
    warningContainer = Color(0xFF78350F),
    warningText = Color(0xFFFDE68A),
    error = DrovaError,
    errorContainer = Color(0xFF7F1D1D),
    errorText = Color(0xFFFECACA),
    info = DrovaInfo,
    infoContainer = Color(0xFF0C4A6E),
    infoText = Color(0xFFBAE6FD)
)

val LocalDrovaColors = staticCompositionLocalOf { DrovaLightColors }

// ============================================================================
// Material 3 ColorScheme Semantic Extensions for DROVA Brand
// ============================================================================

val ColorScheme.drovaPrimary: Color
    get() = primary

val ColorScheme.drovaAccent: Color
    get() = secondary

val ColorScheme.drovaDeep: Color
    get() = tertiary

val ColorScheme.drovaBackground: Color
    get() = background

val ColorScheme.drovaSurface: Color
    get() = surface

val ColorScheme.drovaSurfaceVariant: Color
    get() = surfaceVariant

val ColorScheme.drovaBorder: Color
    get() = outline

val ColorScheme.drovaTextPrimary: Color
    get() = onBackground

val ColorScheme.drovaTextSecondary: Color
    get() = onSurfaceVariant

val ColorScheme.drovaSuccess: Color
    get() = DrovaSuccess

val ColorScheme.drovaWarning: Color
    get() = DrovaWarning

val ColorScheme.drovaError: Color
    get() = error

val ColorScheme.drovaInfo: Color
    get() = DrovaInfo

/**
 * Accessor for DrovaCustomColors via MaterialTheme
 */
val MaterialTheme.drovaColors: DrovaCustomColors
    @Composable
    @ReadOnlyComposable
    get() = LocalDrovaColors.current

/**
 * Accessor for DrovaSpecializedTypography via MaterialTheme
 */
val MaterialTheme.drovaTypography: DrovaSpecializedTypography
    @Composable
    @ReadOnlyComposable
    get() = LocalDrovaSpecializedTypography.current

/**
 * Direct theme accessor object
 */
object DrovaAppTheme {
    val colors: DrovaCustomColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDrovaColors.current

    val typography: DrovaSpecializedTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalDrovaSpecializedTypography.current
}

// ============================================================================
// Material 3 ColorScheme Definitions
// Primary: #1E9078 | Accent: #2F9E6E | Ink: #1F2A26 | Background: cream #F6EBD8
// ============================================================================

val DrovaLightColorScheme = lightColorScheme(
    primary = DrovaPrimary,
    onPrimary = Color(0xFF08240F),
    primaryContainer = DrovaTurquoiseLight,
    onPrimaryContainer = DrovaPrimary,
    secondary = DrovaAccent,
    onSecondary = Color.White,
    secondaryContainer = DrovaTurquoiseContainer,
    onSecondaryContainer = DrovaTextPrimary,
    tertiary = DrovaDeep,
    onTertiary = Color.White,
    tertiaryContainer = DrovaCharcoalLight,
    onTertiaryContainer = DrovaTextPrimary,
    background = DrovaBackground,
    onBackground = DrovaTextPrimary,
    surface = DrovaSurface,
    onSurface = DrovaTextPrimary,
    surfaceVariant = DrovaSurfaceVariant,
    onSurfaceVariant = DrovaTextSecondary,
    surfaceTint = DrovaPrimary,
    outline = DrovaBorder,
    outlineVariant = DrovaBorder,
    error = DrovaError,
    onError = Color(0xFF2C1614),
    errorContainer = DrovaErrorContainer,
    onErrorContainer = DrovaErrorText,
    scrim = Color(0xFF00160F)
)

val DrovaDarkColorScheme = darkColorScheme(
    primary = DrovaPrimary,
    onPrimary = Color(0xFF08240F),
    primaryContainer = DrovaTurquoiseLight,
    onPrimaryContainer = DrovaPrimary,
    secondary = DrovaAccent,
    onSecondary = Color.White,
    secondaryContainer = DrovaTurquoiseContainer,
    onSecondaryContainer = DrovaTextPrimary,
    tertiary = DrovaCharcoalLight,
    onTertiary = DrovaTextPrimary,
    tertiaryContainer = DrovaCharcoalMuted,
    onTertiaryContainer = DrovaTextPrimary,
    background = DrovaDeep,
    onBackground = DrovaTextPrimary,
    surface = DrovaSurface,
    onSurface = DrovaTextPrimary,
    surfaceVariant = DrovaSurfaceVariant,
    onSurfaceVariant = DrovaTextSecondary,
    surfaceTint = DrovaPrimary,
    outline = DrovaBorder,
    outlineVariant = DrovaBorder,
    error = DrovaError,
    onError = Color(0xFF2C1614),
    errorContainer = DrovaErrorContainer,
    onErrorContainer = DrovaErrorText,
    scrim = Color(0xFF00160F)
)

// ============================================================================
// Theme Composable Provider
// ============================================================================

@Composable
fun DrovaTheme(
    // The approved screens are one dark ground with a lime accent, so the app renders
    // that palette whatever the system setting is.
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false, // Keep false to preserve DROVA brand identity
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> DrovaDarkColorScheme
    }

    val customColors = DrovaDarkColors

    CompositionLocalProvider(
        LocalDrovaColors provides customColors,
        LocalDrovaSpecializedTypography provides DrovaCustomTextTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DrovaTypography,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    DrovaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
