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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaBadge
import com.example.ui.drova.DrovaBottomBar
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.PoppinsFamily

/** Captain app - Dashboard, drawn on the board tokens. */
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
                .padding(top = DrovaSpace.xl, bottom = 96.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Text(if (online) "متاح للطلبات" else "مش متاح دلوقتي", style = DrovaText.caption)
                }
                Switch(
                    checked = online,
                    onCheckedChange = {},
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DrovaColors.Purple,
                        checkedTrackColor = DrovaColors.Lemon,
                        uncheckedThumbColor = DrovaColors.White,
                        uncheckedTrackColor = DrovaColors.Divider
                    )
                )
            }
            Spacer(Modifier.height(DrovaSpace.lg))

            DrovaCard(color = DrovaColors.Purple, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DrovaSpace.lg)) {
                    Text("أرباح النهاردة", style = DrovaText.small.copy(color = DrovaColors.TextOnDark.copy(alpha = 0.7f)))
                    Spacer(Modifier.height(DrovaSpace.xs))
                    Text("٤٢٠ ج.م", style = DrovaText.priceLarge.copy(fontFamily = PoppinsFamily, color = DrovaColors.Lemon))
                    Spacer(Modifier.height(DrovaSpace.md))
                    Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.xl)) {
                        Column {
                            Text("٨ رحلات", style = DrovaText.bodyStrong.copy(color = DrovaColors.TextOnDark))
                            Text("آخر ٦ ساعات", style = DrovaText.caption.copy(color = DrovaColors.TextOnDark.copy(alpha = 0.6f)))
                        }
                        Column {
                            Text("٤.٩ ★", style = DrovaText.bodyStrong.copy(color = DrovaColors.TextOnDark))
                            Text("تقييمك", style = DrovaText.caption.copy(color = DrovaColors.TextOnDark.copy(alpha = 0.6f)))
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))

            Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                listOf("طلبات مكتملة" to "٨", "ساعات العمل" to "٦", "بونص" to "٤٥").forEach { stat ->
                    DrovaCard(modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(DrovaSpace.md)) {
                            Text(stat.second, style = DrovaText.h6.copy(fontFamily = PoppinsFamily))
                            Text(stat.first, style = DrovaText.caption, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))

            Text("طلب جديد", style = DrovaText.h6)
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DrovaSpace.md)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DrovaBadge("يوصلك في ١٢ دقيقة", background = DrovaColors.LemonSoft)
                        Spacer(Modifier.weight(1f))
                        Text("٣٥ ج.م", style = DrovaText.price.copy(color = DrovaColors.Purple))
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = DrovaColors.Olive, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(DrovaSpace.sm))
                        Text("مطعم الشرقاوي، سموحة", style = DrovaText.body)
                    }
                    Spacer(Modifier.height(DrovaSpace.sm))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(DrovaSpace.sm))
                        Text(DrovaSample.address, style = DrovaText.body, maxLines = 1)
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(DrovaRadius.md))
                            .background(DrovaColors.SurfaceAlt),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DirectionsBike, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(DrovaSpace.sm))
                            Text("٤.٢ كم · ١٢ دقيقة", style = DrovaText.caption.copy(color = DrovaColors.Ink))
                        }
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                    DrovaPrimaryButton("اقبل الطلب", icon = Icons.Filled.Wallet)
                }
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
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = DrovaSpace.screen, vertical = DrovaSpace.lg)
        )
    }
}
