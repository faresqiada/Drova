package com.example.ui.drova

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * DROVA design tokens, taken from the owner's reference (fresh-grocery UI, mint + cream + teal).
 * Every screen reads from here - no screen hardcodes a colour.
 */
object DrovaColors {
    // Brand
    val Primary = Color(0xFF3DAF92)      // teal green - buttons, active nav, accents
    val PrimaryDark = Color(0xFF1F6B57)  // deep teal - pressed states, text on soft mint
    val PrimarySoft = Color(0xFFDDF0E7)  // mint wash - banner, badges
    val Mint = Color(0xFFD9EEE3)
    val MintDeep = Color(0xFFEAF6EE)
    val Background = Color(0xFFFBF3EC)   // warm cream page
    val Ink = Color(0xFF2A2724)          // near-black text
    val White = Color(0xFFFFFFFF)

    // Legacy names kept so every screen keeps compiling against the new palette
    val Lemon = Primary
    val Purple = Ink
    val Olive = PrimaryDark

    // Surfaces
    val Surface = Color(0xFFFFFCF8)      // cards
    val SurfaceAlt = Color(0xFFF4EDE4)
    val LemonSoft = PrimarySoft
    val PurpleSoft = Color(0xFF4C5B55)
    val OliveSoft = Color(0xFFE8F3EA)
    val Divider = Color(0xFFEFE6DC)
    val TextMuted = Color(0xFF8C8880)
    val TextOnDark = Color(0xFFFFFBF6)
    val TextOnLemon = White
    val Success = Color(0xFF2F9E6E)
    val Danger = Color(0xFFE2574C)
    val Warning = Color(0xFFD79A2B)
    val Star = Color(0xFFF0A93C)
    // Photo grounds
    val PhotoA = Color(0xFFF7F0E8)
    val PhotoB = Color(0xFFEDE3D8)
    val PhotoC = Color(0xFFE3D6C8)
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
    val xxl = 28.dp
    val pill = 100.dp
}

object DrovaSize {
    val button = 54.dp
    val field = 52.dp
    val navBar = 68.dp
    val appBar = 56.dp
    val icon = 20.dp
    val avatar = 44.dp
}
