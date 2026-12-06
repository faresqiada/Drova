package com.example.ui.drova

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val DrovaScheme = lightColorScheme(
    primary = DrovaColors.Lemon,
    onPrimary = DrovaColors.Purple,
    secondary = DrovaColors.Purple,
    onSecondary = DrovaColors.White,
    tertiary = DrovaColors.Olive,
    onTertiary = DrovaColors.Ink,
    background = DrovaColors.Background,
    onBackground = DrovaColors.Ink,
    surface = DrovaColors.Surface,
    onSurface = DrovaColors.Ink,
    surfaceVariant = DrovaColors.SurfaceAlt,
    onSurfaceVariant = DrovaColors.TextMuted,
    outline = DrovaColors.Divider,
    error = DrovaColors.Danger,
    onError = DrovaColors.White
)

/** Arabic-first app: everything renders right to left. */
@Composable
fun DrovaAppTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = DrovaScheme, typography = DrovaTypography, content = content)
    }
}
