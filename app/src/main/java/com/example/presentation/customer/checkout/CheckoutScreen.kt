package com.example.presentation.customer.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.domain.model.PaymentMethod
import com.example.presentation.customer.CustomerViewModel
import com.example.ui.theme.*

/**
 * Checkout on the approved Flow design: address card with its change action, the
 * captain note, the payment card, the order summary card and the white bottom
 * sheet with the total and the confirm pill.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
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

    val selectedAddress by viewModel.selectedAddress.collectAsState()
    val hasDeliveryAddress by viewModel.hasDeliveryAddress.collectAsState()
    val checkoutMessage by viewModel.checkoutMessage.collectAsState()
    var showAddAddressDialog by remember { mutableStateOf(false) }
    val savedAddresses by viewModel.savedAddresses.collectAsState()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsState()
    val specialInstructions by viewModel.specialInstructions.collectAsState()
    val isPlacingOrder by viewModel.isPlacingOrder.collectAsState()

    var showAddressSheet by remember { mutableStateOf(false) }
    val currency = if (isAr) "ج.م" else "EGP"

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drovaPageGradient()
            .testTag("checkout_screen"),
        containerColor = Color.Transparent,
        topBar = {
            DrovaFlowHeader(
                title = if (isAr) "إتمام الطلب" else "Checkout",
                subtitle = if (isAr) "خطوة أخيرة قبل ما نجهز طلبك" else "One last step",
                onBack = { viewModel.navigateBack() }
            )
        },
        bottomBar = {
            DrovaFlowBottomBar(
                totalLabel = if (isAr) "الإجمالي" else "Total",
                totalValue = drovaPrice(total, currency),
                actionLabel = if (isAr) "تأكيد الطلب" else "Confirm order",
                onAction = { viewModel.placeOrder() },
                // A basket without a real delivery address cannot become an order, so the button
                // says that instead of accepting a tap that goes nowhere.
                enabled = cartItems.isNotEmpty() && hasDeliveryAddress && !isPlacingOrder,
                loading = isPlacingOrder,
                actionTestTag = "checkout_confirm_order_btn"
            )
        }
    ) { innerPadding ->
        if (showAddAddressDialog) {
            var label by remember { mutableStateOf("") }
            var district by remember { mutableStateOf("") }
            var detailed by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showAddAddressDialog = false },
                title = {
                    Text(
                        text = if (isAr) "إضافة عنوان التوصيل" else "Add a delivery address",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = label,
                            onValueChange = { label = it },
                            placeholder = { Text(if (isAr) "اسم العنوان (مثال: البيت)" else "Label (e.g. Home)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = district,
                            onValueChange = { district = it },
                            placeholder = { Text(if (isAr) "المنطقة (مثال: 6 أكتوبر)" else "District / City") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = detailed,
                            onValueChange = { detailed = it },
                            placeholder = { Text(if (isAr) "الشارع، العمارة، الشقة" else "Street, building, apartment") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (detailed.isNotBlank()) {
                                viewModel.addNewAddress(
                                    label.ifBlank { if (isAr) "البيت" else "Home" },
                                    district,
                                    detailed
                                )
                                viewModel.clearCheckoutMessage()
                                showAddAddressDialog = false
                            }
                        },
                        modifier = Modifier.testTag("checkout_add_address_confirm")
                    ) {
                        Text(if (isAr) "حفظ العنوان" else "Save address")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddAddressDialog = false }) {
                        Text(if (isAr) "إلغاء" else "Cancel")
                    }
                }
            )
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    if (!hasDeliveryAddress || checkoutMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DrovaFlowColor.Soft,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = checkoutMessage
                                    ?: if (isAr) "أضف عنوان توصيل الأول عشان تقدر تأكد الطلب."
                                    else "Add a delivery address before you can confirm the order.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = DrovaFlowColor.Ink,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier.padding(10.dp).testTag("checkout_address_hint")
                            )
                        }
                    }
                    DrovaFlowSectionTitle(
                        text = if (isAr) "التوصيل إلى" else "Deliver to",
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    )
                    DrovaFlowCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAddressSheet = true }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(DrovaFlowColor.Track, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = DrovaFlowColor.Primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) selectedAddress.labelAr else selectedAddress.labelEn,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = DrovaFlowColor.Ink
                                    )
                                )
                                Text(
                                    text = drovaLocalizeDigits("${selectedAddress.detailedAddressAr} — ${selectedAddress.districtAr}"),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        color = DrovaFlowColor.Muted
                                    ),
                                    maxLines = 2
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(
                                onClick = { if (hasDeliveryAddress) showAddressSheet = true else showAddAddressDialog = true },
                                modifier = Modifier.testTag("checkout_change_address_btn")
                            ) {
                                Text(
                                    text = if (hasDeliveryAddress) {
                                        if (isAr) "تغيير" else "Change"
                                    } else {
                                        if (isAr) "إضافة عنوان" else "Add address"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DrovaFlowColor.Primary,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column {
                    DrovaFlowSectionTitle(
                        text = if (isAr) "ملاحظات للكابتن" else "Note for the captain",
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    )
                    DrovaFlowCard(padding = 12) {
                        OutlinedTextField(
                            value = specialInstructions,
                            onValueChange = { viewModel.updateSpecialInstructions(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_instructions_input"),
                            placeholder = {
                                Text(
                                    text = if (isAr) {
                                        "مثال: رن جرس الباب، التسليم عند البوابة..."
                                    } else {
                                        "e.g. ring the bell, hand it at the gate..."
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaFlowColor.Muted,
                                        fontSize = 12.sp
                                    )
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DrovaFlowColor.Primary,
                                unfocusedBorderColor = DrovaFlowColor.Line,
                                focusedContainerColor = DrovaFlowColor.Soft,
                                unfocusedContainerColor = DrovaFlowColor.Soft
                            )
                        )
                    }
                }
            }

            item {
                Column {
                    DrovaFlowSectionTitle(
                        text = if (isAr) "طريقة الدفع" else "Payment method",
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    )
                    DrovaFlowCard {
                        PaymentMethodRow(
                            title = if (isAr) "الدفع نقداً عند الاستلام" else "Cash on delivery",
                            subtitle = if (isAr) "ادفع للكابتن عند استلام وجبتك" else "Pay the captain on arrival",
                            icon = Icons.Default.Payments,
                            isSelected = selectedPaymentMethod == PaymentMethod.CASH_ON_DELIVERY,
                            badge = if (isAr) "نشط ومتاح" else "Active",
                            badgeColor = DrovaSuccess,
                            onClick = { viewModel.selectPaymentMethod(PaymentMethod.CASH_ON_DELIVERY) },
                            testTag = "pay_method_cash"
                        )
                    }
                }
            }

            item {
                Column {
                    DrovaFlowSectionTitle(
                        text = if (isAr) {
                            "ملخص الطلب (${drovaCount(cartItems.size)})"
                        } else {
                            "Order summary (${cartItems.size})"
                        },
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                    )
                    DrovaFlowCard(padding = 14) {
                        cartItems.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${drovaCount(item.quantity)} × " +
                                        (if (isAr) item.menuItem.nameAr else item.menuItem.nameEn),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        color = DrovaFlowColor.Ink
                                    ),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = drovaPrice(item.totalEgp, currency),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DrovaFlowColor.Ink
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        DrovaFlowDivider()
                        Spacer(Modifier.height(10.dp))
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "المجموع الفرعي" else "Subtotal",
                            value = drovaPrice(subtotal, currency)
                        )
                        Spacer(Modifier.height(8.dp))
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "التوصيل" else "Delivery",
                            value = drovaPrice(deliveryFee, currency)
                        )
                        Spacer(Modifier.height(8.dp))
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "رسوم الخدمة" else "Service fee",
                            value = drovaPrice(platformFee, currency)
                        )
                        Spacer(Modifier.height(12.dp))
                        DrovaFlowDivider()
                        Spacer(Modifier.height(12.dp))
                        DrovaFlowLabelValueRow(
                            label = if (isAr) "الإجمالي" else "Total",
                            value = drovaPrice(total, currency),
                            strong = true
                        )
                    }
                }
            }
        }
    }

    if (showAddressSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddressSheet = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .navigationBarsPadding()
            ) {
                DrovaFlowSectionTitle(
                    text = if (isAr) "اختر عنوان التوصيل" else "Choose the delivery address",
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                savedAddresses.forEach { addr ->
                    val isSelected = addr.id == selectedAddress.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) DrovaFlowColor.Track else DrovaFlowColor.Soft,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) DrovaFlowColor.Primary else DrovaFlowColor.Line
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                viewModel.selectAddress(addr)
                                showAddressSheet = false
                            }
                            .testTag("address_option_${addr.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) {
                                    Icons.Default.RadioButtonChecked
                                } else {
                                    Icons.Default.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = if (isSelected) DrovaFlowColor.Primary else DrovaFlowColor.Muted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isAr) addr.labelAr else addr.labelEn,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = DrovaFlowColor.Ink
                                    )
                                )
                                Text(
                                    text = drovaLocalizeDigits("${addr.detailedAddressAr} — ${addr.districtAr}"),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        color = DrovaFlowColor.Muted
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                DrovaFlowBottomActionOnly(
                    label = if (isAr) "إغلاق" else "Close",
                    onClick = { showAddressSheet = false }
                )
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun PaymentMethodRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    badge: String,
    badgeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSelected) {
                Icons.Default.RadioButtonChecked
            } else {
                Icons.Default.RadioButtonUnchecked
            },
            contentDescription = null,
            tint = if (isSelected) DrovaFlowColor.Primary else DrovaFlowColor.Line,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(DrovaFlowColor.Track, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DrovaFlowColor.Primary,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DrovaFlowColor.Ink
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    color = DrovaFlowColor.Muted
                ),
                maxLines = 1
            )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = badgeColor.copy(alpha = 0.14f)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
