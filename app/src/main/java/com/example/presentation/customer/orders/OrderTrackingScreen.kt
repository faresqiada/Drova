package com.example.presentation.customer.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.presentation.map.DrovaMapView
import org.maplibre.android.geometry.LatLng
import com.example.ui.theme.*

@Composable
fun OrderTrackingScreen(
    order: Order,
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier,
    /** The screenshot harness cannot render MapLibre; it asks for the neutral stand-in instead. */
    mapEnabled: Boolean = true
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
                subtitle = order.restaurantNameAr,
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
            // 1. The live map: MapLibre on OpenFreeMap, restaurant to captain to customer.
            item {
                if (mapEnabled) {
                    val restaurant = order.restaurantCoordinates?.let { LatLng(it.latitude, it.longitude) }
                    val captain = order.captainCoordinates?.let { LatLng(it.latitude, it.longitude) }
                    val destination = order.deliveryCoordinates?.let { LatLng(it.latitude, it.longitude) }
                    val route = listOfNotNull(restaurant, captain, destination).distinct()
                    DrovaMapView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .testTag("tracking_map"),
                        center = captain ?: restaurant ?: destination ?: LatLng(29.9695, 30.9443),
                        zoom = 14.0,
                        destination = destination,
                        route = route
                    )
                } else {
                    // No map SDK here, so draw one: streets, blocks, two pins and the
                    // route. An empty box with a caption reads as a broken map.
                    DrovaSketchMap(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }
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
                        title = if (isAr) "مراحل تنفيذ الطلب (${drovaCount(9)} مراحل)" else "Order Lifecycle (9 Stages)",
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
                        captainName = order.captainName.orEmpty().ifBlank { if (isAr) "كابتن DROVA" else "DROVA captain" },
                        captainPhone = order.captainPhone.orEmpty(),
                        vehicleType = order.captainVehicleType.orEmpty(),
                        rating = order.captainRating
                    )
                }
            }

            // 3b. Rating the restaurant and the captain, once the order is delivered
            if (order.status == OrderStatus.DELIVERED || order.status == OrderStatus.COMPLETED) {
                item {
                    OrderRatingCard(
                        order = order,
                        onSubmit = { restaurantStars, captainStars, note ->
                            viewModel.submitOrderRating(
                                orderId = order.id,
                                restaurantStars = restaurantStars,
                                captainStars = captainStars,
                                note = note
                            )
                        }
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
                                    text = drovaLocalizeDigits(order.restaurantAddressAr),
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
                                    text = drovaLocalizeDigits(order.deliveryAddressAr),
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
                    title = if (isAr) "الوجبات المطلوبة (${drovaCount(order.items.size)})" else "Order Items (${order.items.size})",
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
                                    text = "${drovaCount(item.quantity)} × ${item.nameAr}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaTextPrimary,
                                        fontSize = 12.sp
                                    )
                                )
                                Text(
                                    text = drovaPrice(item.unitPriceEgp * item.quantity),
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
                                text = drovaPrice(order.totalEgp),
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
                        "وقت الوصول ${drovaDeliveryWindow(order.estimatedArrivalMin)}"
                    } else {
                        "ETA ${drovaDeliveryWindowEn(order.estimatedArrivalMin)}"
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
                            text = drovaCount(stage.stepIndex),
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
    vehicleType: String = "",
    rating: Double = 4.9
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val context = androidx.compose.ui.platform.LocalContext.current
    val dialNumber = captainPhone.filter { it.isDigit() || it == '+' }
    val whatsappNumber = captainPhone.filter { it.isDigit() }

    DrovaFlowCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("captain_info_card")
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                            "كابتن دروفا \u2605 ${drovaDigits(String.format(java.util.Locale.US, "%.1f", rating))}"
                        } else {
                            "Drova captain \u2605 ${String.format(java.util.Locale.US, "%.1f", rating)}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = DrovaFlowColor.Muted
                        )
                    )
                    if (vehicleType.isNotBlank()) {
                        Text(
                            text = vehicleType,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.sp,
                                color = DrovaFlowColor.Muted
                            ),
                            maxLines = 1
                        )
                    }
                    if (captainPhone.isNotBlank()) {
                        Text(
                            text = drovaDigits(captainPhone),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DrovaFlowColor.Ink
                            ),
                            modifier = Modifier.testTag("captain_phone_text")
                        )
                    }
                }
            }

            if (captainPhone.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_DIAL,
                                        android.net.Uri.parse("tel:$dialNumber")
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("captain_call_button"),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "اتصال" else "Call")
                    }
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse("https://wa.me/$whatsappNumber")
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("captain_whatsapp_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = DrovaSuccess),
                        contentPadding = PaddingValues(vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isAr) "واتساب" else "WhatsApp")
                    }
                }
            }
        }
    }
}


/** A pin: round head with a pointed foot, drawn in one colour. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.sketchPin(
    center: Offset,
    color: Color
) {
    val r = 13f
    val path = Path().apply {
        moveTo(center.x, center.y + r * 1.9f)
        cubicTo(center.x - r, center.y + r * 0.45f, center.x - r, center.y - r, center.x, center.y - r)
        cubicTo(center.x + r, center.y - r, center.x + r, center.y + r * 0.45f, center.x, center.y + r * 1.9f)
        close()
    }
    drawPath(path, color)
    drawCircle(Color.White, radius = r * 0.36f, center = Offset(center.x, center.y - r * 0.3f))
}

/**
 * The drawn map for the preview and for devices without the map SDK: simplified
 * blocks on the design's mint, a restaurant pin, a customer pin and the route
 * between them. It is a picture of a map, not a claim about the real streets.
 */
@Composable
private fun DrovaSketchMap(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(DrovaFlowColor.Track)
            .testTag("tracking_map_sketch")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            var y = h * 0.05f
            var row = 0
            while (y < h) {
                val bh = if (row % 2 == 0) h * 0.15f else h * 0.10f
                var x = w * 0.03f
                var col = 0
                while (x < w) {
                    val bw = if (col % 3 == 0) w * 0.21f else w * 0.14f
                    drawRoundRect(
                        color = DrovaFlowColor.Card,
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(bw, bh),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                    )
                    x += bw + w * 0.055f
                    col++
                }
                y += bh + h * 0.075f
                row++
            }
            val restaurant = Offset(w * 0.76f, h * 0.70f)
            val customer = Offset(w * 0.24f, h * 0.28f)
            val route = Path().apply {
                moveTo(restaurant.x, restaurant.y)
                cubicTo(w * 0.60f, h * 0.64f, w * 0.40f, h * 0.36f, customer.x, customer.y)
            }
            drawPath(
                route,
                color = DrovaFlowColor.Primary,
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
            sketchPin(restaurant, DrovaFlowColor.Ink)
            sketchPin(customer, DrovaFlowColor.Primary)
        }
    }
}

@Composable
private fun OrderRatingCard(
    order: Order,
    onSubmit: (restaurantStars: Int, captainStars: Int, note: String) -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    var restaurantStars by remember(order.id) { mutableIntStateOf(order.restaurantStars ?: 0) }
    var captainStars by remember(order.id) { mutableIntStateOf(order.captainStars ?: 0) }
    var note by remember(order.id) { mutableStateOf(order.ratingNote.orEmpty()) }
    var saved by remember(order.id) { mutableStateOf(order.restaurantStars != null) }
    val alreadyRated = order.restaurantStars != null && order.captainStars != null

    DrovaFlowCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("order_rating_card")
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isAr) "قيّم المطعم والكابتن" else "Rate the restaurant and the captain",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaFlowColor.Ink
                )
            )

            if (saved || alreadyRated) {
                Text(
                    text = if (isAr) "شكرًا لتقييمك — اتسجل على الطلب." else "Thanks, your rating is saved on this order.",
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaFlowColor.Muted),
                    modifier = Modifier.testTag("order_rating_saved")
                )
                Text(
                    text = if (isAr) {
                        "المطعم ${drovaCount(order.restaurantStars ?: restaurantStars)}/${drovaCount(5)} · الكابتن ${drovaCount(order.captainStars ?: captainStars)}/${drovaCount(5)}"
                    } else {
                        "Restaurant ${order.restaurantStars ?: restaurantStars}/5 · Captain ${order.captainStars ?: captainStars}/5"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaFlowColor.Muted)
                )
                if (!order.ratingNote.isNullOrBlank()) {
                    Text(
                        text = order.ratingNote.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(color = DrovaFlowColor.Muted)
                    )
                }
                return@Column
            }

            RatingRow(
                label = if (isAr) "المطعم" else "Restaurant",
                stars = restaurantStars,
                testTagPrefix = "restaurant_star",
                onSelect = { restaurantStars = it }
            )
            RatingRow(
                label = if (isAr) "الكابتن" else "Captain",
                stars = captainStars,
                testTagPrefix = "captain_star",
                onSelect = { captainStars = it }
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(if (isAr) "ملاحظات (اختياري)" else "Notes (optional)") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_rating_note")
            )

            Button(
                onClick = {
                    saved = true
                    onSubmit(restaurantStars, captainStars, note)
                },
                enabled = restaurantStars > 0 && captainStars > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("order_rating_submit")
            ) {
                Text(if (isAr) "حفظ التقييم" else "Save rating")
            }
        }
    }
}

@Composable
private fun RatingRow(
    label: String,
    stars: Int,
    testTagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = DrovaFlowColor.Ink,
            modifier = Modifier.width(70.dp)
        )
        (1..5).forEach { value ->
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "$value",
                tint = if (value <= stars) DrovaWarning else Color.LightGray,
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(26.dp)
                    .clickable { onSelect(value) }
                    .testTag("${testTagPrefix}_$value")
            )
        }
    }
}
