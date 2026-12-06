package com.example.presentation.customer.design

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
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaBottomBar
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.PoppinsFamily

/** Captain app - Dashboard, in the owner's reference language. */
@Composable
fun DrovaCaptainDashboardScreen(
    online: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.xl, bottom = 110.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.PrimarySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text("م", style = DrovaText.h6.copy(color = DrovaColors.PrimaryDark))
                }
                Spacer(Modifier.width(DrovaSpace.md))
                Column(Modifier.weight(1f)) {
                    Text("محمود السيد", style = DrovaText.bodyStrong.copy(fontSize = 15.sp))
                    Text(
                        if (online) "متاح للطلبات" else "مش متاح دلوقتي",
                        style = DrovaText.caption.copy(color = DrovaColors.Primary)
                    )
                }
                Switch(
                    checked = online,
                    onCheckedChange = {},
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DrovaColors.White,
                        checkedTrackColor = DrovaColors.Primary,
                        uncheckedThumbColor = DrovaColors.White,
                        uncheckedTrackColor = DrovaColors.Divider
                    )
                )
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
                        "أرباح النهاردة",
                        style = DrovaText.caption.copy(color = DrovaColors.White.copy(alpha = 0.85f))
                    )
                    Spacer(Modifier.height(DrovaSpace.xs))
                    Text(
                        "٤٢٠ ج.م",
                        style = DrovaText.priceLarge.copy(fontFamily = PoppinsFamily, fontSize = 26.sp, color = DrovaColors.White)
                    )
                    Spacer(Modifier.height(DrovaSpace.md))
                    Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.xxl)) {
                        Column {
                            Text("٨ رحلات", style = DrovaText.bodyStrong.copy(color = DrovaColors.White))
                            Text(
                                "آخر ٦ ساعات",
                                style = DrovaText.caption.copy(color = DrovaColors.White.copy(alpha = 0.75f))
                            )
                        }
                        Column {
                            Text("٤.٩ ★", style = DrovaText.bodyStrong.copy(color = DrovaColors.White))
                            Text(
                                "تقييمك",
                                style = DrovaText.caption.copy(color = DrovaColors.White.copy(alpha = 0.75f))
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))

            Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                listOf("طلبات مكتملة" to "٨", "ساعات العمل" to "٦", "بونص" to "٤٥").forEach { stat ->
                    DrovaCard(modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(DrovaSpace.md)) {
                            Text(stat.second, style = DrovaText.h5.copy(fontFamily = PoppinsFamily, fontSize = 20.sp))
                            Text(stat.first, style = DrovaText.caption.copy(fontSize = 10.sp), maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))

            Text("طلب جديد", style = DrovaText.h6.copy(fontSize = 16.sp))
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DrovaSpace.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(100.dp), color = DrovaColors.PrimarySoft) {
                            Text(
                                "يوصلك في ١٢ دقيقة",
                                style = DrovaText.caption.copy(color = DrovaColors.PrimaryDark),
                                modifier = Modifier.padding(horizontal = DrovaSpace.md, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Text("٣٥ ج.م", style = DrovaText.price.copy(fontFamily = PoppinsFamily, color = DrovaColors.PrimaryDark))
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = DrovaColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(DrovaSpace.sm))
                        Text("مطعم الشرقاوي، سموحة", style = DrovaText.body.copy(fontSize = 13.sp))
                    }
                    Spacer(Modifier.height(DrovaSpace.sm))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Home,
                            contentDescription = null,
                            tint = DrovaColors.Ink,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(DrovaSpace.sm))
                        Text(DrovaSample.address, style = DrovaText.body.copy(fontSize = 13.sp), maxLines = 1)
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(DrovaColors.MintDeep)
                            .padding(horizontal = DrovaSpace.md, vertical = DrovaSpace.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.DirectionsBike,
                            contentDescription = null,
                            tint = DrovaColors.PrimaryDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(DrovaSpace.sm))
                        Text(
                            "٤.٢ كم",
                            style = DrovaText.bodyStrong.copy(fontSize = 13.sp, color = DrovaColors.PrimaryDark)
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "١٢ دقيقة",
                            style = DrovaText.bodyStrong.copy(fontSize = 13.sp, color = DrovaColors.PrimaryDark)
                        )
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    DrovaPrimaryButton("اقبل الطلب", icon = Icons.Filled.Wallet)
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("آخر الرحلات", style = DrovaText.h6.copy(fontSize = 16.sp), modifier = Modifier.weight(1f))
                Text("شوف الكل", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Primary))
            }
            Spacer(Modifier.height(DrovaSpace.md))
            listOf(
                Triple("مطعم الشرقاوي", "٤.٢ كم · ١٢ دقيقة", "٣٥ ج.م"),
                Triple("كافيه الرصيف", "٢.٨ كم · ٩ دقايق", "٢٨ ج.م")
            ).forEach { trip ->
                DrovaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(DrovaSpace.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DrovaColors.PrimarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.DirectionsBike,
                                contentDescription = null,
                                tint = DrovaColors.PrimaryDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(DrovaSpace.md))
                        Column(Modifier.weight(1f)) {
                            Text(trip.first, style = DrovaText.bodyStrong.copy(fontSize = 13.sp), maxLines = 1)
                            Text(trip.second, style = DrovaText.caption.copy(fontSize = 10.sp), maxLines = 1)
                        }
                        Text(
                            trip.third,
                            style = DrovaText.price.copy(fontFamily = PoppinsFamily, fontSize = 13.sp, color = DrovaColors.PrimaryDark)
                        )
                    }
                }
                Spacer(Modifier.height(DrovaSpace.sm))
            }
        }
        DrovaBottomBar(
            items = listOf(
                Icons.Filled.Home to "الرئيسية",
                Icons.Filled.DirectionsBike to "رحلاتي",
                Icons.Filled.Wallet to "محفظتي",
                Icons.Filled.Person to "حسابي"
            ),
            selectedIndex = 0,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
