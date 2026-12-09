package com.example.presentation.customer.design

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.drovaDeliveryWindow
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Captain dashboard, matching the owner's approved Flow screen. */
@Composable
fun DrovaCaptainDashboardScreen(
    online: Boolean = true,
    modifier: Modifier = Modifier
) {
    FlowPage(modifier) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = DrovaSpace.screen)
            ) {
                Spacer(Modifier.height(DrovaSpace.lg))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.avatar_captain),
                        contentDescription = "صورة الكابتن",
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.width(DrovaSpace.md))
                    Column(Modifier.weight(1f)) {
                        Text("أهلاً يا كريم", style = DrovaText.h5.copy(fontSize = 20.sp))
                        Text("كابتن دروفا", style = DrovaText.caption.copy(fontSize = 12.sp))
                    }
                    FlowBell()
                }

                Spacer(Modifier.height(DrovaSpace.sm))

                Row(
                    Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(DrovaColors.PrimarySoft)
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (online) "متصل الآن" else "مش متصل",
                        style = DrovaText.bodyStrong.copy(fontSize = 12.sp, color = DrovaColors.PrimaryDark)
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier.size(8.dp).clip(CircleShape).background(DrovaColors.Success)
                    )
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = online,
                        onCheckedChange = {},
                        modifier = Modifier.height(28.dp),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DrovaColors.White,
                            checkedTrackColor = DrovaColors.Primary,
                            uncheckedThumbColor = DrovaColors.White,
                            uncheckedTrackColor = DrovaColors.Divider
                        )
                    )
                }

                Spacer(Modifier.height(DrovaSpace.md))

                // Earnings
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(DrovaColors.Primary, DrovaColors.PrimaryDark)))
                ) {
                    NeonChart(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                            .size(width = 150.dp, height = 96.dp)
                    )
                    Column(
                        Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text("أرباح اليوم", style = DrovaText.caption.copy(fontSize = 12.sp, color = DrovaColors.White.copy(alpha = 0.9f)))
                        Text(
                            "٣٤٠ ج.م",
                            style = DrovaText.priceLarge.copy(fontSize = 28.sp, color = DrovaColors.White)
                        )
                        Spacer(Modifier.height(DrovaSpace.md))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccessTime, contentDescription = null, tint = DrovaColors.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("الساعات ٦:٤٥", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.White))
                            Spacer(Modifier.width(10.dp))
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = DrovaColors.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("الرحلات ١٢", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.White))
                        }
                    }
                }

                Spacer(Modifier.height(DrovaSpace.md))

                // Current trip
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(DrovaColors.White)
                        .padding(DrovaSpace.md)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("الرحلة الحالية", style = DrovaText.h6.copy(fontSize = 16.sp), modifier = Modifier.weight(1f))
                            FlowPill(drovaDeliveryWindow(15))
                        }
                        Spacer(Modifier.height(DrovaSpace.md))
                        Row(verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(9.dp).clip(CircleShape).background(DrovaColors.Success))
                                    Spacer(Modifier.width(8.dp))
                                    Text("مطعم أبو طارق", style = DrovaText.bodyStrong.copy(fontSize = 14.sp))
                                }
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    Modifier
                                        .padding(start = 4.dp)
                                        .size(width = 1.dp, height = 18.dp)
                                        .background(DrovaColors.Divider)
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = DrovaColors.Danger,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("٦ أكتوبر - الحي السريع", style = DrovaText.body.copy(fontSize = 13.sp), maxLines = 1)
                                }
                            }
                            Spacer(Modifier.width(DrovaSpace.md))
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(DrovaColors.Primary)
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text("ابدأ الرحلة", style = DrovaText.button.copy(fontSize = 13.sp, color = DrovaColors.White))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(DrovaSpace.lg))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowStatCard("١٢", "رحلات مكتملة", Icons.Filled.Inventory2, Modifier.weight(1f))
                    FlowStatCard("٩٦٪", "نسبة القبول", Icons.Filled.TrackChanges, Modifier.weight(1f))
                    FlowStatCard("٤.٨", "التقييم", Icons.Filled.Star, Modifier.weight(1f))
                }

                Spacer(Modifier.height(DrovaSpace.lg))

                Text("الطلبات القريبة", style = DrovaText.h6.copy(fontSize = 17.sp))
                Spacer(Modifier.height(DrovaSpace.sm))

                listOf(
                    Triple("#١٢٣٤", "مطعم أبو طارق", "٢.٤ كم" to "٤٥ ج.م"),
                    Triple("#١٢٣٥", "مطعم البركة", "٣.١ كم" to "٥٨ ج.م")
                ).forEach { (id, place, meta) ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(DrovaColors.White)
                            .padding(horizontal = DrovaSpace.lg, vertical = DrovaSpace.lg)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("طلب $id", style = DrovaText.bodyStrong.copy(fontSize = 14.sp))
                                Text(place, style = DrovaText.caption.copy(fontSize = 11.sp), maxLines = 1)
                            }
                            Spacer(Modifier.width(DrovaSpace.md))
                            Column(horizontalAlignment = Alignment.Start) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = DrovaColors.TextMuted,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(meta.first, style = DrovaText.caption.copy(fontSize = 11.sp))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    meta.second,
                                    style = DrovaText.bodyStrong.copy(fontSize = 12.sp, color = DrovaColors.Ink)
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(DrovaColors.Primary)
                                    .padding(horizontal = 20.dp, vertical = 9.dp)
                            ) {
                                Text("قبول", style = DrovaText.button.copy(fontSize = 13.sp, color = DrovaColors.White))
                            }
                        }
                    }
                    Spacer(Modifier.height(DrovaSpace.sm))
                }
                Spacer(Modifier.height(124.dp))
            }

            FlowNavBar(
                items = listOf(
                    Triple(Icons.Filled.Home, "الرئيسية", true),
                    Triple(Icons.Filled.Route, "الرحلات", false),
                    Triple(Icons.Filled.Wallet, "الأرباح", false),
                    Triple(Icons.Filled.Person, "حسابي", false)
                ),
                centerIcon = Icons.Filled.Map,
                centerLabel = "الخريطة"
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}
