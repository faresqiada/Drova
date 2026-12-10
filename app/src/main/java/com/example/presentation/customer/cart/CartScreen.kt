package com.example.presentation.customer.cart

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemDivider
import com.example.core.designsystem.GemKeyValueRow
import com.example.core.designsystem.GemLimeButton
import com.example.core.designsystem.GemScreen
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemStateCard
import com.example.core.designsystem.GemStepper
import com.example.core.designsystem.GemTopBar
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaDeliveryWindow
import com.example.core.designsystem.drovaDishPhoto
import com.example.core.designsystem.drovaPrice
import com.example.domain.model.CartItem
import com.example.domain.model.MenuItem
import com.example.presentation.customer.CustomerViewModel

/**
 * The basket on the approved design: the restaurant strip, one card of lines with the
 * outlined stepper, the kitchen note, the totals card and the lime checkout pill.
 */
@Composable
fun CartScreen(
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier
) {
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

    GemScreen(
        modifier = modifier.testTag("cart_screen"),
        topBar = {
            GemTopBar(
                title = "السلة",
                onBack = { viewModel.navigateBack() },
                chip = if (cartItems.isNotEmpty()) {
                    { GemCountChip(cartItems.size) }
                } else {
                    null
                }
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GemColor.Page)
                        .padding(horizontal = GemSize.screenPad, vertical = 10.dp)
                ) {
                    if (isBelowMinOrder) {
                        Text(
                            text = "الحد الأدنى للطلب ${drovaPrice(minOrder)} — ناقص " +
                                drovaPrice(minOrder - subtotal),
                            style = GemType.small.copy(color = GemColor.Amber),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    GemLimeButton(
                        text = "الشيك أوت",
                        icon = Icons.Filled.CheckCircle,
                        enabled = !isBelowMinOrder,
                        modifier = Modifier.testTag("cart_proceed_to_checkout_btn"),
                        onClick = { viewModel.navigateToCheckout() }
                    )
                }
            }
        }
    ) { _ ->
        if (cartItems.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(GemSize.screenPad),
                contentAlignment = Alignment.TopCenter
            ) {
                GemStateCard(
                    icon = Icons.Outlined.ShoppingCart,
                    title = "السلة فاضية",
                    body = "ضيف أصناف من أي مطعم وهتلاقيها هنا",
                    action = {
                        GemLimeButton(text = "اتفرج على المطاعم", onClick = { viewModel.navigateBack() })
                    }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = GemSize.screenPad,
                    end = GemSize.screenPad,
                    top = 4.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (cartRestaurant != null) {
                    val restaurant = cartRestaurant!!
                    item {
                        GemCard(padding = PaddingValues(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GemColor.Chip)
                                ) {
                                    Image(
                                        painter = painterResource(drovaDishPhoto(restaurant.id)),
                                        contentDescription = restaurant.nameAr,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(restaurant.nameAr, style = GemType.cardTitle, maxLines = 1)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${restaurant.addressAr} — " +
                                            drovaDeliveryWindow(restaurant.deliveryTimeMin),
                                        style = GemType.small.copy(fontSize = 12.sp),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    GemCard(padding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)) {
                        cartItems.forEachIndexed { index, item ->
                            CartItemRow(
                                item = item,
                                onIncrement = {
                                    viewModel.updateCartItemQuantity(item.menuItem.id, item.quantity + 1)
                                },
                                onDecrement = {
                                    viewModel.updateCartItemQuantity(item.menuItem.id, item.quantity - 1)
                                }
                            )
                            if (index != cartItems.lastIndex) GemDivider()
                        }
                    }
                }

                item {
                    GemCard(
                        modifier = Modifier.clickable { showNoteDialog = true },
                        padding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = specialInstructions.ifBlank { "أضف ملاحظة للمطبخ" },
                                style = GemType.bodyStrong.copy(
                                    color = if (specialInstructions.isBlank()) GemColor.Muted else GemColor.Text
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = GemColor.Teal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                item {
                    GemCard(padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
                        GemKeyValueRow("المجموع", drovaPrice(subtotal))
                        GemKeyValueRow("التوصيل", drovaPrice(deliveryFee))
                        GemKeyValueRow("رسوم الخدمة", drovaPrice(platformFee))
                        Spacer(Modifier.height(6.dp))
                        GemDivider()
                        Spacer(Modifier.height(6.dp))
                        GemKeyValueRow(
                            label = "الإجمالي",
                            value = drovaPrice(total),
                            valueColor = GemColor.Lime,
                            valueWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                }

                item {
                    TextButton(
                        onClick = { viewModel.clearCart() },
                        modifier = Modifier.testTag("cart_clear_all_btn")
                    ) {
                        Text("إفراغ السلة", style = GemType.small.copy(color = GemColor.Danger))
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        OrderNoteDialog(
            initial = specialInstructions,
            onDismiss = { showNoteDialog = false },
            onConfirm = {
                viewModel.updateSpecialInstructions(it)
                showNoteDialog = false
            }
        )
    }
}

@Composable
private fun GemCountChip(count: Int) {
    Box(
        modifier = Modifier
            .height(26.dp)
            .clip(RoundedCornerShape(50))
            .background(GemColor.Chip)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${drovaCount(count)} أصناف",
            style = GemType.smallStrong.copy(color = GemColor.Muted, fontSize = 11.sp)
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

/** One basket line: name and price on the right, the approved stepper on the left. */
@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GemStepper(
            quantity = item.quantity,
            onMinus = onDecrement,
            onPlus = onIncrement
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(
                text = item.menuItem.nameAr,
                style = GemType.cardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(drovaPrice(item.totalEgp), style = GemType.small)
        }
    }
}

@Composable
private fun OrderNoteDialog(
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GemColor.Card,
        title = { Text("ملاحظة للمطبخ", style = GemType.cardTitle) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("مثال: بدون بصل", style = GemType.small) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GemColor.Lime,
                    unfocusedBorderColor = GemColor.Border,
                    focusedContainerColor = GemColor.Chip,
                    unfocusedContainerColor = GemColor.Chip,
                    focusedTextColor = GemColor.Text,
                    unfocusedTextColor = GemColor.Text,
                    cursorColor = GemColor.Lime
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text.trim()) }) {
                Text("حفظ", style = GemType.bodyStrong.copy(color = GemColor.Lime))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", style = GemType.bodyStrong.copy(color = GemColor.Muted))
            }
        }
    )
}
