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
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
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
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Restaurant dashboard, matching the owner's approved Flow screen. */
@Composable
fun DrovaRestaurantDashboardScreen(modifier: Modifier = Modifier) {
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
                        painter = painterResource(id = R.drawable.avatar_chef),
                        contentDescription = "صورة المطعم",
                        modifier = Modifier.size(56.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.width(DrovaSpace.md))
                    Column(Modifier.weight(1f)) {
                        Text("مطعم أبو طارق", style = DrovaText.h5.copy(fontSize = 20.sp))
                        Text("لوحة المطعم", style = DrovaText.caption.copy(fontSize = 12.sp))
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
                    Text("مفتوح", style = DrovaText.bodyStrong.copy(fontSize = 12.sp, color = DrovaColors.PrimaryDark))
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(DrovaColors.Success))
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = true,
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
                        Text("إيراد اليوم", style = DrovaText.caption.copy(fontSize = 12.sp, color = DrovaColors.White.copy(alpha = 0.9f)))
                        Text("١٢٤٨٠ ج.م", style = DrovaText.priceLarge.copy(fontSize = 26.sp, color = DrovaColors.White))
                        Spacer(Modifier.height(DrovaSpace.md))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Receipt, contentDescription = null, tint = DrovaColors.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("الطلبات ٤٨", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.White))
                            Spacer(Modifier.width(10.dp))
                            Icon(Icons.Filled.AccessTime, contentDescription = null, tint = DrovaColors.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("قيد التحضير ٥", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.White))
                        }
                    }
                }

                Spacer(Modifier.height(DrovaSpace.lg))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(DrovaColors.White)
                        .padding(DrovaSpace.lg)
                ) {
                    Column {
                        Text("طلبات جديدة", style = DrovaText.h6.copy(fontSize = 16.sp))
                        Spacer(Modifier.height(DrovaSpace.sm))
                        listOf(
                            Triple("#١٠٤٢", "٢ برجر + بطاطس", "٢٤٠ ج.م"),
                            Triple("#١٠٤٣", "١ برجر + بطاطس + كولا", "١٦٥ ج.م")
                        ).forEach { (id, items, total) ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.Start) {
                                    Text(id, style = DrovaText.bodyStrong.copy(fontSize = 14.sp))
                                    Text(items, style = DrovaText.caption.copy(fontSize = 11.sp), maxLines = 1)
                                }
                                Spacer(Modifier.width(DrovaSpace.md))
                                Text(total, style = DrovaText.bodyStrong.copy(fontSize = 13.sp, color = DrovaColors.Ink))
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
                    }
                }

                Spacer(Modifier.height(DrovaSpace.lg))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowStatCard("٤.٧", "التقييم", Icons.Filled.Star, Modifier.weight(1f))
                    FlowStatCard("٢٣ د", "متوسط الوقت", Icons.Filled.AccessTime, Modifier.weight(1f))
                    FlowStatCard("١٤٢", "مكتملة", Icons.Filled.Inventory2, Modifier.weight(1f))
                }

                Spacer(Modifier.height(DrovaSpace.lg))

                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(DrovaColors.White)
                        .padding(DrovaSpace.lg)
                ) {
                    Column {
                        Text("إدارة القائمة", style = DrovaText.h6.copy(fontSize = 16.sp))
                        Spacer(Modifier.height(DrovaSpace.sm))
                        listOf("برجر لحم" to "٩٥ ج.م", "بطاطس" to "٣٥ ج.م").forEach { (name, price) ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Switch(
                                    checked = true,
                                    onCheckedChange = {},
                                    modifier = Modifier.height(26.dp),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = DrovaColors.White,
                                        checkedTrackColor = DrovaColors.Primary,
                                        uncheckedThumbColor = DrovaColors.White,
                                        uncheckedTrackColor = DrovaColors.Divider
                                    )
                                )
                                Spacer(Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(name, style = DrovaText.bodyStrong.copy(fontSize = 14.sp))
                                    Text(price, style = DrovaText.caption.copy(fontSize = 11.sp))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(124.dp))
            }

            FlowNavBar(
                items = listOf(
                    Triple(Icons.Filled.Home, "الرئيسية", true),
                    Triple(Icons.Filled.Receipt, "الطلبات", false),
                    Triple(Icons.Filled.MenuBook, "القائمة", false),
                    Triple(Icons.Filled.Person, "حسابي", false)
                ),
                centerIcon = Icons.Filled.Storefront,
                centerLabel = "المطعم"
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}
