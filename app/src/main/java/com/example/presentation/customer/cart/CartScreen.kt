package com.example.presentation.customer.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.designsystem.*
import com.example.domain.model.CartItem
import com.example.domain.model.MenuItem
import com.example.presentation.customer.CustomerViewModel
import com.example.ui.theme.*

/**
 * The basket on the approved Flow design: circle-back header, one white card of
 * item rows with the pill stepper, the note row, the totals card and the white
 * bottom sheet that carries the total and the checkout pill.
 */
@Composable
fun CartScreen(
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val cartItems by viewModel.cartItems.collectAsState()
    val cartRestaurant by viewModel.cartRestaurant.collectAsState()
    val subtotal by viewModel.cartSubtotalEgp.collectAsState()
    val deliveryFee by viewModel.cartDeliveryFeeEgp.collectAsState()
    val total by viewModel.cartTotalEgp.collectAsState()
    val platformFee = viewModel.platformFeeEgp
    val specialInstructions by viewModel.specialInstructions.collectAsState()

    val minOrder = cartRestaurant?.minOrderEgp ?: 0.0
    val isBelowMinOrder = subtotal < minOrder && cartItems.isNotEmpty()
    var showNoteDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drovaPageGradient()
            .testTag("cart_screen"),
        containerColor = Color.Transparent,
        topBar = {
            DrovaFlowHeader(
                title = if (isAr) "السلة" else "Basket",
                subtitle = if (cartItems.isEmpty()) {
                    null
                } else {
                    "${drovaCount(cartItems.size)} ${if (isAr) "أصناف" else "items"}"
                },
                onBack = { viewModel.navigateBack() },
                trailing = {
                    if (cartItems.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.clearCart() },
                            modifier = Modifier.testTag("cart_clear_all_btn")
                        ) {
                            Text(
                                text = if (isAr) "إفراغ" else "Clear",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = DrovaTextSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                DrovaFlowBottomBar(
                    totalLabel = if (isAr) "الإجمالي" else "Total",
                    totalValue = drovaPrice(total, if (isAr) "ج.م" else "EGP"),
                    actionLabel = if (isAr) "إتمام الطلب" else "Checkout",
                    onAction = { viewModel.navigateToCheckout() },
                    enabled = !isBelowMinOrder,
                    note = if (isBelowMinOrder) {
                        if (isAr) {
                            "الحد الأدنى للطلب ${drovaPrice(minOrder)} — ناقص ${drovaPrice(minOrder - subtotal)}"
                        } else {
                            "Minimum order is ${drovaPrice(minOrder, "EGP")}"
                        }
                    } else {
                        null
                    },
                    actionTestTag = "cart_proceed_to_checkout_btn"
                )
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            EmptyCartView(
                onBrowseClick = { viewModel.navigateBack() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (cartRestaurant != null) {
                    item {
                        DrovaFlowCard(padding = 12) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(DrovaFlowColor.Track, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingBag,
                                        contentDescription = null,
                                        tint = DrovaFlowColor.Primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = if (isAr) cartRestaurant!!.nameAr else cartRestaurant!!.nameEn,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = DrovaFlowColor.Ink
                                        )
                                    )
                                    Text(
                                        text = if (isAr) {
                                            "${drovaDeliveryWindow(cartRestaurant!!.deliveryTimeMin)} توصيل تقريباً"
                                        } else {
                                            "${drovaDeliveryWindowEn(cartRestaurant!!.deliveryTimeMin)} delivery"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            color = DrovaFlowColor.Muted
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    DrovaFlowCard {
                        cartItems.forEachIndexed { index, item ->
                            CartItemRow(
                                item = item,
                                isAr = isAr,
                                onIncrement = { viewModel.updateCartItemQuantity(item.menuItem.id, item.quantity + 1) },
                                onDecrement = { viewModel.updateCartItemQuantity(item.menuItem.id, item.quantity - 1) },
                                onRemove = { viewModel.removeCartItem(item.menuItem.id) }
                            )
                            if (index != cartItems.lastIndex) {
                                DrovaFlowDivider(Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }
                }

                item {
                    DrovaFlowCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showNoteDialog = true }
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) "ملاحظة على الطلب" else "Note for the order",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = DrovaFlowColor.Ink
                                    )
                                )
                                Text(
                                    text = specialInstructions.ifBlank {
                                        if (isAr) "اكتب أي ملاحظة للمطعم أو للكابتن" else "Anything for the kitchen or the captain"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        color = DrovaFlowColor.Muted
                                    ),
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(DrovaFlowColor.Track, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = DrovaFlowColor.Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    DrovaFlowCard(padding = 16) {
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "المجموع الفرعي" else "Subtotal",
                            value = drovaPrice(subtotal, if (isAr) "ج.م" else "EGP")
                        )
                        Spacer(Modifier.height(10.dp))
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "التوصيل" else "Delivery",
                            value = drovaPrice(deliveryFee, if (isAr) "ج.م" else "EGP")
                        )
                        Spacer(Modifier.height(10.dp))
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "رسوم الخدمة" else "Service fee",
                            value = drovaPrice(platformFee, if (isAr) "ج.م" else "EGP")
                        )
                        Spacer(Modifier.height(12.dp))
                        DrovaFlowDivider()
                        Spacer(Modifier.height(12.dp))
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "الإجمالي" else "Total",
                            value = drovaPrice(total, if (isAr) "ج.م" else "EGP"),
                            strong = true
                        )
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        OrderNoteDialog(
            initial = specialInstructions,
            isAr = isAr,
            onDismiss = { showNoteDialog = false },
            onConfirm = {
                viewModel.updateSpecialInstructions(it)
                showNoteDialog = false
            }
        )
    }
}

/**
 * The shared picker hashes the item id, which put the raw-meat shot on the fattah
 * and the bakery shot on the sandwiches. A line in the basket reads better on a
 * cooked plate, so the basket picks by what the line actually is.
 */
private fun cartItemPhoto(item: MenuItem): Int {
    val name = item.nameAr
    return when {
        name.contains("فتة") || name.contains("أرز") || name.contains("مكرونة") ||
            name.contains("طاجن") || name.contains("شوربة") || name.contains("سلطة") ||
            item.category.contains("وجبات") -> com.example.R.drawable.photo_dish2
        name.contains("لحم") -> com.example.R.drawable.photo_shawarma_beef
        name.contains("ساندوتش") || name.contains("شاورما") || name.contains("برجر") ||
            name.contains("فراخ") || name.contains("دجاج") || name.contains("مشوي") ||
            name.contains("كباب") || name.contains("كفتة") -> com.example.R.drawable.photo_shawarma_chicken
        else -> drovaDishPhoto(item.id)
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    isAr: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.menuItem.id}")
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(DrovaFlowColor.Soft),
            contentAlignment = Alignment.Center
        ) {
            val photo = cartItemPhoto(item.menuItem)
            AsyncImage(
                model = item.menuItem.imageUri ?: photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = androidx.compose.ui.res.painterResource(photo),
                error = androidx.compose.ui.res.painterResource(photo),
                fallback = androidx.compose.ui.res.painterResource(photo),
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = if (isAr) item.menuItem.nameAr else item.menuItem.nameEn,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = DrovaFlowColor.Ink
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.specialNotes.ifBlank {
                    if (isAr) "وجبة واحدة" else "1 meal"
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = DrovaFlowColor.Muted
                ),
                maxLines = 1
            )
        }
        Spacer(Modifier.width(8.dp))
        DrovaFlowStepper(
            quantity = item.quantity,
            onDecrement = { if (item.quantity == 1) onRemove() else onDecrement() },
            onIncrement = onIncrement,
            decrementRemoves = item.quantity == 1,
            testTagPrefix = "cart_item_${item.menuItem.id}"
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = drovaPrice(item.totalEgp, if (isAr) "ج.م" else "EGP"),
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DrovaFlowColor.Ink
            )
        )
    }
}

@Composable
private fun OrderNoteDialog(
    initial: String,
    isAr: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (isAr) "ملاحظة على الطلب" else "Note for the order",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaFlowColor.Ink
                )
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = {
                    Text(
                        text = if (isAr) "مثال: من غير بصل" else "e.g. no onions",
                        style = MaterialTheme.typography.bodySmall.copy(color = DrovaFlowColor.Muted)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) {
                Text(if (isAr) "حفظ" else "Save", color = DrovaFlowColor.Primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "إلغاء" else "Cancel", color = DrovaFlowColor.Muted)
            }
        }
    )
}

@Composable
private fun EmptyCartView(
    onBrowseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingBag,
                contentDescription = null,
                tint = DrovaFlowColor.Primary,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = if (isAr) "السلة فاضية" else "Your basket is empty",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = DrovaFlowColor.Ink,
                fontSize = 17.sp
            )
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = if (isAr) {
                "اختار مطعم وأضف وجباتك، وإحنا نوصلها لباب البيت"
            } else {
                "Pick a restaurant, add your meals and we will bring them to your door"
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                color = DrovaFlowColor.Muted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(22.dp))

        Surface(
            shape = RoundedCornerShape(100.dp),
            color = DrovaFlowColor.Primary,
            modifier = Modifier
                .width(230.dp)
                .height(54.dp)
                .testTag("empty_cart_browse_btn")
                .clickable(onClick = onBrowseClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (isAr) "تصفح المطاعم" else "Browse restaurants",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                )
            }
        }
    }
}
