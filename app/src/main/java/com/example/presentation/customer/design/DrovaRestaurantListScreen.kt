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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaChip
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaPrice
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaRating
import com.example.ui.drova.DrovaSearchField
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** 6 - Restaurant listing */
@Composable
fun DrovaRestaurantListScreen(
    selectedFilter: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onOpenRestaurant: () -> Unit = {}
) {
    val filters = listOf("الكل", "الأعلى تقييم", "الأسرع", "الأرخص")
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DrovaSpace.screen)
            .padding(top = DrovaSpace.lg, bottom = DrovaSpace.xxl)
    ) {
        DrovaTopBar(title = "مطاعم في سموحة", onBack = onBack)
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaSearchField("")
        Spacer(Modifier.height(DrovaSpace.md))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)
        ) {
            filters.forEachIndexed { index, filter ->
                DrovaChip(filter, selected = index == selectedFilter)
            }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaSample.restaurants.forEach { restaurant ->
            DrovaCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenRestaurant) {
                Column {
                    DrovaPhoto(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        emoji = restaurant.emoji,
                        shape = RoundedCornerShape(topStart = DrovaRadius.lg, topEnd = DrovaRadius.lg)
                    )
                    Column(Modifier.padding(DrovaSpace.md)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(restaurant.name, style = DrovaText.h6, modifier = Modifier.weight(1f))
                            DrovaRating(restaurant.rating)
                        }
                        Spacer(Modifier.height(DrovaSpace.xs))
                        Text(restaurant.cuisine, style = DrovaText.small)
                        Spacer(Modifier.height(DrovaSpace.sm))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(restaurant.delivery, style = DrovaText.caption)
                            Spacer(Modifier.width(DrovaSpace.md))
                            Text("أقل أوردر ${restaurant.minOrder}", style = DrovaText.caption)
                            Spacer(Modifier.weight(1f))
                            DrovaPrice(restaurant.minOrder)
                        }
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
        }
    }
}
