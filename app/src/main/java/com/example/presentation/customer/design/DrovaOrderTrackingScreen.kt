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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaBadge
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Order tracking from the board: a map with the route, then the captain card underneath. */
@Composable
fun DrovaOrderTrackingScreen(
    activeStep: Int = 2,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    Box(modifier.fillMaxSize().background(DrovaColors.SurfaceAlt)) {
        // Stylised map: light ground, a couple of streets and the delivery route.
        Canvas(Modifier.fillMaxSize()) {
            val street = Color(0xFFD9CFD8)
            for (i in 1..6) {
                drawLine(street, Offset(0f, size.height * i / 7f), Offset(size.width, size.height * i / 7f), 6f)
            }
            for (i in 1..4) {
                drawLine(street, Offset(size.width * i / 5f, 0f), Offset(size.width * i / 5f, size.height * 0.62f), 6f)
            }
            val route = Path().apply {
                moveTo(size.width * 0.18f, size.height * 0.46f)
                quadraticTo(size.width * 0.45f, size.height * 0.34f, size.width * 0.78f, size.height * 0.2f)
            }
            drawPath(route, DrovaColors.Olive, style = Stroke(width = 10f, cap = StrokeCap.Round))
        }
        Surface(
            shape = CircleShape,
            color = DrovaColors.White,
            modifier = Modifier.padding(DrovaSpace.lg).size(38.dp),
            onClick = onBack
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = DrovaColors.Ink, modifier = Modifier.size(18.dp))
            }
        }
        Box(Modifier.align(Alignment.TopEnd).padding(top = 140.dp, end = 46.dp).size(30.dp)) {
            Box(
                Modifier.fillMaxSize().background(DrovaColors.Purple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = DrovaColors.White, modifier = Modifier.size(16.dp))
            }
        }

        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
            Surface(
                color = DrovaColors.White,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(DrovaSpace.lg)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("طلب رقم ٤٨٢١", style = DrovaText.bodyStrong)
                            Text("وصول متوقع ٢:٤٥ م", style = DrovaText.caption)
                        }
                        DrovaBadge("في الطريق")
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).background(DrovaColors.LemonSoft, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("م", style = DrovaText.h6.copy(color = DrovaColors.Purple))
                        }
                        Spacer(Modifier.width(DrovaSpace.md))
                        Column(Modifier.weight(1f)) {
                            Text("محمود سعيد", style = DrovaText.bodyStrong)
                            Text("كابتن التوصيل", style = DrovaText.caption)
                        }
                        Box(
                            Modifier.size(38.dp).background(DrovaColors.Lemon, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Phone, contentDescription = "اتصل بالكابتن", tint = DrovaColors.Purple, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("وقت الوصول", style = DrovaText.caption)
                            Text("٢:٤٥ م", style = DrovaText.bodyStrong)
                        }
                        Column {
                            Text("المسافة", style = DrovaText.caption)
                            Text("١.٢ كم", style = DrovaText.bodyStrong)
                        }
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    Surface(shape = RoundedCornerShape(DrovaRadius.pill), color = DrovaColors.Purple, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "اتصل بالكابتن",
                            style = DrovaText.button.copy(color = DrovaColors.White),
                            modifier = Modifier.padding(vertical = DrovaSpace.md),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            DrovaCustomerBottomBar(selected = 3)
        }
    }
}
