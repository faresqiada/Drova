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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaBadge
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaDot
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** 11 - Order tracking */
@Composable
fun DrovaOrderTrackingScreen(
    activeStep: Int = 2,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    val steps = listOf("تم تأكيد الطلب", "المطعم بيحضّر", "الكابتن في الطريق", "اتسلم")
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DrovaSpace.screen)
            .padding(top = DrovaSpace.lg, bottom = DrovaSpace.xxl)
    ) {
        DrovaTopBar(title = "تتبع الطلب", onBack = onBack)
        Spacer(Modifier.height(DrovaSpace.md))
        // Map plate: real map tiles come with the MapLibre screen, this is the layout slot.
        Box(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(DrovaRadius.lg))
                .background(DrovaColors.SurfaceAlt)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val grid = 40.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(DrovaColors.Divider.copy(alpha = 0.5f), Offset(x, 0f), Offset(x, size.height), 1f)
                    x += grid
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(DrovaColors.Divider.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), 1f)
                    y += grid
                }
                val route = Path().apply {
                    moveTo(size.width * 0.15f, size.height * 0.8f)
                    cubicTo(
                        size.width * 0.35f, size.height * 0.55f,
                        size.width * 0.5f, size.height * 0.9f,
                        size.width * 0.85f, size.height * 0.25f
                    )
                }
                drawPath(route, DrovaColors.Purple, style = Stroke(width = 6f, cap = StrokeCap.Round))
                drawCircle(DrovaColors.Lemon, radius = 12f, center = Offset(size.width * 0.15f, size.height * 0.8f))
                drawCircle(DrovaColors.Purple, radius = 14f, center = Offset(size.width * 0.85f, size.height * 0.25f))
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(DrovaSpace.md),
                shape = RoundedCornerShape(DrovaRadius.pill),
                color = DrovaColors.White
            ) {
                Text("١٢ دقيقة", style = DrovaText.caption.copy(color = DrovaColors.Ink), modifier = Modifier.padding(horizontal = DrovaSpace.md, vertical = DrovaSpace.xs))
            }
        }
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaCard(modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.Purple),
                    contentAlignment = Alignment.Center
                ) { Text("م", style = DrovaText.h6.copy(color = DrovaColors.Lemon)) }
                Spacer(Modifier.width(DrovaSpace.md))
                Column(Modifier.weight(1f)) {
                    Text("محمود السيد", style = DrovaText.bodyStrong)
                    Text("موتوسيكل · أ ب ج ٢٤٥", style = DrovaText.caption)
                }
                DrovaBadge("٤.٩ ★", background = DrovaColors.LemonSoft)
                Spacer(Modifier.width(DrovaSpace.sm))
                Surface(shape = CircleShape, color = DrovaColors.Lemon, modifier = Modifier.size(36.dp)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Call, contentDescription = "اتصل", tint = DrovaColors.Purple, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        Text("حالة الطلب", style = DrovaText.h6)
        Spacer(Modifier.height(DrovaSpace.md))
        steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (index <= activeStep) {
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(DrovaColors.Purple),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = DrovaColors.Lemon, modifier = Modifier.size(12.dp))
                        }
                    } else {
                        DrovaDot(color = DrovaColors.Divider, dotSize = 22)
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .height(26.dp)
                                .background(if (index < activeStep) DrovaColors.Purple else DrovaColors.Divider)
                        )
                    }
                }
                Spacer(Modifier.width(DrovaSpace.md))
                Text(
                    step,
                    style = if (index <= activeStep) DrovaText.bodyStrong else DrovaText.body.copy(color = DrovaColors.TextMuted)
                )
            }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaCard(modifier = Modifier.fillMaxWidth(), color = DrovaColors.LemonSoft) {
            Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                Text("إجمالي الطلب", style = DrovaText.bodyStrong, modifier = Modifier.weight(1f))
                Text(DrovaSample.total, style = DrovaText.priceLarge.copy(color = DrovaColors.Purple))
            }
        }
    }
}
