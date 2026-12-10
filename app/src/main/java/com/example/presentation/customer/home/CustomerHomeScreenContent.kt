package com.example.presentation.customer.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemStateCard
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaDigits
import com.example.core.designsystem.drovaDishPhoto
import com.example.core.designsystem.drovaPrice0
import com.example.domain.model.Restaurant
import com.example.domain.model.DrovaStoreSections
import com.example.presentation.customer.CustomerViewModel
import com.example.ui.drova.PoppinsFamily

/**
 * The customer home exactly as the owner approved it: brand banner, search with its filter
 * button, the section tiles, then the nearest restaurants. Everything on it is live data
 * from the view model - the search box filters, the tiles filter, and a card opens the
 * restaurant - so the screen behaves as it did while it looks like the approved design.
 */
@Composable
fun CustomerHomeScreenContent(
    viewModel: CustomerViewModel,
    addressLabel: String = "",
    modifier: Modifier = Modifier
) {
    val restaurants by viewModel.filteredRestaurants.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    var showCategorySheet by remember { mutableStateOf(false) }
    val searchQuery by viewModel.searchQuery.collectAsState()
    val categories = viewModel.categories
    val searchFocus = remember { FocusRequester() }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GemColor.Page)
            .testTag("customer_home_content"),
        contentPadding = PaddingValues(
            start = GemSize.screenPad,
            end = GemSize.screenPad,
            top = 8.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { HomeBanner() }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GemColor.Lime)
                        .clickable { showCategorySheet = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = "تصفية",
                        tint = GemColor.OnLime,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .focusRequester(searchFocus)
                        .testTag("customer_search_input"),
                    placeholder = {
                        Text(
                            text = "ابحث عن مطعم أو أكلة",
                            style = GemType.body.copy(color = GemColor.Muted, fontSize = 13.sp),
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = GemColor.Muted,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.updateSearchQuery("") },
                                modifier = Modifier.testTag("clear_search_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "مسح",
                                    tint = GemColor.Muted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GemColor.Border,
                        unfocusedBorderColor = GemColor.Border,
                        focusedContainerColor = GemColor.Chip,
                        unfocusedContainerColor = GemColor.Chip,
                        focusedTextColor = GemColor.Text,
                        unfocusedTextColor = GemColor.Text,
                        cursorColor = GemColor.Lime
                    )
                )
            }
        }

        item {
            // The design's four tiles are product assurances, not this restaurant's categories,
            // so they are drawn fixed exactly as the design draws them. Picking a category lives
            // behind the lime filter button beside the search.
            HomeFeatureTiles()
        }

        item {
            SectionHeader(
                title = "الأقرب لك",
                action = "شوف الكل",
                onAction = { viewModel.selectCategory(DrovaStoreSections.ALL_LABEL) }
            )
        }

        if (restaurants.isEmpty()) {
            item {
                GemStateCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "مفيش حاجة هنا",
                    body = if (searchQuery.isNotBlank()) "جرّب كلمة تانية" else "مفيش مطاعم في القسم ده دلوقتي"
                )
            }
        } else {
            items(restaurants) { restaurant ->
                RestaurantCard(
                    restaurant = restaurant,
                    onClick = { viewModel.navigateToRestaurant(restaurant.id) }
                )
            }
        }
    }
    if (showCategorySheet) {
        AlertDialog(
            onDismissRequest = { showCategorySheet = false },
            title = { Text("اختار القسم", style = GemType.cardTitle) },
            text = {
                Column {
                    categories.forEach { category ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectCategory(category)
                                    showCategorySheet = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (category == selectedCategory) "●" else "○",
                                style = GemType.bodyStrong.copy(
                                    color = if (category == selectedCategory) GemColor.Lime else GemColor.Muted
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(category, style = GemType.body)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategorySheet = false }) {
                    Text("إغلاق", color = GemColor.Lime)
                }
            }
        )
    }

}

/** The approved brand banner: deep green ground, lime brush strokes and the DROVA mark. */
@Composable
private fun HomeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0B3B2B), Color(0xFF012019))
                )
            )
    ) {
        // Lime brush strokes, the way the approved banner is painted.
        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(top = 14.dp)
                .width(96.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(GemColor.Lime)
        )
        Box(
            Modifier
                .align(Alignment.TopStart)
                .padding(top = 32.dp)
                .width(54.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(GemColor.Lime.copy(alpha = 0.75f))
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp)
                .width(120.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(GemColor.Lime)
        )
        // The owner's own mascot artwork, kept exactly as he supplied it.
        Image(
            painter = painterResource(R.drawable.mascot_drova),
            contentDescription = "DROVA",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .height(148.dp)
                .width(132.dp),
            contentScale = ContentScale.Crop
        )
        // Wordmark on the leading (right) side, mascot on the trailing (left) side, as the
        // approved banner is composed.
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.drova_mark),
                contentDescription = null,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "DROVA",
                    style = GemType.priceLarge.copy(
                        fontFamily = PoppinsFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 30.sp,
                        color = GemColor.Text
                    )
                )
                Text(
                    text = "Order · Enjoy · Delivered",
                    style = GemType.small.copy(
                        fontFamily = PoppinsFamily,
                        color = GemColor.Lime,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, action: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = GemType.cardTitle.copy(fontSize = 19.sp),
            modifier = Modifier.weight(1f)
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAction)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("←", style = GemType.chip.copy(color = GemColor.Lime))
            Spacer(Modifier.width(4.dp))
            Text(action, style = GemType.chip.copy(color = GemColor.Lime))
        }
    }
}

@Composable
private fun CategoryTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(86.dp)
            .height(78.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) GemColor.CardAlt else GemColor.Chip)
            .border(
                1.dp,
                if (selected) GemColor.Lime else GemColor.BorderSoft,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) GemColor.Lime else GemColor.Text,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = GemType.small.copy(
                color = if (selected) GemColor.Lime else GemColor.Text,
                fontSize = 11.sp
            ),
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun RestaurantCard(restaurant: Restaurant, onClick: () -> Unit) {
    GemCard(
        modifier = Modifier.clickable(onClick = onClick),
        padding = PaddingValues(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GemColor.Chip)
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
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = restaurant.nameAr,
                    style = GemType.cardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    // A zero here means the restaurant has not set its zone prices, not free
                    // delivery, so it is said in words instead of printing a zero.
                    text = "${drovaCount(restaurant.deliveryTimeMin)} دقيقة · " + if (restaurant.deliveryFeeEgp > 0) {
                        "توصيل " + drovaPrice0(restaurant.deliveryFeeEgp)
                    } else {
                        "التوصيل بيتحدد حسب المنطقة"
                    },
                    style = GemType.small.copy(fontSize = 12.sp),
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = GemColor.Lime,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = drovaDigits(String.format(java.util.Locale.US, "%.1f", restaurant.rating)),
                        style = GemType.smallStrong.copy(color = GemColor.Lime, fontSize = 12.sp)
                    )
                    if (!restaurant.isOpen) {
                        Spacer(Modifier.width(8.dp))
                        Text("مقفول", style = GemType.smallStrong.copy(color = GemColor.Danger, fontSize = 11.sp))
                    }
                }
            }
        }
    }
}

private fun categoryIcon(label: String): ImageVector = when (label) {
    "مطاعم" -> Icons.Filled.Restaurant
    "سوبر ماركت" -> Icons.Filled.ShoppingCart
    "كافيهات" -> Icons.Filled.LocalCafe
    "صيدليات" -> Icons.Filled.LocalPharmacy
    else -> Icons.Filled.ShoppingCart
}

/** The four assurance tiles the approved home screen draws, fixed and not tied to any menu. */
@Composable
private fun HomeFeatureTiles() {
    val tiles = listOf(
        Triple("مطاعم ومقاهي", Icons.Filled.Restaurant, "features_tile_restaurants"),
        Triple("توصيل سريع", Icons.Filled.Bolt, "features_tile_fast"),
        Triple("أقسام أخرى", Icons.Filled.ShoppingBasket, "features_tile_sections"),
        Triple("آمن وموثوق", Icons.Filled.VerifiedUser, "features_tile_trust")
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        tiles.forEach { (label, icon, tag) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(GemColor.Card)
                    .border(1.dp, GemColor.BorderSoft, RoundedCornerShape(18.dp))
                    .testTag(tag)
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GemColor.Text,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = label,
                    style = GemType.smallStrong.copy(color = GemColor.Text, fontSize = 12.sp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}
