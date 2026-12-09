package com.example.presentation.restaurant.menu

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import com.example.core.designsystem.*
import com.example.domain.model.MenuItem
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.ui.theme.*

@Composable
fun RestaurantMenuTab(
    restaurantViewModel: RestaurantViewModel,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val categories by restaurantViewModel.menuCategories.collectAsState()
    val selectedCategory by restaurantViewModel.selectedMenuCategory.collectAsState()
    val filteredMenuItems by restaurantViewModel.filteredMenuItems.collectAsState()
    val allMenuItems by restaurantViewModel.allMenuItems.collectAsState()
    val searchQuery by restaurantViewModel.menuSearchQuery.collectAsState()
    val isAddEditOpen by restaurantViewModel.isAddEditProductOpen.collectAsState()
    val editingProduct by restaurantViewModel.editingProduct.collectAsState()
    var showImportDialog by remember { mutableStateOf(false) }

    if (showImportDialog) {
        MenuImportDialog(
            restaurantViewModel = restaurantViewModel,
            onDismiss = { showImportDialog = false }
        )
    }

    // Add / Edit Dialog
    if (isAddEditOpen) {
        AddEditProductDialog(
            item = editingProduct,
            categories = categories,
            restaurantViewModel = restaurantViewModel,
            onDismiss = { restaurantViewModel.closeAddEditProductDialog() }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("restaurant_menu_tab"),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { restaurantViewModel.openAddProductDialog() },
                containerColor = DrovaTurquoise,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = if (isAr) "إضافة صنف جديد" else "Add Something",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier.testTag("fab_add_menu_item")
            )
        },
        containerColor = DrovaBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Search & Category Filter
            Surface(
                color = DrovaSurface,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { restaurantViewModel.updateMenuSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = if (isAr) "بحث في أصناف المنيو..." else "Search menu items...",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = DrovaTurquoise
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { restaurantViewModel.updateMenuSearchQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "مسح",
                                        tint = DrovaTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DrovaSurfaceVariant,
                            unfocusedContainerColor = DrovaSurfaceVariant,
                            focusedBorderColor = DrovaTurquoise,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("search_menu_items")
                    )

                    // Whole-menu import: the single-item add stays on the button below.
                    OutlinedButton(
                        onClick = { showImportDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("open_menu_import"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Upload,
                            contentDescription = null,
                            tint = DrovaTurquoise
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "استيراد المنيو كله من ملف" else "Import the whole menu from a file",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTextPrimary
                            )
                        )
                    }

                    // Categories Horizontal Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { cat ->
                            val isSelected = selectedCategory == cat
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) DrovaTurquoise else DrovaSurfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) DrovaTurquoise else DrovaBorder
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { restaurantViewModel.selectMenuCategory(cat) }
                                    .testTag("menu_cat_$cat")
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else DrovaTextPrimary,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Products List
            if (filteredMenuItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Fastfood,
                            contentDescription = null,
                            tint = DrovaTextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isAr) "لا توجد أصناف تطابق هذا البحث" else "No items found in this section",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isAr) "اضغط على زر إضافة صنف جديد بالأسفل لإضافة أول صنف" else "Tap add button below to create a menu item",
                            style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
                        )
                    }
                }
            } else {
                val isWholeMenu = searchQuery.isBlank() && selectedCategory == "الكل"
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isWholeMenu) {
                        item(key = "menu_offers_strip") {
                            MenuOffersStrip(items = allMenuItems, isAr = isAr)
                        }
                    }
                    if (isWholeMenu) {
                        // The whole menu is grouped by its printed sections, so it reads like the
                        // menu the restaurant already knows instead of one flat list.
                        filteredMenuItems.groupBy { it.category }.forEach { (category, sectionItems) ->
                            item(key = "menu_section_$category") {
                                MenuSectionHeader(
                                    category = category,
                                    count = sectionItems.size,
                                    isAr = isAr
                                )
                            }
                            items(sectionItems, key = { it.id }) { item ->
                                RestaurantMenuItemCard(
                                    item = item,
                                    onToggleAvailability = { isAvailable ->
                                        restaurantViewModel.toggleMenuItemAvailability(item.id, isAvailable)
                                    },
                                    onEdit = { restaurantViewModel.openEditProductDialog(item) }
                                )
                            }
                        }
                    } else {
                        items(filteredMenuItems, key = { it.id }) { item ->
                            RestaurantMenuItemCard(
                                item = item,
                                onToggleAvailability = { isAvailable ->
                                    restaurantViewModel.toggleMenuItemAvailability(item.id, isAvailable)
                                },
                                onEdit = { restaurantViewModel.openEditProductDialog(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestaurantMenuItemCard(
    item: MenuItem,
    onToggleAvailability: (Boolean) -> Unit,
    onEdit: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onEdit() }
            .testTag("menu_item_card_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, if (item.isAvailable) DrovaBorder else DrovaError.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            val photoRes = drovaMenuCategoryPhoto(item.category, item.id)
            if (!item.imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = item.imageUri,
                    contentDescription = if (isAr) "صورة ${item.nameAr}" else item.nameEn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("menu_item_image_${item.id}"),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    placeholder = androidx.compose.ui.res.painterResource(photoRes),
                    error = androidx.compose.ui.res.painterResource(photoRes),
                    fallback = androidx.compose.ui.res.painterResource(photoRes)
                )
            } else {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(photoRes),
                    contentDescription = if (isAr) "صورة ${item.nameAr}" else item.nameEn,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("menu_item_image_${item.id}")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.nameAr,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (item.isAvailable) DrovaTextPrimary else DrovaTextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DrovaSurfaceVariant
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = DrovaTextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (item.nameEn.isNotBlank()) {
                        Text(
                            text = item.nameEn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DrovaTextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }

                    if (item.descriptionAr.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.descriptionAr,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DrovaTextSecondary,
                                fontSize = 12.sp
                            ),
                            maxLines = 2
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${drovaPrice(item.price)}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = DrovaTurquoiseHover
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = DrovaTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${drovaCount(item.preparationTimeMin)} دقيقة",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DrovaTextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Availability Switch & Edit Action
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (item.isAvailable) (if (isAr) "متاح" else "Available")
                            else (if (isAr) "غير متوفر" else "Sold Out"),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (item.isAvailable) DrovaSuccessText else DrovaErrorText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = item.isAvailable,
                            onCheckedChange = onToggleAvailability,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DrovaTurquoise,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = DrovaTextSecondary.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.testTag("switch_avail_${item.id}")
                        )
                    }

                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "تعديل",
                            tint = DrovaTurquoise,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun MenuSectionHeader(category: String, count: Int, isAr: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(DrovaTurquoise)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = category,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Black,
                    color = DrovaTextPrimary
                )
            )
        }
        Text(
            text = if (isAr) "${drovaCount(count)} صنف" else "$count items",
            style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary)
        )
    }
}

/**
 * The offers strip: real menu items that move on their own, with a slow zoom on the photo and a
 * scrim under the name and price, so the menu opens on something alive instead of a still list.
 */
@Composable
private fun MenuOffersStrip(items: List<MenuItem>, isAr: Boolean) {
    val offers = remember(items) {
        val preferred = listOf(
            "COMBOS",
            "CNMN BOX TO GO 4 PCS",
            "CHEESE CAKE",
            "ICED DRINKS",
            "HOT SPECIALTY DRINKS"
        )
        val picked = preferred.mapNotNull { category -> items.firstOrNull { it.category == category } }
        (picked + items.take(4)).distinctBy { it.id }.take(5)
    }
    if (offers.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { offers.size })
    LaunchedEffect(offers.size) {
        while (offers.size > 1) {
            delay(3_500L)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % offers.size)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAr) "عروض وأصناف النهارده" else "Today's offers",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Black,
                    color = DrovaTextPrimary
                )
            )
            Text(
                text = if (isAr) "بتتقلب لوحدها" else "Auto-playing",
                style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary)
            )
        }
        HorizontalPager(
            state = pagerState,
            pageSpacing = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .testTag("menu_offers_strip")
        ) { page ->
            val item = offers[page]
            // One finite zoom per card, restarted when the card settles: motion that always ends,
            // so the screen still reaches an idle state between cards.
            val zoom = remember(page) { Animatable(1.02f) }
            LaunchedEffect(page) {
                zoom.snapTo(1.02f)
                zoom.animateTo(
                    targetValue = 1.14f,
                    animationSpec = tween(durationMillis = 4_200, easing = LinearEasing)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(drovaMenuCategoryPhoto(item.category, item.id)),
                    contentDescription = item.nameAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoom.value
                            scaleY = zoom.value
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)),
                                startY = 90f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.nameAr,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    )
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DrovaTurquoise,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = drovaPrice(item.price),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            offers.indices.forEach { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (active) DrovaTurquoise else DrovaBorder)
                )
            }
        }
    }
}
