package com.example.ui.drova

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * DROVA design tokens, taken from the owner's approved Flow screens.
 * Every screen reads from here - no screen hardcodes a colour.
 */
object DrovaColors {
    // Brand
    val Primary = Color(0xFFC8EF0C)       // teal green - buttons, active nav, accents
    val PrimaryDark = Color(0xFF0B8A6D)
    val PrimarySoft = Color(0xFF0A2E24)   // mint pill
    val Mint = Color(0xFF001F17)          // page top
    val Cream = Color(0xFF001F17)         // page bottom
    val Background = Cream
    val Ink = Color(0xFFF2F7F4)
    val White = Color(0xFFFFFFFF)

    // Legacy names kept so every screen keeps compiling against the new palette
    val Lemon = Primary
    val Purple = Ink
    val Olive = PrimaryDark

    // Surfaces
    val Surface = Color(0xFF00281D)
    val SurfaceAlt = Color(0xFF01291E)
    val LemonSoft = PrimarySoft
    val PurpleSoft = Color(0xFF9DB3AA)
    val OliveSoft = Color(0xFF0E3B2E)
    val Divider = Color(0xFF134335)
    val TextMuted = Color(0xFF9DB3AA)
    val TextOnDark = Color(0xFFF2F7F4)
    val TextOnLemon = Color(0xFF08240F)
    val Success = Color(0xFF2F9E6E)
    val Danger = Color(0xFFE2574C)
    val Warning = Color(0xFFD79A2B)
    val Star = Color(0xFFF0A93C)
    val ChartLine = Color(0xFFB9F24C)     // neon line on the earnings card
    // Photo grounds
    val PhotoA = Color(0xFF0A2E24)
    val PhotoB = Color(0xFF0E3B2E)
    val PhotoC = Color(0xFF134335)
}

object DrovaSpace {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val screen = 16.dp
}

object DrovaRadius {
    val sm = 10.dp
    val md = 14.dp
    val lg = 18.dp
    val xl = 22.dp
    val xxl = 28.dp
    val pill = 100.dp
}

object DrovaSize {
    val button = 48.dp
    val field = 48.dp
    val navBar = 72.dp
    val appBar = 56.dp
    val icon = 20.dp
    val avatar = 44.dp
}
