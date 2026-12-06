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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaBottomBar
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaSecondaryButton
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.PoppinsFamily

/** Restaurant app - Dashboard, in the owner's reference language. */
@Composable
fun DrovaRestaurantDashboardScreen(modifier: Modifier = Modifier) {
    val bars = listOf(0.35f, 0.55f, 0.4f, 0.75f, 0.6f, 0.9f, 0.5f)
    Box(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.xl, bottom = 110.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("مطعم الشرقاوي", style = DrovaText.h5.copy(fontSize = 20.sp))
                    Text(
                        "مفتوح · بيستقبل أوردرات",
                        style = DrovaText.caption.copy(color = DrovaColors.Primary)
                    )
                }
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = "الإشعارات",
                        tint = DrovaColors.Ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(DrovaColors.Primary, DrovaColors.PrimaryDark)))
            ) {
                Column(Modifier.padding(DrovaSpace.lg)) {
                    Text(
                        "إيراد النهاردة",
                        style = DrovaText.caption.copy(color = DrovaColors.White.copy(alpha = 0.85f))
                    )
                    Spacer(Modifier.height(DrovaSpace.xs))
                    Text(
                        "٣٤٥٠ ج.م",
                        style = DrovaText.priceLarge.copy(fontFamily = PoppinsFamily, fontSize = 26.sp, color = DrovaColors.White)
                    )
                    Spacer(Modifier.height(DrovaSpace.sm))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(100.dp), color = DrovaColors.White) {
                            Text(
                                "+١٨٪ عن أمس",
                                style = DrovaText.caption.copy(color = DrovaColors.PrimaryDark),
                                modifier = Modifier.padding(horizontal = DrovaSpace.md, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.width(DrovaSpace.sm))
                        Text(
                            "٢٤ طلب",
                            style = DrovaText.caption.copy(color = DrovaColors.White.copy(alpha = 0.85f))
                        )
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))

            Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                listOf("طلبات جديدة" to "٥", "في التحضير" to "٣", "خلصت" to "١٦").forEach { stat ->
                    DrovaCard(modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(DrovaSpace.md)) {
                            Text(stat.second, style = DrovaText.h5.copy(fontFamily = PoppinsFamily, fontSize = 20.sp))
                            Text(stat.first, style = DrovaText.caption.copy(fontSize = 10.sp), maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))

            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DrovaSpace.md)) {
                    Text("طلبات آخر الأسبوع", style = DrovaText.bodyStrong.copy(fontSize = 13.sp))
                    Spacer(Modifier.height(DrovaSpace.md))
                    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
                        val gap = size.width / (bars.size * 2f)
                        bars.forEachIndexed { index, value ->
                            val barHeight = size.height * value
                            val x = gap + index * gap * 2f
                            drawRoundRect(
                                color = if (index == bars.lastIndex - 1) DrovaColors.Primary else DrovaColors.PrimarySoft,
                                topLeft = Offset(x, size.height - barHeight),
                                size = Size(gap, barHeight),
                                cornerRadius = CornerRadius(gap / 2f, gap / 2f)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))

            Text("أحدث الطلبات", style = DrovaText.h6.copy(fontSize = 16.sp))
            Spacer(Modifier.height(DrovaSpace.md))
            listOf(
                Triple("أوردر #١٢٤٨", "شاورما فراخ × ٢ · كشري وسط", "١٤٠ ج.م")
            ).forEach { order ->
                DrovaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(DrovaSpace.md)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Receipt,
                                contentDescription = null,
                                tint = DrovaColors.Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(DrovaSpace.sm))
                            Text(order.first, style = DrovaText.bodyStrong.copy(fontSize = 13.sp), modifier = Modifier.weight(1f))
                            Text(order.third, style = DrovaText.price.copy(fontFamily = PoppinsFamily, color = DrovaColors.PrimaryDark))
                        }
                        Spacer(Modifier.height(DrovaSpace.xs))
                        Text(order.second, style = DrovaText.caption, maxLines = 1)
                        Spacer(Modifier.height(DrovaSpace.md))
                        Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
                            DrovaPrimaryButton("اقبل", modifier = Modifier.weight(1f))
                            DrovaSecondaryButton("ارفض", modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(DrovaSpace.sm))
            }
            Text(
                "شوف كل الطلبات",
                style = DrovaText.caption.copy(fontSize = 12.sp, color = DrovaColors.Primary),
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(DrovaSpace.lg))
        }
        DrovaBottomBar(
            items = listOf(
                Icons.Filled.Home to "الرئيسية",
                Icons.Filled.Notifications to "طلبات",
                Icons.Filled.Receipt to "المنيو",
                Icons.Filled.Person to "حسابي"
            ),
            selectedIndex = 0,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
