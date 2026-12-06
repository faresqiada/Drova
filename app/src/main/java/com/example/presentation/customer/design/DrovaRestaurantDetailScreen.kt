package com.example.presentation.customer.design

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaChip
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Restaurant detail from the board: cover photo, name, rating, chips, two-column menu grid. */
@Composable
fun DrovaRestaurantDetailScreen(
    tab: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onOpenProduct: () -> Unit = {}
) {
    val restaurant = DrovaSample.restaurants.first()
    val tabs = listOf("الأكثر طلباً", "العروض", "الفطار")
    Box(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box {
                DrovaPhoto(
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    photoRes = com.example.R.drawable.photo_interior,
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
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
            }
            Column(Modifier.padding(horizontal = DrovaSpace.screen)) {
                Spacer(Modifier.height(DrovaSpace.md))
                Text(restaurant.name, style = DrovaText.h5)
                Spacer(Modifier.height(DrovaSpace.xxs))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = DrovaColors.Star, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(restaurant.rating, style = DrovaText.caption)
                    Spacer(Modifier.width(DrovaSpace.sm))
                    Text("١٢٠ تقييم", style = DrovaText.caption)
                    Spacer(Modifier.width(DrovaSpace.sm))
                    Text(restaurant.delivery, style = DrovaText.caption)
                }
                Spacer(Modifier.height(DrovaSpace.md))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
                    tabs.forEachIndexed { i, t -> DrovaChip(text = t, selected = i == tab) }
                }
                Spacer(Modifier.height(DrovaSpace.md))
                Text("قائمة الأكل", style = DrovaText.h6)
                Spacer(Modifier.height(DrovaSpace.sm))
                DrovaSample.products.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                        row.forEach { p ->
                            DrovaCard(modifier = Modifier.weight(1f), onClick = onOpenProduct) {
                                Column(Modifier.padding(DrovaSpace.sm)) {
                                    DrovaPhoto(
                                        modifier = Modifier.fillMaxWidth().height(92.dp),
                                        photoRes = p.photo,
                                        shape = RoundedCornerShape(DrovaRadius.md)
                                    )
                                    Spacer(Modifier.height(DrovaSpace.xs))
                                    Text(p.name, style = DrovaText.bodyStrong, maxLines = 1)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(p.price, style = DrovaText.price, modifier = Modifier.weight(1f))
                                        Box(
                                            Modifier
                                                .size(24.dp)
                                                .background(DrovaColors.Lemon, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "ضيف", tint = DrovaColors.Purple, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(DrovaSpace.md))
                }
                Spacer(Modifier.height(DrovaSpace.lg))
            }
        }
    }
}
