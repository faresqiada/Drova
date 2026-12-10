package com.example.presentation.customer.orders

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemDivider
import com.example.core.designsystem.GemOutlineButton
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemStateCard
import com.example.core.designsystem.GemStatusPill
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaLocalizeDigits
import com.example.core.designsystem.drovaOrderNumber
import com.example.core.designsystem.drovaPrice0
import com.example.domain.model.Order
import com.example.presentation.customer.CustomerViewModel

private enum class OrdersFilter { ACTIVE, PAST, CANCELLED }

/**
 * The customer's orders on the approved design: the three filter pills, then one card per
 * order with its status pill, its number and total, and the one action that fits it.
 * Active, past and cancelled are the same three states the screen always had.
 */
@Composable
fun CustomerOrdersScreen(
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier
) {
    val activeOrders by viewModel.activeCustomerOrders.collectAsState()
    val pastOrders by viewModel.pastCustomerOrders.collectAsState()

    var filter by remember { mutableStateOf(OrdersFilter.ACTIVE) }
    var orderPendingCancel by remember { mutableStateOf<Order?>(null) }

    val cancelled = pastOrders.filter { it.status.isFailure }
    val completed = pastOrders.filterNot { it.status.isFailure }
    val shown = when (filter) {
        OrdersFilter.ACTIVE -> activeOrders
        OrdersFilter.PAST -> completed
        OrdersFilter.CANCELLED -> cancelled
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GemColor.Page)
            .testTag("customer_orders_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = GemSize.screenPad, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill(
                text = "الحالية",
                selected = filter == OrdersFilter.ACTIVE,
                testTag = "orders_tab_active",
                onClick = { filter = OrdersFilter.ACTIVE }
            )
            FilterPill(
                text = "السابقة",
                selected = filter == OrdersFilter.PAST,
                testTag = "orders_tab_history",
                onClick = { filter = OrdersFilter.PAST }
            )
            FilterPill(
                text = "الملغية",
                selected = filter == OrdersFilter.CANCELLED,
                testTag = "orders_tab_cancelled",
                onClick = { filter = OrdersFilter.CANCELLED }
            )
        }

        if (shown.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(GemSize.screenPad),
                contentAlignment = Alignment.TopCenter
            ) {
                GemStateCard(
                    icon = Icons.Outlined.ReceiptLong,
                    title = when (filter) {
                        OrdersFilter.ACTIVE -> "مفيش طلبات شغالة"
                        OrdersFilter.PAST -> "مفيش طلبات سابقة"
                        OrdersFilter.CANCELLED -> "مفيش طلبات ملغية"
                    },
                    body = "طلباتك هتظهر هنا أول ما تعمل طلب",
                    action = {
                        Box(Modifier.testTag("empty_orders_action_btn")) {
                            GemOutlineButton(
                                text = "اتفرج على المطاعم",
                                contentColor = GemColor.Lime,
                                borderColor = GemColor.Lime,
                                onClick = {
                                    viewModel.selectTab(com.example.presentation.customer.CustomerTab.HOME)
                                }
                            )
                        }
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
                items(shown) { order ->
                    if (order.status.isTerminal || order.status.isFailure) {
                        PastOrderCard(
                            order = order,
                            onDetailsClick = { viewModel.navigateToOrderDetail(order.id) },
                            onReorderClick = { viewModel.reorder(order) }
                        )
                    } else {
                        ActiveOrderCard(
                            order = order,
                            onTrackClick = { viewModel.navigateToOrderTracking(order.id) },
                            onCancelClick = { orderPendingCancel = order }
                        )
                    }
                }
            }
        }
    }

    orderPendingCancel?.let { order ->
        AlertDialog(
            onDismissRequest = { orderPendingCancel = null },
            containerColor = GemColor.Card,
            title = { Text("تلغي الطلب؟", style = GemType.cardTitle) },
            text = {
                Text(
                    "الطلب ${drovaOrderNumber(order.orderNumber)} هيتلغي ومش هيتحضّر.",
                    style = GemType.small
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelOrder(order.id)
                        orderPendingCancel = null
                    },
                    modifier = Modifier.testTag("confirm_cancel_customer_order")
                ) {
                    Text("إلغاء الطلب", style = GemType.bodyStrong.copy(color = GemColor.Danger))
                }
            },
            dismissButton = {
                TextButton(onClick = { orderPendingCancel = null }) {
                    Text("رجوع", style = GemType.bodyStrong.copy(color = GemColor.Muted))
                }
            }
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.FilterPill(
    text: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(GemSize.chipHeight)
            .clip(RoundedCornerShape(50))
            .background(if (selected) GemColor.Lime else GemColor.Card)
            .border(
                1.dp,
                if (selected) GemColor.Lime else GemColor.BorderSoft,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = GemType.chip.copy(color = if (selected) GemColor.OnLime else GemColor.Text)
        )
    }
}

/** A live order: the status pill, the number and total, the promise, then the track action. */
@Composable
private fun ActiveOrderCard(
    order: Order,
    onTrackClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    GemCard(
        modifier = Modifier.testTag("active_order_card_" + order.id),
        padding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
    ) {
        // The status pill sits right beside the name, as the design draws it.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = order.restaurantNameAr,
                style = GemType.cardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(8.dp))
            GemStatusPill(text = order.status.badgeLabelAr, lime = true)
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "الطلب ${drovaOrderNumber(order.orderNumber)} — ${drovaPrice0(order.totalEgp)}",
            style = GemType.body.copy(color = GemColor.Muted, fontSize = 13.sp)
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = GemColor.Muted,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "هيوصل خلال ${drovaCount(order.estimatedArrivalMin)} دقيقة",
                style = GemType.small.copy(fontSize = 12.sp)
            )
        }
        Spacer(Modifier.height(12.dp))
        GemDivider()
        Spacer(Modifier.height(12.dp))
        GemOutlineButton(
            text = "تتبع الطلب",
            icon = Icons.Filled.MyLocation,
            contentColor = GemColor.Lime,
            borderColor = GemColor.Lime,
            modifier = Modifier.testTag("track_order_btn_" + order.id),
            onClick = onTrackClick
        )
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = onCancelClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cancel_order_btn_" + order.id)
        ) {
            Text("إلغاء الطلب", style = GemType.small.copy(color = GemColor.Danger))
        }
    }
}

/** A finished or cancelled order: the same card with the reorder action. */
@Composable
private fun PastOrderCard(
    order: Order,
    onDetailsClick: () -> Unit,
    onReorderClick: () -> Unit
) {
    GemCard(
        modifier = Modifier.testTag("past_order_card_" + order.id),
        padding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = order.restaurantNameAr,
                style = GemType.cardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(8.dp))
            GemStatusPill(text = order.status.badgeLabelAr, lime = false)
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "الطلب ${drovaOrderNumber(order.orderNumber)} — ${drovaPrice0(order.totalEgp)}",
            style = GemType.body.copy(color = GemColor.Muted, fontSize = 13.sp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = drovaLocalizeDigits(order.createdAtFormatted),
            style = GemType.small.copy(fontSize = 12.sp)
        )
        Spacer(Modifier.height(12.dp))
        GemDivider()
        Spacer(Modifier.height(12.dp))
        GemOutlineButton(
            text = "إعادة الطلب",
            icon = Icons.Filled.Refresh,
            contentColor = GemColor.Text,
            borderColor = GemColor.Border,
            modifier = Modifier.testTag("reorder_btn_" + order.id),
            onClick = onReorderClick
        )
        Spacer(Modifier.height(6.dp))
        TextButton(
            onClick = onDetailsClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("view_details_btn_" + order.id)
        ) {
            Text("تفاصيل الطلب", style = GemType.small.copy(color = GemColor.Muted))
        }
    }
}
