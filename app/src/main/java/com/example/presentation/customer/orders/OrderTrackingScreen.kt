package com.example.presentation.customer.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.*
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderTimelineEvent
import com.example.presentation.customer.CustomerViewModel
import com.example.ui.theme.*

@Composable
fun OrderTrackingScreen(
    order: Order,
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    var showCancelDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drovaPageGradient()
            .testTag("order_tracking_screen"),
        topBar = {
            DrovaFlowHeader(
                // One numeral system only: the order code is printed as it is issued,
                // because a Latin prefix next to Arabic-Indic digits reorders.
                title = order.orderNumber,
                subtitle = if (order.status.isFailure) {
                    if (isAr) "الطلب متوقف" else "Order stopped"
                } else {
                    order.status.titleAr
                },
                onBack = { viewModel.navigateBack() }
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. The live map card
            item {
                FlowMapCard(
                    etaMinutes = order.estimatedArrivalMin,
                    isAr = isAr,
                    active = !order.status.isTerminal && !order.status.isFailure
                )
            }

            // 2. Where the order is right now
            item {
                HeroOrderStatusCard(order = order)
            }

            // Cancellation or Rejection Reason Banner
            if (order.status == OrderStatus.CANCELLED && !order.cancellationReason.isNullOrBlank()) {
                item {
                    DrovaSurface(
                        modifier = Modifier.fillMaxWidth().testTag("cancellation_reason_banner"),
                        style = DrovaSurfaceStyle.FLAT,
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = null,
                                tint = DrovaError,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isAr) "سبب إلغاء الطلب:" else "Cancellation Reason:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DrovaError)
                                )
                                Text(
                                    text = order.cancellationReason,
                                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary, fontSize = 12.sp)
                                )
                            }
                        }
                    }
                }
            }

            if (order.status == OrderStatus.REJECTED && !order.rejectionReason.isNullOrBlank()) {
                item {
                    DrovaSurface(
                        modifier = Modifier.fillMaxWidth().testTag("rejection_reason_banner"),
                        style = DrovaSurfaceStyle.FLAT,
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = DrovaWarning,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isAr) "سبب رفض المطعم للطلب:" else "Restaurant Rejection Reason:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = DrovaWarning)
                                )
                                Text(
                                    text = order.rejectionReason,
                                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary, fontSize = 12.sp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Interactive 9-Stage Progress Timeline
            if (!order.status.isFailure) {
                item {
                    DrovaSectionContainer(
                        title = if (isAr) "مراحل تنفيذ الطلب (9 مراحل)" else "Order Lifecycle (9 Stages)",
                        style = DrovaSurfaceStyle.FLAT
                    ) {
                        NineStageOrderStepper(currentStatus = order.status)
                    }
                }
            }

            // 3. Captain Assigned Info Card (if assigned or beyond)
            if (order.status.stepIndex >= OrderStatus.CAPTAIN_ASSIGNED.stepIndex && !order.status.isTerminal) {
                item {
                    CaptainInfoCard(
                        captainName = order.captainName ?: "محمود عادل (كابتن DROVA)",
                        captainPhone = order.captainPhone ?: "+201198765432",
                        vehicleType = order.captainVehicleType ?: "سكوتر هوندا أبيض",
                        rating = order.captainRating
                    )
                }
            }

            // 4. Customer Receipt Confirmation (When Delivered)
            if (order.status == OrderStatus.DELIVERED) {
                item {
                    DrovaSurface(
                        modifier = Modifier.fillMaxWidth().testTag("confirm_delivery_card"),
                        style = DrovaSurfaceStyle.TONAL,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = DrovaSuccess,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAr) "تم تسليم الطلب بنجاح" else "Order Delivered",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DrovaDeep)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isAr) "يرجى تأكيد استلام وجبتك لإغلاق الحساب وتقييم التجربة." else "Please confirm receipt to complete the order.",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary, fontSize = 11.sp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            DrovaPrimaryButton(
                                text = if (isAr) "تأكيد استلام الطلب وإغلاق الحساب ✓" else "Confirm Receipt & Complete ✓",
                                onClick = { viewModel.advanceOrderSimulation(order.id) },
                                testTag = "confirm_delivered_btn"
                            )
                        }
                    }
                }
            }

            // 5. Restaurant & Delivery Details Card
            item {
                DrovaSectionContainer(
                    title = if (isAr) "تفاصيل المطعم والتوصيل" else "Restaurant & Delivery Info",
                    style = DrovaSurfaceStyle.FLAT
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(DrovaTurquoiseLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = DrovaPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = order.restaurantNameAr,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DrovaTextPrimary,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = order.restaurantAddressAr,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaTextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(DrovaSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = DrovaTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isAr) "عنوان التسليم" else "Dropoff Address",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DrovaTextPrimary,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = order.deliveryAddressAr,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaTextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // 6. Order Items & Invoice Summary
            item {
                DrovaSectionContainer(
                    title = if (isAr) "الوجبات المطلوبة (${order.items.size})" else "Order Items (${order.items.size})",
                    style = DrovaSurfaceStyle.FLAT
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        order.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.quantity} × ${item.nameAr}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaTextPrimary,
                                        fontSize = 12.sp
                                    )
                                )
                                Text(
                                    text = "${item.unitPriceEgp * item.quantity} ج.م",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DrovaTextPrimary,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "الإجمالي (${order.paymentMethod.titleAr})" else "Total (${order.paymentMethod.titleEn})",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = DrovaDeep,
                                    fontSize = 13.sp
                                )
                            )
                            Text(
                                text = "${order.totalEgp} ج.م",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = DrovaPrimary,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }
            }

            // 7. Order Timeline History
            if (order.timeline.isNotEmpty()) {
                item {
                    DrovaSectionContainer(
                        title = if (isAr) "سجل الأحداث والوقت" else "Order Timeline Events",
                        style = DrovaSurfaceStyle.FLAT
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            order.timeline.forEach { event ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(DrovaPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = event.titleAr,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = DrovaTextPrimary,
                                                fontSize = 12.sp
                                            )
                                        )
                                        if (event.noteAr.isNotBlank()) {
                                            Text(
                                                text = event.noteAr,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = DrovaTextSecondary,
                                                    fontSize = 10.sp
                                                )
                                            )
                                        }
                                    }
                                    Text(
                                        text = event.formattedTime,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = DrovaTextMuted,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8. Real-time Lifecycle Simulation Controller Card (When active)
            if (!order.status.isTerminal) {
                item {
                    DrovaSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lifecycle_simulation_card"),
                        style = DrovaSurfaceStyle.TONAL,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = DrovaPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) "محاكي دورة حياة الطلب الفورية" else "Live Lifecycle Simulator",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DrovaDeep,
                                        fontSize = 13.sp
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (isAr)
                                    "يمكنك تقديم الطلب للمرحلة التالية لمشاهدة تحديث الحالة الفوري وانتقال الكابتن وتحديث الخريطة."
                                else
                                    "Advance the order to the next stage to preview real-time lifecycle transitions.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = DrovaTextSecondary,
                                    fontSize = 11.sp
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            DrovaPrimaryButton(
                                text = if (isAr) "تقديم الطلب للمرحلة التالية ⚡" else "Advance to Next Stage ⚡",
                                onClick = { viewModel.advanceOrderSimulation(order.id) },
                                testTag = "tracking_advance_stage_btn"
                            )
                        }
                    }
                }
            }

            // 9. Cancel Order Option (if early in lifecycle)
            if (order.status.stepIndex <= OrderStatus.PREPARING.stepIndex && !order.status.isTerminal) {
                item {
                    OutlinedButton(
                        onClick = { showCancelDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracking_cancel_order_btn"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DrovaError),
                        border = BorderStroke(1.dp, DrovaError.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = if (isAr) "إلغاء الطلب" else "Cancel Order",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaError
                            )
                        )
                    }
                }
            }
        }
    }

    // Cancellation Confirmation Dialog
    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = {
                Text(
                    text = if (isAr) "تأكيد إلغاء الطلب" else "Confirm Order Cancellation",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = if (isAr) "هل أنت متأكد من رغبتك في إلغاء هذا الطلب؟" else "Are you sure you want to cancel this order?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.cancelOrder(order.id)
                        showCancelDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DrovaError),
                    modifier = Modifier.testTag("confirm_cancel_dialog_btn")
                ) {
                    Text(text = if (isAr) "نعم، إلغاء" else "Yes, Cancel", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(text = if (isAr) "تراجع" else "Back")
                }
            }
        )
    }
}

@Composable
private fun HeroOrderStatusCard(order: Order) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_order_status_card")
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (order.status.isFailure) {
                if (isAr) "الطلب متوقف" else "Order stopped"
            } else {
                order.status.titleAr
            },
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = DrovaFlowColor.Ink
            ),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = order.status.descriptionAr,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.sp,
                color = DrovaFlowColor.Muted,
                lineHeight = 20.sp
            ),
            textAlign = TextAlign.Center
        )
        if (order.estimatedArrivalMin > 0 && !order.status.isTerminal) {
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(100.dp), color = DrovaFlowColor.Track) {
                Text(
                    text = if (isAr) {
                        "وقت الوصول ${drovaCount(order.estimatedArrivalMin)} دقيقة"
                    } else {
                        "ETA ${drovaCount(order.estimatedArrivalMin)} mins"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = DrovaFlowColor.Primary
                    ),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/** The map the approved tracking screen opens on: mint blocks, a teal route and the ETA pill. */
@Composable
private fun FlowMapCard(etaMinutes: Int, isAr: Boolean, active: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFE6EFE1))
            .testTag("tracking_map_card")
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val block = Color(0xFFD8E6D2)
            val street = Color.White
            val streetW = w * 0.035f
            for (i in 0..3) {
                for (j in 0..4) {
                    val left = i * (w / 4f) + streetW
                    val top = j * (h / 5f) + streetW
                    drawRoundRect(
                        color = block,
                        topLeft = Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(w / 4f - streetW * 2, h / 5f - streetW * 2),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                    )
                }
            }
            for (i in 0..4) {
                drawRect(
                    color = street,
                    topLeft = Offset(i * (w / 4f) - streetW / 2, 0f),
                    size = androidx.compose.ui.geometry.Size(streetW, h)
                )
            }
            for (j in 0..5) {
                drawRect(
                    color = street,
                    topLeft = Offset(0f, j * (h / 5f) - streetW / 2),
                    size = androidx.compose.ui.geometry.Size(w, streetW)
                )
            }
            val start = Offset(w * 0.22f, h * 0.78f)
            val mid = Offset(w * 0.52f, h * 0.50f)
            val end = Offset(w * 0.70f, h * 0.34f)
            val route = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(start.x + w * 0.14f, h * 0.66f, mid.x, mid.y)
                quadraticTo(mid.x + w * 0.06f, h * 0.40f, end.x, end.y)
            }
            drawPath(
                path = route,
                color = Color(0xFF1E9078),
                style = Stroke(width = w * 0.014f, cap = StrokeCap.Round)
            )
            drawCircle(Color.White, radius = w * 0.022f, center = start)
            drawCircle(Color(0xFF1E9078), radius = w * 0.013f, center = start)
            drawCircle(Color.White, radius = w * 0.026f, center = mid)
            drawCircle(Color(0xFF1E9078), radius = w * 0.016f, center = mid)
            // destination marker: white ring, teal disc, white centre
            drawCircle(Color.White, radius = w * 0.046f, center = end)
            drawCircle(Color(0xFF1E9078), radius = w * 0.040f, center = end)
            drawCircle(Color.White, radius = w * 0.014f, center = end)
        }
        if (etaMinutes > 0 && active) {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = drovaCount(etaMinutes),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = DrovaFlowColor.Primary
                        )
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isAr) "دقيقة وقت الوصول" else "min to arrive",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DrovaFlowColor.Ink
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun NineStageOrderStepper(currentStatus: OrderStatus) {
    val stages = listOf(
        OrderStatus.CREATED,
        OrderStatus.RESTAURANT_CONFIRMED,
        OrderStatus.PREPARING,
        OrderStatus.READY_FOR_PICKUP,
        OrderStatus.CAPTAIN_ASSIGNED,
        OrderStatus.PICKED_UP,
        OrderStatus.ON_THE_WAY,
        OrderStatus.DELIVERED,
        OrderStatus.COMPLETED
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        stages.forEach { stage ->
            val isPassed = currentStatus.stepIndex > stage.stepIndex
            val isCurrent = currentStatus == stage

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circle Indicator
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isPassed -> DrovaPrimary
                                isCurrent -> DrovaCyanAccent
                                else -> DrovaSurfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPassed) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = "${stage.stepIndex}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) DrovaDeep else DrovaTextMuted,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stage.titleAr,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isCurrent) FontWeight.Black else if (isPassed) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCurrent) DrovaPrimary else if (isPassed) DrovaTextPrimary else DrovaTextMuted,
                            fontSize = 13.sp
                        )
                    )
                    if (isCurrent) {
                        Text(
                            text = stage.descriptionAr,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DrovaTextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                if (isCurrent) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = DrovaTurquoiseLight
                    ) {
                        Text(
                            text = "المرحلة الحالية",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTurquoiseHover,
                                fontSize = 9.sp
                            ),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CaptainInfoCard(
    captainName: String,
    captainPhone: String,
    vehicleType: String = "سكوتر هوندا أبيض",
    rating: Double = 4.9
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    DrovaFlowCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("captain_info_card")
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(DrovaFlowColor.Track),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.avatar_captain),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = captainName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DrovaFlowColor.Ink
                    ),
                    maxLines = 1
                )
                Text(
                    text = if (isAr) {
                        "كابتن دروفا ★ ${drovaDigits(String.format(java.util.Locale.US, "%.1f", rating))}"
                    } else {
                        "Drova captain ★ ${String.format(java.util.Locale.US, "%.1f", rating)}"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = DrovaFlowColor.Muted
                    )
                )
                Text(
                    text = vehicleType,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = DrovaFlowColor.Muted
                    ),
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(DrovaFlowColor.Primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = if (isAr) "اتصال بالكابتن" else "Call the captain",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
