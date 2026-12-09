package com.example.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DrovaCream
import com.example.ui.theme.DrovaMint

/**
 * The approved Flow page ground: mint at the top, warm cream at the bottom.
 * Applied to a screen root (Scaffold modifier or page Box) so the gradient sits
 * behind the transparent surfaces instead of under an opaque background colour.
 */
fun Modifier.drovaPageGradient(): Modifier =
    background(Brush.verticalGradient(listOf(DrovaMint, DrovaCream)))

@Composable
fun DrovaPageBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.fillMaxSize().drovaPageGradient(), content = content)
}

/**
 * The mark the owner approved: his own Drova artwork (green D with the eagle head),
 * the same art the launcher icon ships with (res/drawable-nodpi/drova_mark.png).
 */
@Composable
fun DrovaApprovedMark(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(androidx.compose.ui.graphics.Color(0xFFF2EDDA)),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.drova_mark),
            contentDescription = "DROVA",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(0.78f)
        )
    }
}
