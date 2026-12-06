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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaBadge
import com.example.ui.drova.DrovaBottomBar
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaPrice
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaRating
import com.example.ui.drova.DrovaSearchField
import com.example.ui.drova.DrovaSectionHeader
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** 4 - Home */
@Composable
fun DrovaHomeScreen(
    userName: String = "فارس",
    modifier: Modifier = Modifier,
    onOpenCategories: () -> Unit = {}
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
                Column(Modifier.weight(1f)) {
                    Text("صباح الخير،", style = DrovaText.small)
                    Text("$userName \uD83D\uDC4B", style = DrovaText.h5)
                }
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.Purple),
                    contentAlignment = Alignment.Center
                ) { Text("ف", style = DrovaText.h6.copy(color = DrovaColors.Lemon)) }
            }
            Spacer(Modifier.height(DrovaSpace.md))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(DrovaSpace.xs))
                Text("التوصيل لـ سموحة، الإسكندرية", style = DrovaText.small.copy(color = DrovaColors.Ink))
            }
            Spacer(Modifier.height(DrovaSpace.lg))
            DrovaSearchField("")
            Spacer(Modifier.height(DrovaSpace.lg))

            DrovaCard(color = DrovaColors.Lemon, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(DrovaSpace.lg), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("طازة كل يوم", style = DrovaText.h5.copy(color = DrovaColors.Purple))
                        Spacer(Modifier.height(DrovaSpace.xs))
                        Text(
                            "خضار وفاكهة من السوق لباب البيت",
                            style = DrovaText.small.copy(color = DrovaColors.Purple.copy(alpha = 0.75f))
                        )
                        Spacer(Modifier.height(DrovaSpace.md))
                        DrovaBadge("اطلب دلوقتي", background = DrovaColors.Purple, textColor = DrovaColors.Lemon)
                    }
                    Spacer(Modifier.width(DrovaSpace.md))
                    DrovaPhoto(Modifier.size(width = 96.dp, height = 96.dp), "\uD83E\uDD66")
                }
            }
            Spacer(Modifier.height(DrovaSpace.xl))

            DrovaSectionHeader("الأقسام", action = "الكل")
            Spacer(Modifier.height(DrovaSpace.md))
            Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
                DrovaSample.categories.take(4).forEach { category ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(74.dp)) {
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(DrovaRadius.lg))
                                .background(DrovaColors.White),
                            contentAlignment = Alignment.Center
                        ) { Text(category.emoji, fontSize = 24.sp) }
                        Spacer(Modifier.height(DrovaSpace.xs))
                        Text(category.name, style = DrovaText.caption.copy(color = DrovaColors.Ink), maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.xl))

            DrovaSectionHeader("مطاعم قريبة منك", action = "شوف الكل")
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaSample.restaurants.take(3).forEach { restaurant ->
                DrovaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                        DrovaPhoto(Modifier.size(width = 72.dp, height = 72.dp), restaurant.emoji)
                        Spacer(Modifier.width(DrovaSpace.md))
                        Column(Modifier.weight(1f)) {
                            Text(restaurant.name, style = DrovaText.bodyStrong)
                            Spacer(Modifier.height(DrovaSpace.xxs))
                            Text(restaurant.cuisine, style = DrovaText.caption)
                            Spacer(Modifier.height(DrovaSpace.xs))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DrovaRating(restaurant.rating)
                                Spacer(Modifier.width(DrovaSpace.sm))
                                Text(restaurant.delivery, style = DrovaText.caption)
                            }
                        }
                        DrovaPrice(restaurant.minOrder)
                    }
                }
                Spacer(Modifier.height(DrovaSpace.sm))
            }
        }

        DrovaBottomBar(
            items = listOf(
                Icons.Filled.Home to "الرئيسية",
                Icons.Filled.Search to "دوّر",
                Icons.Filled.Receipt to "طلباتي",
                Icons.Filled.Person to "حسابي"
            ),
            selectedIndex = 0,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = DrovaSpace.screen, vertical = DrovaSpace.lg)
        )
    }
}
