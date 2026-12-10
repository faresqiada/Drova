package com.example.presentation.restaurant.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemDivider
import com.example.core.designsystem.GemLimeButton
import com.example.core.designsystem.GemOutlineButton
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemTopChip
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaDigits
import com.example.core.designsystem.drovaPrice0
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.chat.OrderChatDialog

/**
 * The restaurant's order sheet on the approved design: the live chip, the order number and its
 * age, the itemised dishes, the total, the payment method, the captain card, and one lime
 * action at the bottom that moves the order to its next stage.
 *
 * The design draws the total as the sum of the dish rows. On a real order the customer's total
 * also carries the delivery fee and the platform fee, so those two lines sit above the total
 * whenever they are not zero. Hiding them would hide money the customer pays.
 */
@Composable
fun RestaurantOrderDetailDialog(
    order: Order,
    restaurantViewModel: RestaurantViewModel,
    onDismiss: () -> Unit
) {
    var showRejectDialog by remember { mutableStateOf(false) }
    var showCaptainChat by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showRejectDialog) {
        RejectOrderDialog(
            order = order,
            onConfirmReject = { reason ->
                restaurantViewModel.rejectOrder(order.id, reason)
                showRejectDialog = false
                onDismiss()
            },
            onDismiss = { showRejectDialog = false }
        )
    }

    if (showCaptainChat && order.captainId != null) {
        OrderChatDialog(
            orderId = order.id,
            orderCode = order.orderNumber,
            restaurantId = order.restaurantId,
            captainUid = order.captainId.orEmpty(),
            counterpartName = order.captainName.orEmpty(),
            counterpartNote = "كابتن التوصيل",
            iAmRestaurant = true,
            onDismiss = { showCaptainChat = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.94f)
                .testTag("restaurant_order_detail_dialog"),
            shape = RoundedCornerShape(GemSize.cardRadius),
            color = GemColor.Page
        ) {
            Column(Modifier.fillMaxSize()) {
                // Top bar: live chip on the leading edge, title centred, back chevron.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(GemSize.topBarHeight)
                        .padding(horizontal = GemSize.screenPad),
                    contentAlignment = Alignment.Center
                ) {
                    Text("تفاصيل الطلب", style = GemType.screenTitle)
                    Box(Modifier.align(Alignment.CenterEnd)) {
                        if (order.status.isActive) GemTopChip("مباشر", GemColor.Lime)
                    }
                    Box(
                        Modifier
                            .align(Alignment.CenterStart)
                            .size(36.dp)
                            .testTag("close_order_detail_dialog"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.ChevronRight,
                            contentDescription = "رجوع",
                            tint = GemColor.Text,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = GemSize.screenPad),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (order.status == OrderStatus.REJECTED && !order.rejectionReason.isNullOrBlank()) {
                        Banner(
                            title = "تم رفض الطلب",
                            body = order.rejectionReason.orEmpty(),
                            fg = GemColor.Danger,
                            bg = GemColor.DangerBg,
                            border = GemColor.Danger.copy(alpha = 0.4f)
                        )
                    }
                    if (!order.cancellationReason.isNullOrBlank()) {
                        Banner(
                            title = "العميل ألغى الطلب",
                            body = order.cancellationReason.orEmpty(),
                            fg = GemColor.Amber,
                            bg = GemColor.AmberBg,
                            border = GemColor.AmberBorder
                        )
                    }

                    // Items and total.
                    GemCard(padding = PaddingValues(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(
                                text = "الطلب " + drovaDigits(order.orderNumber),
                                style = GemType.cardTitle.copy(fontSize = 17.sp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(order.createdAtFormatted, style = GemType.small)
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = GemColor.Muted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        GemDivider()
                        Spacer(Modifier.height(10.dp))

                        order.items.forEach { item ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(50))
                                        .border(1.dp, GemColor.Lime.copy(alpha = 0.5f), RoundedCornerShape(50))
                                        .background(GemColor.Chip)
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        "×" + drovaCount(item.quantity),
                                        style = GemType.smallStrong.copy(color = GemColor.Lime, fontSize = 12.sp)
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = item.nameAr,
                                    style = GemType.bodyStrong.copy(fontSize = 14.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = drovaPrice0(item.totalEgp),
                                    style = GemType.body.copy(color = GemColor.Muted, fontSize = 13.sp)
                                )
                            }
                            if (item.notes.isNotBlank()) {
                                Text(
                                    "ملاحظة: " + item.notes,
                                    style = GemType.small.copy(fontSize = 11.sp, color = GemColor.Amber),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        DottedDivider()
                        Spacer(Modifier.height(10.dp))

                        if (order.deliveryFeeEgp > 0) {
                            FeeRow("التوصيل", drovaPrice0(order.deliveryFeeEgp))
                        }
                        if (order.platformFeeEgp > 0) {
                            FeeRow("رسوم المنصة", drovaPrice0(order.platformFeeEgp))
                        }
                        if (order.discountEgp > 0) {
                            FeeRow("الخصم", "− " + drovaPrice0(order.discountEgp), GemColor.Lime)
                        }
                        if (order.deliveryFeeEgp > 0 || order.platformFeeEgp > 0 || order.discountEgp > 0) {
                            Spacer(Modifier.height(6.dp))
                        }

                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(drovaPrice0(order.totalEgp), style = GemType.priceLarge)
                            Spacer(Modifier.weight(1f))
                            Text("الإجمالي", style = GemType.cardTitle.copy(fontSize = 15.sp))
                        }
                    }

                    // Payment method, exactly as the customer chose it.
                    Text(
                        "طريقة الدفع",
                        style = GemType.cardTitle.copy(fontSize = 15.sp),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PaymentPill(
                            label = shortPaymentLabel(order.paymentMethod),
                            icon = Icons.Filled.Payments,
                            selected = true,
                            modifier = Modifier.weight(1f)
                        )
                        PaymentPill(
                            label = shortPaymentLabel(otherMethod(order.paymentMethod)),
                            icon = Icons.Filled.CreditCard,
                            selected = false,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Captain card.
                    if (order.captainId != null || !order.captainName.isNullOrBlank()) {
                        GemCard(padding = PaddingValues(14.dp)) {
                            Text(
                                "الكابتن",
                                style = GemType.smallStrong.copy(color = GemColor.Muted),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircleIconButton(
                                    icon = Icons.Filled.Phone,
                                    description = "اتصال بالكابتن",
                                    background = GemColor.TealDeep,
                                    tint = GemColor.Lime
                                ) {
                                    order.captainPhone?.let { context.startDial(it) }
                                }
                                Spacer(Modifier.width(10.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(GemColor.Lime)
                                        .padding(horizontal = 16.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.HeadsetMic,
                                        contentDescription = null,
                                        tint = GemColor.OnLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "للسكلي",
                                        style = GemType.bodyStrong.copy(color = GemColor.OnLime, fontSize = 13.sp)
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        order.captainName ?: "لم يُعيَّن كابتن",
                                        style = GemType.bodyStrong.copy(fontSize = 14.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "درو " + drovaCount((order.captainId ?: "").hashCode().and(0xFFFF)),
                                            style = GemType.small.copy(fontSize = 11.sp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = GemColor.Lime,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            drovaDigits(String.format(java.util.Locale.US, "%.1f", order.captainRating)),
                                            style = GemType.smallStrong.copy(color = GemColor.Muted, fontSize = 11.sp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Box(Modifier.size(44.dp)) {
                                    Box(
                                        Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(GemColor.Teal),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            (order.captainName ?: "؟").take(1),
                                            style = GemType.cardTitle.copy(color = GemColor.Text)
                                        )
                                    }
                                    Box(
                                        Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(11.dp)
                                            .clip(CircleShape)
                                            .background(GemColor.Lime)
                                            .border(2.dp, GemColor.Card, CircleShape)
                                    )
                                }
                            }
                        }
                    }

                    if (order.visibleNotes.isNotBlank()) {
                        GemCard(padding = PaddingValues(14.dp)) {
                            Text(
                                "ملاحظات العميل",
                                style = GemType.smallStrong.copy(color = GemColor.Muted),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                order.visibleNotes,
                                style = GemType.body.copy(fontSize = 13.sp),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                        }
                    }

                    if (!order.deliveryAddressAr.isBlank()) {
                        GemCard(padding = PaddingValues(14.dp)) {
                            Text(
                                "عنوان التوصيل",
                                style = GemType.smallStrong.copy(color = GemColor.Muted),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                order.deliveryAddressAr,
                                style = GemType.body.copy(fontSize = 13.sp),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }

                // One lime action for the order's next stage; reject stays available while
                // the order is still waiting for the restaurant.
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = GemSize.screenPad, vertical = 12.dp)
                ) {
                    when (order.status) {
                        OrderStatus.CREATED -> {
                            GemLimeButton(
                                text = "تأكيد الطلب",
                                icon = Icons.Filled.SoupKitchen,
                                onClick = { restaurantViewModel.confirmOrder(order.id) }
                            )
                            Spacer(Modifier.height(8.dp))
                            GemOutlineButton(
                                text = "رفض الطلب",
                                contentColor = GemColor.Danger,
                                borderColor = GemColor.Danger.copy(alpha = 0.5f),
                                onClick = { showRejectDialog = true }
                            )
                        }

                        OrderStatus.RESTAURANT_CONFIRMED -> GemLimeButton(
                            text = "ابدأ التحضير",
                            icon = Icons.Filled.SoupKitchen,
                            onClick = { restaurantViewModel.startPreparing(order.id) }
                        )

                        OrderStatus.PREPARING -> GemLimeButton(
                            text = "جاهز للاستلام",
                            icon = Icons.Filled.SoupKitchen,
                            onClick = { restaurantViewModel.markReadyForPickup(order.id) }
                        )

                        else -> {
                            val label = when (order.status) {
                                OrderStatus.READY_FOR_PICKUP -> "بانتظار استلام الكابتن"
                                OrderStatus.CAPTAIN_ASSIGNED -> "الكابتن في الطريق للاستلام"
                                OrderStatus.PICKED_UP -> "الكابتن استلم الطلب"
                                OrderStatus.ON_THE_WAY -> "الطلب في الطريق للعميل"
                                OrderStatus.DELIVERED -> "تم تسليم الطلب"
                                OrderStatus.CANCELLED -> "الطلب ملغي"
                                OrderStatus.REJECTED -> "الطلب مرفوض"
                                else -> order.status.titleAr
                            }
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .background(GemColor.Chip)
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, style = GemType.bodyStrong.copy(color = GemColor.Muted))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeeRow(label: String, value: String, valueColor: Color = GemColor.Muted) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(value, style = GemType.small.copy(fontSize = 12.sp, color = valueColor))
        Spacer(Modifier.weight(1f))
        Text(label, style = GemType.small.copy(fontSize = 12.sp))
    }
}

@Composable
private fun PaymentPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) GemColor.Lime else Color.Transparent)
            .border(
                1.dp,
                if (selected) GemColor.Lime else GemColor.Border,
                RoundedCornerShape(50)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) GemColor.OnLime else GemColor.Text,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            label,
            style = GemType.bodyStrong.copy(
                color = if (selected) GemColor.OnLime else GemColor.Text,
                fontSize = 13.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    background: Color,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun Banner(title: String, body: String, fg: Color, bg: Color, border: Color) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(GemSize.innerRadius))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(GemSize.innerRadius))
            .padding(14.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(title, style = GemType.bodyStrong.copy(color = fg, fontSize = 13.sp))
        Spacer(Modifier.height(4.dp))
        Text(body, style = GemType.small.copy(color = fg.copy(alpha = 0.9f)))
    }
}

@Composable
private fun DottedDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(GemColor.BorderSoft)
    )
}

/** The short name the design prints on the pill, so nothing is cut mid-word. */
private fun shortPaymentLabel(method: PaymentMethod): String = when (method) {
    PaymentMethod.CASH_ON_DELIVERY -> "كاش"
    PaymentMethod.CREDIT_CARD -> "فيزا"
    PaymentMethod.WALLET -> "المحفظة"
    PaymentMethod.INSTAPAY -> "إنستاباي"
    PaymentMethod.VODAFONE_CASH -> "فودافون كاش"
}

private fun otherMethod(method: PaymentMethod): PaymentMethod =
    if (method == PaymentMethod.CASH_ON_DELIVERY) PaymentMethod.CREDIT_CARD else PaymentMethod.CASH_ON_DELIVERY

private fun android.content.Context.startDial(number: String) {
    runCatching {
        startActivity(
            android.content.Intent(
                android.content.Intent.ACTION_DIAL,
                android.net.Uri.parse("tel:" + number)
            )
        )
    }
}
