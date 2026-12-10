package com.example.presentation.customer.checkout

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemDivider
import com.example.core.designsystem.GemIconCircle
import com.example.core.designsystem.GemKeyValueRow
import com.example.core.designsystem.GemLimeButton
import com.example.core.designsystem.GemScreen
import com.example.core.designsystem.GemSelectChip
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemTopBar
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaDeliveryWindow
import com.example.core.designsystem.drovaLocalizeDigits
import com.example.core.designsystem.drovaPrice
import com.example.domain.model.PaymentMethod
import com.example.presentation.customer.CustomerViewModel

/**
 * Checkout on the approved design: the address card with its change action, the delivery
 * time card, the payment card, the order note, the totals card and the lime confirm pill.
 * The address sheet and the address form behave exactly as they did before.
 */
@Composable
fun CheckoutScreen(
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier,
    onSignInAgain: () -> Unit = {}
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val cartRestaurant by viewModel.cartRestaurant.collectAsState()
    val subtotal by viewModel.cartSubtotalEgp.collectAsState()
    val deliveryFee by viewModel.cartDeliveryFeeEgp.collectAsState()
    val hasDeliveryAddress by viewModel.hasDeliveryAddress.collectAsState()
    val total by viewModel.cartTotalEgp.collectAsState()
    val platformFee = viewModel.platformFeeEgp

    val selectedAddress by viewModel.selectedAddress.collectAsState()
    val checkoutMessage by viewModel.checkoutMessage.collectAsState()
    val savedAddresses by viewModel.savedAddresses.collectAsState()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsState()
    val specialInstructions by viewModel.specialInstructions.collectAsState()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsState()
    val orderSubmitFailed by viewModel.orderSubmitFailed.collectAsState()
    val orderSubmitFailedAt by viewModel.orderSubmitFailedAt.collectAsState()

    // A send that did not land goes to the reconnect screen, which is the retry for that order.
    if (orderSubmitFailed) {
        ReconnectScreen(
            lastSyncLabel = orderSubmitFailedAt.ifBlank { "الآن" },
            onRetry = { viewModel.placeOrder() },
            onSignInAgain = {
                viewModel.dismissOrderSubmitFailure()
                onSignInAgain()
            },
            onBack = {
                viewModel.dismissOrderSubmitFailure()
                viewModel.navigateBack()
            }
        )
        return
    }

    var showAddressSheet by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    GemScreen(
        modifier = modifier.testTag("checkout_screen"),
        topBar = { GemTopBar(title = "إتمام الطلب", onBack = { viewModel.navigateBack() }) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GemColor.Page)
                    .padding(horizontal = GemSize.screenPad, vertical = 10.dp)
            ) {
                if (isPlacingOrder) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = GemColor.Lime,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("بنأكد الطلب...", style = GemType.small)
                    }
                }
                GemLimeButton(
                    text = "تأكيد الطلب",
                    icon = Icons.Filled.CheckCircle,
                    enabled = !isPlacingOrder && hasDeliveryAddress,
                    modifier = Modifier.testTag("checkout_confirm_btn"),
                    onClick = { viewModel.placeOrder() }
                )
            }
        }
    ) { _ ->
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
            if (!hasDeliveryAddress || checkoutMessage != null) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GemColor.DangerBg)
                            .border(1.dp, GemColor.Danger.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                            .padding(12.dp)
                            .testTag("checkout_address_hint")
                    ) {
                        Text(
                            text = checkoutMessage ?: "أضف عنوان توصيل الأول عشان تقدر تأكد الطلب.",
                            style = GemType.small.copy(color = GemColor.Danger)
                        )
                    }
                }
            }

            item {
                GemCard(padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GemColor.MapGround),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = GemColor.Lime,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("عنوان التوصيل", style = GemType.cardTitle)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                // No address yet is a sentence, never a bare dash between two empty fields.
                                text = if (hasDeliveryAddress) {
                                    drovaLocalizeDigits(
                                        "${selectedAddress.detailedAddressAr} — ${selectedAddress.districtAr}"
                                    )
                                } else {
                                    "لم يتم إضافة عنوان"
                                },
                                style = GemType.small.copy(fontSize = 12.sp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(RoundedCornerShape(50))
                                .border(1.dp, GemColor.Border, RoundedCornerShape(50))
                                .clickable {
                                    if (hasDeliveryAddress) showAddressSheet = true
                                    else showAddAddressDialog = true
                                }
                                .testTag("checkout_change_address_btn")
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = GemColor.Text,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (hasDeliveryAddress) "تغيير" else "إضافة",
                                style = GemType.chip.copy(color = GemColor.Text, fontSize = 12.sp)
                            )
                        }
                    }
                }
            }

            item {
                GemCard(padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(GemColor.TealDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = GemColor.Teal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("وقت التوصيل", style = GemType.cardTitle)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "في أسرع وقت — " +
                                    drovaDeliveryWindow(cartRestaurant?.deliveryTimeMin ?: 30),
                                style = GemType.small.copy(fontSize = 12.sp)
                            )
                        }
                    }
                }
            }

            item {
                GemCard {
                    Text("طريقة الدفع", style = GemType.cardTitle)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaymentPill(
                            method = PaymentMethod.CASH_ON_DELIVERY,
                            label = "كاش",
                            selected = selectedPaymentMethod == PaymentMethod.CASH_ON_DELIVERY,
                            testTag = "pay_method_cash",
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.selectPaymentMethod(PaymentMethod.CASH_ON_DELIVERY) }
                        )
                        PaymentPill(
                            method = PaymentMethod.CREDIT_CARD,
                            label = "فيزا",
                            selected = selectedPaymentMethod == PaymentMethod.CREDIT_CARD,
                            testTag = "pay_method_card",
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.selectPaymentMethod(PaymentMethod.CREDIT_CARD) }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaymentPill(
                            method = PaymentMethod.WALLET,
                            label = "المحفظة",
                            selected = selectedPaymentMethod == PaymentMethod.WALLET,
                            testTag = "pay_method_wallet",
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.selectPaymentMethod(PaymentMethod.WALLET) }
                        )
                        PaymentPill(
                            method = PaymentMethod.INSTAPAY,
                            label = "إنستاباي",
                            selected = selectedPaymentMethod == PaymentMethod.INSTAPAY,
                            testTag = "pay_method_instapay",
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.selectPaymentMethod(PaymentMethod.INSTAPAY) }
                        )
                    }
                }
            }

            item {
                GemCard {
                    Text("ملاحظة على الطلب", style = GemType.cardTitle)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = specialInstructions,
                        onValueChange = { viewModel.updateSpecialInstructions(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_instructions_input"),
                        placeholder = { Text("أي ملاحظة للمطعم أو للكابتن", style = GemType.small) },
                        minLines = 2,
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
                }
            }

            item {
                GemCard(padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
                    Text("ملخص الطلب", style = GemType.cardTitle)
                    Spacer(Modifier.height(6.dp))
                    GemKeyValueRow("المجموع", drovaPrice(subtotal))
                    GemKeyValueRow(
                        "التوصيل",
                        // No address yet means no delivery number at all: a zero would claim delivery is free.
                        when {
                            !hasDeliveryAddress -> "يتحدد بعد اختيار العنوان"
                            deliveryFee > 0.0 -> drovaPrice(deliveryFee)
                            else -> "يتحدد حسب المنطقة"
                        }
                    )
                    GemKeyValueRow("رسوم المنصة", drovaPrice(platformFee))
                    Spacer(Modifier.height(6.dp))
                    GemDivider()
                    Spacer(Modifier.height(6.dp))
                    GemKeyValueRow(
                        label = "الإجمالي",
                        value = drovaPrice(total),
                        valueColor = GemColor.Lime,
                        valueWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showAddressSheet) {
        AlertDialog(
            onDismissRequest = { showAddressSheet = false },
            containerColor = GemColor.Card,
            title = { Text("اختار عنوان", style = GemType.cardTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedAddresses.forEach { address ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GemColor.Chip)
                                .clickable {
                                    viewModel.selectAddress(address)
                                    showAddressSheet = false
                                }
                                .testTag("address_option_${address.id}")
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = if (address.isDefault) GemColor.Lime else GemColor.Muted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(address.labelAr, style = GemType.bodyStrong)
                                Text(
                                    drovaLocalizeDigits("${address.detailedAddressAr} — ${address.districtAr}"),
                                    style = GemType.small
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAddressSheet = false
                        showAddAddressDialog = true
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = GemColor.Lime,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("عنوان جديد", style = GemType.bodyStrong.copy(color = GemColor.Lime))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressSheet = false }) {
                    Text("إلغاء", style = GemType.bodyStrong.copy(color = GemColor.Muted))
                }
            }
        )
    }

    if (showAddAddressDialog) {
        AddAddressDialog(
            onDismiss = {
                showAddAddressDialog = false
                viewModel.clearCheckoutMessage()
            },
            onConfirm = { label, district, details ->
                viewModel.addNewAddress(label, district, details)
                showAddAddressDialog = false
            }
        )
    }
}

@Composable
private fun PaymentPill(
    method: PaymentMethod,
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) GemColor.Lime else GemColor.Chip)
            .border(
                1.dp,
                if (selected) GemColor.Lime else GemColor.Border,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (method == PaymentMethod.CASH_ON_DELIVERY) Icons.Filled.Payments
            else Icons.Filled.CreditCard,
            contentDescription = null,
            tint = if (selected) GemColor.OnLime else GemColor.Text,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = GemType.chip.copy(
                color = if (selected) GemColor.OnLime else GemColor.Text,
                fontSize = 13.sp
            ),
            maxLines = 1
        )
        if (selected) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = GemColor.OnLime,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun AddAddressDialog(
    onDismiss: () -> Unit,
    onConfirm: (label: String, district: String, details: String) -> Unit
) {
    var label by remember { mutableStateOf("البيت") }
    var district by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GemColor.Card,
        title = { Text("عنوان جديد", style = GemType.cardTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GemField(label, "الاسم (البيت، الشغل...)") { label = it }
                GemField(district, "المنطقة") { district = it }
                GemField(details, "العنوان بالتفصيل") { details = it }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(label, district, details) },
                modifier = Modifier.testTag("checkout_add_address_confirm")
            ) {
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

@Composable
private fun GemField(value: String, placeholder: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, style = GemType.small) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GemColor.Lime,
            unfocusedBorderColor = GemColor.Border,
            focusedContainerColor = GemColor.Chip,
            unfocusedContainerColor = GemColor.Chip,
            focusedTextColor = GemColor.Text,
            unfocusedTextColor = GemColor.Text,
            cursorColor = GemColor.Lime
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
