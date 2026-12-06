package com.example.ui.drova

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Board type system: Poppins for headings, Roboto for body text.
 * Poppins carries no Arabic glyphs, so Arabic copy uses Cairo, which is the
 * closest widely used geometric Arabic face to Poppins.
 */
val PoppinsFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

val CairoFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

private val tight = LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None)

object DrovaText {
    // H5 - screen titles
    val h5 = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp, lineHeightStyle = tight, color = DrovaColors.Ink)
    val h6 = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp, lineHeightStyle = tight, color = DrovaColors.Ink)
    val title = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp, lineHeightStyle = tight, color = DrovaColors.Ink)
    val body = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp, lineHeightStyle = tight, color = DrovaColors.Ink)
    val bodyStrong = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 22.sp, lineHeightStyle = tight, color = DrovaColors.Ink)
    val small = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp, lineHeightStyle = tight, color = DrovaColors.TextMuted)
    val button = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp, lineHeightStyle = tight)
    val caption = TextStyle(fontFamily = CairoFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 16.sp, lineHeightStyle = tight, color = DrovaColors.TextMuted)
    // Latin numerals / prices
    val price = TextStyle(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, color = DrovaColors.Ink)
    val priceLarge = TextStyle(fontFamily = PoppinsFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, color = DrovaColors.Ink)
}

val DrovaTypography = Typography(
    headlineLarge = DrovaText.title,
    headlineMedium = DrovaText.h5,
    headlineSmall = DrovaText.h6,
    titleMedium = DrovaText.bodyStrong,
    bodyLarge = DrovaText.body,
    bodyMedium = DrovaText.body,
    bodySmall = DrovaText.small,
    labelLarge = DrovaText.button,
    labelSmall = DrovaText.caption
)
