package com.example.presentation.customer.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Page ground from the approved Flow screens: mint at the top, warm cream at the bottom. */
@Composable
fun FlowPage(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DrovaColors.Mint, DrovaColors.Cream)))
    ) { content() }
}

/** Neon trend line on the teal earnings card. */
@Composable
fun NeonChart(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val pts = listOf(
            0.02f to 0.72f, 0.18f to 0.55f, 0.33f to 0.62f, 0.48f to 0.40f,
            0.62f to 0.52f, 0.78f to 0.22f, 0.97f to 0.10f
        )
        val path = Path()
        pts.forEachIndexed { i, (fx, fy) ->
            val x = w * fx
            val y = h * fy
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, DrovaColors.ChartLine.copy(alpha = 0.25f), style = Stroke(width = 14f, cap = StrokeCap.Round))
        drawPath(path, DrovaColors.ChartLine, style = Stroke(width = 5f, cap = StrokeCap.Round))
        drawCircle(DrovaColors.ChartLine.copy(alpha = 0.35f), radius = 10f, center = Offset(w * 0.97f, h * 0.10f))
        drawCircle(DrovaColors.ChartLine, radius = 5f, center = Offset(w * 0.97f, h * 0.10f))
    }
}

/** White pill used for status and small labels. */
@Composable
fun FlowPill(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = DrovaColors.PrimarySoft,
    textColor: Color = DrovaColors.PrimaryDark,
    fontSize: Int = 12
) {
    Box(
        modifier
            .clip(RoundedCornerShape(100.dp))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(text, style = DrovaText.caption.copy(fontSize = fontSize.sp, color = textColor), maxLines = 1)
    }
}

/** One white stat card: value on top, label under it, 3D-free icon on the side. */
@Composable
fun FlowStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = DrovaColors.Primary
) {
    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(DrovaColors.White)
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(value, style = DrovaText.bodyStrong.copy(fontSize = 16.sp, color = DrovaColors.Ink), maxLines = 1)
                Text(label, style = DrovaText.caption.copy(fontSize = 10.sp), maxLines = 1)
            }
            Spacer(Modifier.width(6.dp))
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

/** Small white circle button with a red dot, used for the bell in every Flow header. */
@Composable
fun FlowBell(modifier: Modifier = Modifier) {
    Box(modifier.size(40.dp)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(DrovaColors.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.NotificationsNone,
                contentDescription = "الإشعارات",
                tint = DrovaColors.Ink,
                modifier = Modifier.size(20.dp)
            )
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-6).dp, y = 6.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(DrovaColors.Danger)
        )
    }
}

/** Floating white bottom bar from the Flow screens, with the raised teal action circle. */
@Composable
fun FlowNavBar(
    items: List<Triple<ImageVector, String, Boolean>>,
    centerIcon: ImageVector,
    centerLabel: String,
    modifier: Modifier = Modifier,
    badge: Int = 0
) {
    Box(modifier.fillMaxWidth().padding(horizontal = DrovaSpace.md)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(DrovaColors.White)
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.take(2).forEach { (icon, label, active) -> FlowNavItem(icon, label, active) }
            Spacer(Modifier.width(58.dp))
            items.drop(2).forEach { (icon, label, active) -> FlowNavItem(icon, label, active) }
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .size(54.dp)
                .clip(CircleShape)
                .background(DrovaColors.Primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(centerIcon, contentDescription = centerLabel, tint = DrovaColors.White, modifier = Modifier.size(24.dp))
            if (badge > 0) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.Danger),
                    contentAlignment = Alignment.Center
                ) {
                    Text(drovaNum(badge), style = DrovaText.caption.copy(fontSize = 8.sp, color = DrovaColors.White))
                }
            }
        }
    }
}

@Composable
private fun FlowNavItem(icon: ImageVector, label: String, active: Boolean) {
    val tint = if (active) DrovaColors.Primary else DrovaColors.TextMuted
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = DrovaText.caption.copy(fontSize = 9.sp, color = tint), maxLines = 1)
    }
}

/** Customer bottom bar in the Flow style: home, categories, cart, orders, profile. */
@Composable
fun DrovaCustomerBottomBar(modifier: Modifier = Modifier, selected: Int = 0, cartCount: Int = 0) {
    FlowNavBar(
        items = listOf(
            Triple(Icons.Filled.Home, "الرئيسية", selected == 0),
            Triple(Icons.Filled.Widgets, "الأقسام", selected == 1),
            Triple(Icons.Filled.Receipt, "الطلبات", selected == 3),
            Triple(Icons.Filled.Person, "حسابي", selected == 4)
        ),
        centerIcon = Icons.Filled.ShoppingCart,
        centerLabel = "السلة",
        modifier = modifier,
        badge = cartCount
    )
}

/** Arabic-Indic digits, so counters match the approved screens. */
fun drovaNum(n: Int): String = n.toString()
    .map { if (it.isDigit()) ('\u0660' + (it - '0')) else it }
    .joinToString("")
