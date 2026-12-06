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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Customer home, matching the owner's approved Flow screen. */
@Composable
fun DrovaHomeScreen(modifier: Modifier = Modifier, initialScroll: Int = 0) {
    FlowPage(modifier) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState(initialScroll))
                    .padding(horizontal = DrovaSpace.screen)
            ) {
                Spacer(Modifier.height(DrovaSpace.lg))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = DrovaColors.Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(Modifier.weight(1f)) {
                        Text("التوصيل إلى", style = DrovaText.caption.copy(fontSize = 11.sp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "٦ أكتوبر - شارع النخيل",
                                style = DrovaText.bodyStrong.copy(fontSize = 15.sp, color = DrovaColors.Ink),
                                maxLines = 1
                            )
                            Icon(
                                Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = DrovaColors.Ink,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    FlowBell()
                }

                Spacer(Modifier.height(DrovaSpace.md))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(DrovaColors.White)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = null,
                                tint = DrovaColors.TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("ابحث عن منتجات...", style = DrovaText.body.copy(fontSize = 13.sp, color = DrovaColors.TextMuted))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(DrovaColors.Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "فلترة", tint = DrovaColors.White, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(Modifier.height(DrovaSpace.md))

                // Promo banner
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(DrovaColors.PrimarySoft, DrovaColors.Mint)))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.flow_basket),
                        contentDescription = "سلة خضار وفاكهة",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-6).dp, y = 6.dp)
                            .height(120.dp)
                    )
                    Column(
                        Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 14.dp, end = 132.dp)
                    ) {
                        Text(
                            "خضار وفاكهة طازة",
                            style = DrovaText.bodyStrong.copy(fontSize = 15.sp, color = DrovaColors.PrimaryDark)
                        )
                        Text(
                            "خصم لحد ٣٠٪",
                            style = DrovaText.h5.copy(fontSize = 19.sp, color = DrovaColors.Ink)
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(DrovaColors.Primary)
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "اطلب دلوقتي",
                                    style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.White)
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Filled.ArrowBack,
                                    contentDescription = null,
                                    tint = DrovaColors.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(DrovaSpace.lg))

                // Categories, four across
                val cats = listOf(
                    "فاكهة" to R.drawable.cat_fruit,
                    "خضار" to R.drawable.cat_veg,
                    "ألبان" to R.drawable.cat_dairy,
                    "مشروبات" to R.drawable.cat_drinks,
                    "سناكس" to R.drawable.cat_snacks,
                    "مخبوزات" to R.drawable.cat_bakery,
                    "لحوم" to R.drawable.cat_meat,
                    "المزيد" to R.drawable.cat_more
                )
                cats.chunked(4).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (label, res) ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(66.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(DrovaColors.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = res),
                                        contentDescription = label,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(46.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    label,
                                    style = DrovaText.caption.copy(
                                        fontSize = 12.sp,
                                        color = DrovaColors.Ink,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                }

                // Flash deals
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("عروض سريعة", style = DrovaText.h6.copy(fontSize = 17.sp), modifier = Modifier.weight(1f))
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("٠٢", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Ink))
                            Text(" : ", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Ink))
                            Text("٤٢", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Ink))
                            Text(" : ", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Ink))
                            Text("٣٠", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Ink))
                        }
                    }
                    Spacer(Modifier.width(DrovaSpace.md))
                    Text("شوف الكل", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Primary))
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = null,
                        tint = DrovaColors.Primary,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Spacer(Modifier.height(DrovaSpace.md))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowProductCard(R.drawable.prod_banana, "موز", "١ كجم", "١٢.٥", Modifier.weight(1f))
                    FlowProductCard(R.drawable.prod_apple, "تفاح أحمر", "١ كجم", "٤٥", Modifier.weight(1f))
                    FlowProductCard(R.drawable.prod_orange, "برتقال", "١ كجم", "٨٥", Modifier.weight(1f))
                }
                Spacer(Modifier.height(96.dp))
            }

            DrovaCustomerBottomBar(selected = 0)
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun FlowProductCard(res: Int, name: String, weight: String, price: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(DrovaColors.White)
            .padding(8.dp)
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(88.dp), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = res),
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(80.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(name, style = DrovaText.bodyStrong.copy(fontSize = 13.sp), maxLines = 1)
            Text(weight, style = DrovaText.caption.copy(fontSize = 10.sp), maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$price ج.م",
                    style = DrovaText.bodyStrong.copy(fontSize = 13.sp, color = DrovaColors.Ink),
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.PrimarySoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "ضيف للسلة",
                        tint = DrovaColors.PrimaryDark,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
