package com.example.presentation.customer.orders

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemDivider
import com.example.core.designsystem.GemIconCircle
import com.example.core.designsystem.GemOutlineButton
import com.example.core.designsystem.GemScreen
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemTopBar
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaItemNoun
import com.example.core.designsystem.drovaLocalizeDigits
import com.example.core.designsystem.drovaRatingLabel
import com.example.core.designsystem.hasRating
import com.example.core.designsystem.drovaOrderNumber
import com.example.core.designsystem.drovaPrice0
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.map.DrovaMapView
import org.maplibre.android.geometry.LatLng

/**
 * Order tracking on the approved design: the live status card with its four-step promise,
 * the map card, the captain card with call and message, the order strip and the cancel
 * action. The map is MapLibre where the app runs it, and the drawn stand-in where the
 * screenshot harness has no map SDK.
 */
@Composable
fun OrderTrackingScreen(
    order: Order,
    viewModel: CustomerViewModel,
    modifier: Modifier = Modifier,
    mapEnabled: Boolean = true
) {
    var showCancelDialog by remember { mutableStateOf(false) }
    val cancelMessage by viewModel.cancelMessage.collectAsState()
    val context = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(cancelMessage) {
        val message = cancelMessage ?: return@LaunchedEffect
        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
        viewModel.clearCancelMessage()
    }

    GemScreen(
        modifier = modifier.testTag("order_tracking_screen"),
        topBar = { GemTopBar(title = "تتبع الطلب", onBack = { viewModel.navigateBack() }) }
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
            item { StatusCard(order) }

            if (order.status == OrderStatus.CANCELLED && !order.cancellationReason.isNullOrBlank()) {
                item {
                    NoticeCard(
                        title = "سبب إلغاء الطلب",
                        body = order.cancellationReason!!,
                        color = GemColor.Danger,
                        testTag = "cancellation_reason_banner"
                    )
                }
            }
            if (order.status == OrderStatus.REJECTED && !order.rejectionReason.isNullOrBlank()) {
                item {
                    NoticeCard(
                        title = "سبب رفض المطعم",
                        body = order.rejectionReason!!,
                        color = GemColor.Amber,
                        testTag = "rejection_reason_banner"
                    )
                }
            }

            item {
                GemCard(padding = PaddingValues(8.dp)) {
                    if (mapEnabled) {
                        val restaurant = order.restaurantCoordinates?.let { LatLng(it.latitude, it.longitude) }
                        val captain = order.captainCoordinates?.let { LatLng(it.latitude, it.longitude) }
                        val destination = order.deliveryCoordinates?.let { LatLng(it.latitude, it.longitude) }
                        val route = listOfNotNull(restaurant, captain, destination).distinct()
                        DrovaMapView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("tracking_map"),
                            center = captain ?: restaurant ?: destination ?: LatLng(29.9695, 30.9443),
                            zoom = 14.0,
                            destination = destination,
                            route = route
                        )
                    } else {
                        SketchMap(
                            Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
            }

            if (order.captainName != null) {
                item {
                    GemCard(padding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GemIconCircle(
                                icon = Icons.Filled.Phone,
                                contentDescription = "اتصل بالكابتن",
                                size = 44.dp,
                                background = GemColor.Teal,
                                onClick = {
                                    val phone = order.captainPhone ?: return@GemIconCircle
                                    context.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_DIAL,
                                            android.net.Uri.parse("tel:$phone")
                                        )
                                    )
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("اتصل بالكابتن", style = GemType.cardTitle)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = (order.captainName ?: "") + if (hasRating(order.captainRating)) {
                                        " · " + drovaRatingLabel(order.captainRating) + " نجمة"
                                    } else "",
                                    style = GemType.small.copy(fontSize = 12.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(50))
                                    .border(1.dp, GemColor.Border, RoundedCornerShape(50))
                                    .clickable {
                                        val phone = order.captainPhone ?: return@clickable
                                        context.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse("sms:$phone")
                                            )
                                        )
                                    }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Chat,
                                    contentDescription = null,
                                    tint = GemColor.Text,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text("رسالة", style = GemType.chip.copy(color = GemColor.Text, fontSize = 12.sp))
                            }
                        }
                    }
                }
            }

            item {
                GemCard(padding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "الطلب " + drovaOrderNumber(order.orderNumber),
                                style = GemType.cardTitle
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = drovaCount(order.items.size) + " " + drovaItemNoun(order.items.size) +
                                    " · " + order.restaurantNameAr,
                                style = GemType.small.copy(fontSize = 12.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "الإجمالي " + drovaPrice0(order.totalEgp),
                                style = GemType.price.copy(color = GemColor.Lime)
                            )
                        }
                    }
                }
            }

            if (order.status.isTerminal && !order.status.isFailure) {
                item { RatingCard(order, viewModel) }
            }

            if (!order.status.isTerminal && !order.status.isFailure) {
                item {
                    GemOutlineButton(
                        text = "إلغاء الطلب",
                        contentColor = GemColor.Text,
                        borderColor = GemColor.Border,
                        modifier = Modifier.testTag("cancel_order_btn"),
                        onClick = { showCancelDialog = true }
                    )
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = GemColor.Card,
            title = { Text("تلغي الطلب؟", style = GemType.cardTitle) },
            text = { Text("الطلب هيتلغي ومش هيتحضّر.", style = GemType.small) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelOrder(order.id)
                        showCancelDialog = false
                    },
                    modifier = Modifier.testTag("confirm_cancel_order")
                ) {
                    Text("إلغاء الطلب", style = GemType.bodyStrong.copy(color = GemColor.Danger))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("رجوع", style = GemType.bodyStrong.copy(color = GemColor.Muted))
                }
            }
        )
    }
}

/** The promise card: what is happening now, when it arrives, and the four steps. */
@Composable
private fun StatusCard(order: Order) {
    // How many of the four drawn steps are behind the order, and which one it is on now.
    val (doneCount, currentIndex) = stepperProgress(order.status)
    val labels = listOf("تم التأكيد", "في المطبخ", "مع الكابتن", "وصل")
    GemCard(padding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (order.status.isFailure) order.status.badgeLabelAr
                        else "طلبك " + order.status.badgeLabelAr,
                        style = GemType.cardTitle
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.DeliveryDining,
                        contentDescription = null,
                        tint = GemColor.Lime,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (order.status.isTerminal) {
                        order.status.descriptionAr
                    } else {
                        "هيوصل خلال " + drovaCount(order.estimatedArrivalMin) + " دقيقة"
                    },
                    style = GemType.small.copy(fontSize = 12.sp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            labels.forEachIndexed { index, label ->
                val done = index < doneCount
                val current = index == currentIndex && !done
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(
                                    if (index == 0) androidx.compose.ui.graphics.Color.Transparent
                                    else if (index <= doneCount) GemColor.Lime else GemColor.Border
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(if (current) 16.dp else 10.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        done -> GemColor.Lime
                                        current -> GemColor.Card
                                        else -> GemColor.Border
                                    }
                                )
                                .then(
                                    if (current) Modifier.border(2.dp, GemColor.Lime, CircleShape)
                                    else Modifier
                                )
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(
                                    if (index == labels.lastIndex) androidx.compose.ui.graphics.Color.Transparent
                                    else if (index < doneCount) GemColor.Lime else GemColor.Border
                                )
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = label,
                        style = GemType.small.copy(
                            fontSize = 11.sp,
                            color = when {
                                done -> GemColor.Text
                                current -> GemColor.Lime
                                else -> GemColor.Muted
                            }
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun NoticeCard(title: String, body: String, color: androidx.compose.ui.graphics.Color, testTag: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GemColor.Card)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag(testTag)
    ) {
        Column {
            Text(title, style = GemType.bodyStrong.copy(color = color, fontSize = 13.sp))
            Spacer(Modifier.height(2.dp))
            Text(body, style = GemType.small.copy(fontSize = 12.sp))
        }
    }
}

/**
 * The map card wherever the MapLibre view cannot draw (the screenshot harness): real
 * OpenStreetMap raster tiles of the delivery area, darkened to the app palette, with the
 * route and its two ends drawn over them. Tiles © OpenStreetMap contributors, ODbL.
 */
@Composable
private fun SketchMap(modifier: Modifier = Modifier) {
    Box(modifier) {
        Image(
            painter = painterResource(id = R.drawable.tracking_map_osm),
            contentDescription = "خريطة مسار التوصيل",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.12f, h * 0.72f)
                lineTo(w * 0.34f, h * 0.60f)
                lineTo(w * 0.52f, h * 0.66f)
                lineTo(w * 0.78f, h * 0.42f)
            }
            drawPath(path, GemColor.Route, style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawCircle(GemColor.Lime, radius = 11f, center = Offset(w * 0.12f, h * 0.72f))
            drawCircle(GemColor.Lime, radius = 6f, center = Offset(w * 0.78f, h * 0.42f))
        }
        Text(
            text = "© OpenStreetMap",
            style = GemType.small.copy(fontSize = 8.sp, color = GemColor.Muted.copy(alpha = 0.8f)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 4.dp)
        )
    }
}

/**
 * Where the order sits on the four drawn steps: how many are done, and which one it is on.
 * Every order gets its own state, so the bar never claims a step the order has not reached.
 */
internal fun stepperProgress(status: OrderStatus): Pair<Int, Int> = when (status) {
    OrderStatus.CANCELLED, OrderStatus.REJECTED -> 0 to -1
    OrderStatus.CREATED -> 0 to 0
    OrderStatus.RESTAURANT_CONFIRMED -> 1 to 1
    OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP -> 1 to 1
    OrderStatus.CAPTAIN_ASSIGNED, OrderStatus.PICKED_UP, OrderStatus.ON_THE_WAY -> 2 to 2
    OrderStatus.DELIVERED, OrderStatus.COMPLETED -> 4 to 3
}

/** After delivery: the two star ratings the order already collected. */
@Composable
private fun RatingCard(order: Order, viewModel: CustomerViewModel) {
    var restaurantStars by remember { mutableIntStateOf(0) }
    var captainStars by remember { mutableIntStateOf(0) }
    var submitted by remember { mutableStateOf(false) }

    GemCard {
        Text("قيّم الطلب", style = GemType.cardTitle)
        Spacer(Modifier.height(10.dp))
        StarRow("المطعم", restaurantStars) { restaurantStars = it }
        Spacer(Modifier.height(6.dp))
        StarRow("الكابتن", captainStars) { captainStars = it }
        if (submitted) {
            Spacer(Modifier.height(8.dp))
            Text("شكراً، تم حفظ تقييمك", style = GemType.small.copy(color = GemColor.Lime))
        } else if (restaurantStars > 0 && captainStars > 0) {
            Spacer(Modifier.height(10.dp))
            GemOutlineButton(
                text = "إرسال التقييم",
                contentColor = GemColor.Lime,
                borderColor = GemColor.Lime,
                onClick = {
                    viewModel.submitOrderRating(order.id, restaurantStars, captainStars, "")
                    submitted = true
                }
            )
        }
    }
}

@Composable
private fun StarRow(label: String, stars: Int, onStars: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = GemType.small.copy(fontSize = 12.sp), modifier = Modifier.width(56.dp))
        (1..5).forEach { star ->
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = if (star <= stars) GemColor.Lime else GemColor.Border,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { onStars(star) }
            )
        }
    }
}
