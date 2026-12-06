package com.example.ui.drova

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * DROVA design tokens, taken from the owner's design board.
 * Every customer screen reads from here - no screen hardcodes a colour.
 */
object DrovaColors {
    // Brand
    val Lemon = Color(0xFFD7F147)        // Primary Green
    val Purple = Color(0xFF30132F)       // Secondary / Dark Purple
    val Olive = Color(0xFFADB660)        // Accent Green
    val White = Color(0xFFFFFFFF)
    val Background = Color(0xFFE4D9E2)   // Light Grey Background
    val Ink = Color(0xFF25131F)          // Dark Text

    // Derived surfaces
    val Surface = Color(0xFFF7F2F6)      // cards sitting on Background
    val SurfaceAlt = Color(0xFFEDE3EA)
    val LemonSoft = Color(0xFFEDF7B8)
    val PurpleSoft = Color(0xFF4A2B48)
    val OliveSoft = Color(0xFFE8EBD3)
    val Divider = Color(0xFFD6C8D2)
    val TextMuted = Color(0xFF6E5B68)
    val TextOnDark = Color(0xFFF7F2F6)
    val TextOnLemon = Purple
    val Success = Color(0xFF3F7A52)
    val Danger = Color(0xFFB3261E)
    val Warning = Color(0xFFB07A12)
    val Star = Color(0xFFE0A82E)
    // Scrims for the image placeholders (no photography in the build yet)
    val PhotoA = Color(0xFFE9DFE6)
    val PhotoB = Color(0xFFD9C9D5)
    val PhotoC = Color(0xFFC9B7C6)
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
    val screen = 20.dp
}

object DrovaRadius {
    val sm = 10.dp
    val md = 14.dp
    val lg = 18.dp
    val xl = 24.dp
    val xxl = 32.dp
    val pill = 100.dp
}

object DrovaSize {
    val button = 54.dp
    val field = 52.dp
    val navBar = 64.dp
    val appBar = 56.dp
    val icon = 20.dp
    val avatar = 44.dp
}
