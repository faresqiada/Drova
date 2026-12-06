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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaBadge
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaChip
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSearchField
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** Restaurant listing from the board: search, a row of big cards, filters, then the list. */
@Composable
fun DrovaRestaurantListScreen(
    selectedFilter: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onOpenRestaurant: () -> Unit = {}
) {
    val filters = listOf("الكل", "أكل سريع", "مطاعم", "حلويات")
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.lg)
        ) {
            DrovaTopBar(title = "مطاعم قريبة منك", onBack = onBack)
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaSearchField(value = "", placeholder = "دور على مطعم أو أكلة")
            Spacer(Modifier.height(DrovaSpace.lg))
            Row(
                Modifier.fillMaxWidth().height(200.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)
            ) {
                DrovaSample.restaurants.take(3).forEach { r ->
                    Column(Modifier.width(230.dp)) {
                        DrovaPhoto(
                            modifier = Modifier.fillMaxWidth().height(130.dp),
                            photoRes = r.photo,
                            shape = RoundedCornerShape(DrovaRadius.lg)
                        )
                        Spacer(Modifier.height(DrovaSpace.xs))
                        Text(r.name, style = DrovaText.bodyStrong, maxLines = 1)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = DrovaColors.Star, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(r.rating, style = DrovaText.caption)
                            Spacer(Modifier.width(DrovaSpace.sm))
                            Text(r.delivery, style = DrovaText.caption)
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))
            Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
                filters.forEachIndexed { i, f ->
                    DrovaChip(text = f, selected = i == selectedFilter)
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaSample.restaurants.forEach { r ->
                DrovaCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenRestaurant) {
                    Row(Modifier.padding(DrovaSpace.sm), verticalAlignment = Alignment.CenterVertically) {
                        DrovaPhoto(
                            modifier = Modifier.size(72.dp),
                            photoRes = r.photo,
                            shape = RoundedCornerShape(DrovaRadius.md)
                        )
                        Spacer(Modifier.width(DrovaSpace.md))
                        Column(Modifier.weight(1f)) {
                            Text(r.name, style = DrovaText.bodyStrong, maxLines = 1)
                            Text(r.cuisine, style = DrovaText.small, maxLines = 1)
                            Spacer(Modifier.height(DrovaSpace.xxs))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = DrovaColors.Star, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(2.dp))
                                Text(r.rating, style = DrovaText.caption)
                                Spacer(Modifier.width(DrovaSpace.sm))
                                Text(r.delivery, style = DrovaText.caption)
                            }
                        }
                        DrovaBadge(if (r.rating >= "4.7") "مفتوح" else "مشغول")
                    }
                }
                Spacer(Modifier.height(DrovaSpace.sm))
            }
            Spacer(Modifier.height(DrovaSpace.lg))
        }
        DrovaCustomerBottomBar(selected = 1)
    }
}
