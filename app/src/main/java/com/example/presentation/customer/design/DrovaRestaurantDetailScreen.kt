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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaChip
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaPrice
import com.example.ui.drova.DrovaRating
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** 7 - Restaurant detail */
@Composable
fun DrovaRestaurantDetailScreen(
    tab: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onOpenProduct: () -> Unit = {}
) {
    val restaurant = DrovaSample.restaurants.first()
    val tabs = listOf("المنيو", "التقييمات", "معلومات")
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DrovaSpace.screen)
            .padding(top = DrovaSpace.lg, bottom = DrovaSpace.xxl)
    ) {
        DrovaTopBar(title = restaurant.name, onBack = onBack)
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaPhoto(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            emoji = restaurant.emoji
        )
        Spacer(Modifier.height(DrovaSpace.md))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(restaurant.name, style = DrovaText.h5, modifier = Modifier.weight(1f))
            DrovaRating(restaurant.rating)
        }
        Spacer(Modifier.height(DrovaSpace.xs))
        Text("${restaurant.cuisine} · توصيل ${restaurant.delivery} · أقل أوردر ${restaurant.minOrder}", style = DrovaText.small)
        Spacer(Modifier.height(DrovaSpace.md))
        Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
            tabs.forEachIndexed { index, label -> DrovaChip(label, selected = index == tab) }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaSample.products.forEach { product ->
            DrovaCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenProduct) {
                Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                    DrovaPhoto(Modifier.size(width = 70.dp, height = 70.dp), product.emoji)
                    Spacer(Modifier.width(DrovaSpace.md))
                    Column(Modifier.weight(1f)) {
                        Text(product.name, style = DrovaText.bodyStrong)
                        Spacer(Modifier.height(DrovaSpace.xxs))
                        Text(product.description, style = DrovaText.caption, maxLines = 1)
                        Spacer(Modifier.height(DrovaSpace.xs))
                        DrovaPrice(product.price)
                    }
                    Surface(
                        shape = CircleShape,
                        color = DrovaColors.Purple,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Add, contentDescription = "ضيف", tint = DrovaColors.Lemon, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.sm))
        }
    }
}
