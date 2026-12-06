package com.example.presentation.customer.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.PoppinsFamily

/** Customer home, matching the owner's reference screen item for item. */
@Composable
fun DrovaHomeScreen(modifier: Modifier = Modifier, initialScroll: Int = 0) {
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState(initialScroll))
                .padding(horizontal = DrovaSpace.screen)
        ) {
            Spacer(Modifier.height(DrovaSpace.lg))

            // Delivery address + bell
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = DrovaColors.Primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(DrovaSpace.sm))
                Column(Modifier.weight(1f)) {
                    Text("التوصيل إلى", style = DrovaText.caption.copy(fontSize = 10.sp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "سموحة - شارع الجمهورية",
                            style = DrovaText.bodyStrong.copy(fontSize = 13.sp),
                            maxLines = 1
                        )
                        Icon(
                            Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = DrovaColors.Ink,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Icon(
                    Icons.Filled.NotificationsNone,
                    contentDescription = "الإشعارات",
                    tint = DrovaColors.Ink,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.height(DrovaSpace.md))

            // Search + filter
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = DrovaColors.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(start = DrovaSpace.lg, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = DrovaColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(DrovaSpace.md))
                    Text(
                        "دور على منتجات...",
                        style = DrovaText.body.copy(color = DrovaColors.TextMuted),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        Modifier
                            .size(width = 46.dp, height = 40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DrovaColors.Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Tune,
                            contentDescription = "فلترة",
                            tint = DrovaColors.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(DrovaSpace.lg))

            // Promo banner
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(158.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(listOf(DrovaColors.MintDeep, DrovaColors.Mint))
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.basket_cutout),
                    contentDescription = "سلة خضار وفاكهة",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 14.dp, y = 10.dp)
                        .height(150.dp)
                )
                Column(
                    Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = DrovaSpace.lg, end = 130.dp)
                ) {
                    Text(
                        "خضار وفاكهة طازة",
                        style = DrovaText.bodyStrong.copy(fontSize = 13.sp, color = DrovaColors.PrimaryDark)
                    )
                    Text(
                        "خصم لحد ٣٠٪",
                        style = DrovaText.h5.copy(fontSize = 20.sp, color = DrovaColors.Ink)
                    )
                    Spacer(Modifier.height(DrovaSpace.md))
                    Surface(shape = RoundedCornerShape(100.dp), color = DrovaColors.Primary) {
                        Text(
                            "اطلب دلوقتي",
                            style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.White),
                            modifier = Modifier.padding(horizontal = DrovaSpace.lg, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(DrovaSpace.lg))

            // Categories: four across, two rows
            val cats = listOf(
                "فاكهة" to R.drawable.photo_apples,
                "خضار" to R.drawable.photo_veg,
                "ألبان" to R.drawable.photo_dairy,
                "مشروبات" to R.drawable.photo_drink,
                "سناكس" to R.drawable.photo_snack,
                "مخبوزات" to R.drawable.photo_bakery,
                "لحوم" to R.drawable.photo_meat,
                "المزيد" to 0
            )
            cats.chunked(4).forEach { row ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)
                ) {
                    row.forEach { (label, res) ->
                        Column(
                            Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(DrovaColors.White),
                                contentAlignment = Alignment.Center
                            ) {
                                if (res != 0) {
                                    Image(
                                        painter = painterResource(id = res),
                                        contentDescription = label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                } else {
                                    Icon(
                                        Icons.Filled.Widgets,
                                        contentDescription = label,
                                        tint = DrovaColors.Primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                label,
                                style = DrovaText.caption.copy(fontSize = 10.sp, color = DrovaColors.Ink),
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
                Text("عروض سريعة", style = DrovaText.h6.copy(fontSize = 16.sp))
                Spacer(Modifier.width(DrovaSpace.sm))
                Surface(shape = RoundedCornerShape(100.dp), color = DrovaColors.White) {
                    Text(
                        "\u206602 : 42 : 30\u2069",
                        style = DrovaText.caption.copy(
                            fontFamily = PoppinsFamily,
                            fontSize = 10.sp,
                            color = DrovaColors.Ink
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Text("شوف الكل", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Primary))
            }
            Spacer(Modifier.height(DrovaSpace.md))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                ProductCard(R.drawable.photo_apples, "تفاح أحمر", "١ كجم", "٢٤.٥٠", Modifier.weight(1f))
                ProductCard(R.drawable.photo_veg, "خضار طازة", "١ كجم", "١٨.٠٠", Modifier.weight(1f))
                ProductCard(R.drawable.photo_drink, "عصير برتقان", "١ لتر", "٢٢.٧٥", Modifier.weight(1f))
            }

            Spacer(Modifier.height(DrovaSpace.lg))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("الأكثر مبيعاً", style = DrovaText.h6.copy(fontSize = 16.sp), modifier = Modifier.weight(1f))
                Text("شوف الكل", style = DrovaText.caption.copy(fontSize = 11.sp, color = DrovaColors.Primary))
            }
            Spacer(Modifier.height(DrovaSpace.md))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                ProductCard(R.drawable.photo_bakery, "عيش بلدي", "١ رغيف", "٥.٠٠", Modifier.weight(1f))
                ProductCard(R.drawable.photo_dairy, "لبن طازة", "١ لتر", "٣٢.٠٠", Modifier.weight(1f))
                ProductCard(R.drawable.photo_meat, "لحمة بلدي", "١ كجم", "٢٤٠.٠٠", Modifier.weight(1f))
            }
            Spacer(Modifier.height(96.dp))
        }

        DrovaCustomerBottomBar(selected = 0)
    }
}

@Composable
private fun ProductCard(res: Int, name: String, weight: String, price: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(20.dp), color = DrovaColors.White, modifier = modifier) {
        Column(Modifier.padding(8.dp)) {
            Image(
                painter = painterResource(id = res),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.height(6.dp))
            Text(name, style = DrovaText.bodyStrong.copy(fontSize = 12.sp), maxLines = 1)
            Text(weight, style = DrovaText.caption.copy(fontSize = 10.sp))
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$price ج.م",
                    style = DrovaText.price.copy(fontFamily = PoppinsFamily, fontSize = 13.sp),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "ضيف للسلة",
                        tint = DrovaColors.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
