package com.example.presentation.customer.restaurant

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaDigits
import com.example.core.designsystem.drovaDishPhoto
import com.example.core.designsystem.drovaMenuCategoryPhoto
import com.example.core.designsystem.hasRating
import com.example.core.designsystem.drovaRatingLabel
import com.example.core.designsystem.drovaPrice0
import com.example.domain.model.MenuItem
import com.example.domain.model.Restaurant
import com.example.presentation.customer.CustomerViewModel

/**
 * The restaurant page on the approved design: the photo header with its two round actions,
 * the summary card that overlaps it, the category pills, the menu rows with their lime add
 * button and the lime basket bar that carries the running total.
 */
@Composable
fun RestaurantDetailScreen(
    restaurant: Restaurant,
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier
) {
    val cartItemCount by viewModel.cartItemCount.collectAsState()
    val cartSubtotal by viewModel.cartSubtotalEgp.collectAsState()

    val menuCategories = remember(restaurant.menu) {
        listOf("الكل") + restaurant.menu.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("الكل") }
    val filteredMenuItems = remember(selectedCategory, restaurant.menu) {
        if (selectedCategory == "الكل") restaurant.menu
        else restaurant.menu.filter { it.category == selectedCategory }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GemColor.Page)
            .testTag("restaurant_detail_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (cartItemCount > 0) 120.dp else 28.dp)
        ) {
            item {
                HeroHeader(restaurant = restaurant, onBack = { viewModel.navigateBack() })
            }

            item {
                SummaryCard(
                    restaurant = restaurant,
                    modifier = Modifier
                        .padding(horizontal = GemSize.screenPad)
                        .offset(y = (-38).dp)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-22).dp)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = GemSize.screenPad),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    menuCategories.forEach { category ->
                        CategoryPill(
                            label = category,
                            selected = category == selectedCategory,
                            testTag = "menu_category_chip_" + category,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
            }

            if (filteredMenuItems.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("مفيش أصناف في القسم ده", style = GemType.small)
                    }
                }
            } else {
                items(filteredMenuItems.size) { index ->
                    val item = filteredMenuItems[index]
                    MenuRow(
                        item = item,
                        modifier = Modifier
                            .padding(horizontal = GemSize.screenPad, vertical = 4.dp)
                            .offset(y = (-12).dp),
                        onAdd = { viewModel.openProductDetails(item, restaurant) }
                    )
                }
            }
        }

        if (cartItemCount > 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = GemSize.screenPad, vertical = 12.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(GemColor.Lime)
                    .clickable { viewModel.navigateToCart() }
                    .testTag("restaurant_cart_bar")
                    .padding(horizontal = 26.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = null,
                        tint = GemColor.OnLime,
                        modifier = Modifier.size(22.dp)
                    )
                    Box(
                        Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(GemColor.OnLime),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            drovaDigits("$cartItemCount"),
                            style = GemType.smallStrong.copy(color = GemColor.Lime, fontSize = 9.sp)
                        )
                    }
                }
                Text(
                    text = "السلة",
                    style = GemType.button.copy(color = GemColor.OnLime),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = drovaPrice0(cartSubtotal),
                    style = GemType.price.copy(color = GemColor.OnLime, fontSize = 15.sp)
                )
            }
        }
    }
}

@Composable
private fun HeroHeader(restaurant: Restaurant, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(238.dp)
    ) {
        if (restaurant.imageUrl != null) {
            AsyncImage(
                model = restaurant.imageUrl,
                contentDescription = restaurant.nameAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(drovaDishPhoto(restaurant.id)),
                contentDescription = restaurant.nameAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(90.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(0x66000000), Color.Transparent))
                )
        )
        // Back on the leading (right) edge, favourite on the trailing (left) edge.
        RoundHeaderButton(
            icon = Icons.Filled.ChevronRight,
            description = "رجوع",
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            onClick = onBack
        )
        RoundHeaderButton(
            icon = Icons.Filled.FavoriteBorder,
            description = "المفضلة",
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
        ) { }
    }
}

@Composable
private fun RoundHeaderButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color(0xCC0A2A21))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = GemColor.Text, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SummaryCard(restaurant: Restaurant, modifier: Modifier = Modifier) {
    GemCard(modifier = modifier, padding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)) {
        Text(restaurant.nameAr, style = GemType.cardTitle.copy(fontSize = 20.sp), maxLines = 1)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            // A restaurant nobody has rated shows no rating chip at all.
            if (hasRating(restaurant.rating.toDouble())) {
                StatChip(
                    icon = Icons.Filled.Star,
                    text = drovaRatingLabel(restaurant.rating.toDouble()),
                    tint = GemColor.Lime
                )
                Spacer(Modifier.width(10.dp))
            }
            StatChip(
                icon = Icons.Filled.Schedule,
                text = drovaCount(restaurant.deliveryTimeMin) + " دقيقة",
                tint = GemColor.Text
            )
            Spacer(Modifier.width(10.dp))
            // The fee is named, and left out when the restaurant set none: a bare zero would claim free delivery.
            if (restaurant.deliveryFeeEgp > 0) {
                StatChip(
                    icon = Icons.Outlined.DeliveryDining,
                    text = "توصيل " + drovaPrice0(restaurant.deliveryFeeEgp),
                    tint = GemColor.Text
                )
                Spacer(Modifier.width(10.dp))
            }
            if (restaurant.rating >= 4.5) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(GemColor.Lime)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "مشهور",
                        style = GemType.smallStrong.copy(color = GemColor.OnLime, fontSize = 10.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(3.dp))
        Text(text, style = GemType.smallStrong.copy(color = tint, fontSize = 12.sp))
    }
}

@Composable
private fun CategoryPill(label: String, selected: Boolean, testTag: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(GemSize.chipHeight)
            .clip(RoundedCornerShape(50))
            .background(if (selected) GemColor.Lime else GemColor.Card)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = GemType.chip.copy(
                color = if (selected) GemColor.OnLime else GemColor.Text,
                fontSize = 13.sp
            )
        )
    }
}

@Composable
private fun MenuRow(item: MenuItem, modifier: Modifier = Modifier, onAdd: () -> Unit) {
    GemCard(modifier = modifier, padding = PaddingValues(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(66.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GemColor.Chip)
            ) {
                Image(
                    painter = painterResource(drovaMenuCategoryPhoto(item.category, item.id)),
                    contentDescription = item.nameAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.nameAr,
                    style = GemType.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(drovaPrice0(item.price), style = GemType.price.copy(fontSize = 17.sp))
                if (!item.isAvailable) {
                    Text("خلصان دلوقتي", style = GemType.small.copy(color = GemColor.Danger, fontSize = 11.sp))
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (item.isAvailable) GemColor.Lime else GemColor.Chip)
                    .clickable(enabled = item.isAvailable, onClick = onAdd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "ضيف",
                    tint = if (item.isAvailable) GemColor.OnLime else GemColor.Muted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
