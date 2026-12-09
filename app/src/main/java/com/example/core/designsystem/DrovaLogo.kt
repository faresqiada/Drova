package com.example.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

/**
 * Approved DROVA Mark:
 * Precision reproduction of the aerodynamic "D" symbol with top-left wing spur
 * and inner dynamic flow contour.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun DrovaMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = DrovaPrimary,
    innerTint: Color = DrovaAccent
) {
    Image(
        painter = painterResource(id = com.example.R.drawable.drova_mark),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .testTag("drova_logo_mark")
    )
}

@Composable
fun DrovaBrandLogo(
    modifier: Modifier = Modifier,
    markSize: Dp = 56.dp,
    showTagline: Boolean = true,
    isDarkBackground: Boolean = false,
    taglineArabic: String = "منظومة التوصيل الذكية",
    taglineEnglish: String = "Smart Delivery Ecosystem"
) {
    val primaryTextColor = if (isDarkBackground) Color.White else DrovaTextPrimary
    val subTextColor = if (isDarkBackground) Color(0xFF94A3B8) else DrovaTextMuted
    val markTint = if (isDarkBackground) Color.White else DrovaDeep
    val markInner = if (isDarkBackground) DrovaAccent else DrovaPrimary

    Column(
        modifier = modifier.testTag("drova_brand_logo"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DrovaMark(
            size = markSize,
            tint = markTint,
            innerTint = markInner
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "DROVA",
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                fontSize = if (markSize > 64.dp) 34.sp else 26.sp,
                color = primaryTextColor
            )
        )

        if (showTagline) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = taglineArabic,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = DrovaPrimary
                )
            )
            Text(
                text = taglineEnglish.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.5.sp,
                    fontSize = 10.sp,
                    color = subTextColor
                )
            )
        }
    }
}
