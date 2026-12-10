package com.example.presentation.captain.trip

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.DrovaPrimaryButton
import com.example.core.designsystem.drovaLocalizeDigits
import com.example.core.designsystem.drovaPrice
import com.example.domain.model.CancellationRequestStatus
import com.example.domain.model.CaptainCancellationRequest
import com.example.domain.model.CaptainTripStage
import com.example.domain.model.DeliveryTask
import com.example.presentation.captain.PickupProofUiState
import com.example.ui.theme.DrovaBorder
import com.example.ui.theme.DrovaCharcoal
import com.example.ui.theme.DrovaError
import com.example.ui.theme.DrovaSurface
import com.example.ui.theme.DrovaTextPrimary
import com.example.ui.theme.DrovaTextSecondary
import com.example.ui.theme.DrovaTurquoise
import com.example.ui.theme.DrovaTurquoiseHover
import com.example.ui.theme.DrovaTurquoiseLight
import java.io.File

/**
 * The one card that walks the trip with the captain, step by step, exactly as the owner set it on
 * 10 Dec 2026:
 *
 * 1. the offer: the restaurant, the delivery point, the order value;
 * 2. after he accepts: the restaurant's location and phone, and a field to head to the restaurant;
 * 3. within twenty metres of the restaurant the field turns into «وصلت المطعم», and the card shows
 *    the invoice photo and the customer's data with his location and his number;
 * 4. the field then reads «استلمت الطلب»;
 * 5. after that: a small icon for the customer's location, his phone number, and the delivery proof
 *    photo;
 * 6. the last field reads «سلمت الطلب».
 *
 * The same card is drawn wherever the captain is looking, so the trip cannot disagree with itself.
 */
@Composable
fun CaptainTripCard(
    task: DeliveryTask,
    stage: CaptainTripStage,
    isAr: Boolean,
    invoicePhoto: File?,
    deliveryProofPhoto: File?,
    pickupState: PickupProofUiState,
    cancellationRequest: CaptainCancellationRequest?,
    /** How far he still is from the restaurant, in metres, when the app knows it. */
    distanceToRestaurantMeters: Double? = null,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onNavigateToRestaurant: () -> Unit,
    onCallRestaurant: () -> Unit,
    onCallCustomer: () -> Unit,
    onOpenCustomerLocation: () -> Unit,
    onArrive: () -> Unit,
    onTakeInvoicePhoto: () -> Unit,
    onPickup: () -> Unit,
    onTakeDeliveryPhoto: () -> Unit,
    onDeliver: () -> Unit,
    onRequestCancellation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCancelDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("captain_trip_card_${task.orderId}"),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.5.dp, if (stage == CaptainTripStage.OFFER) DrovaBorder else DrovaTurquoise)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .heightIn(max = 396.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Everything above the step field scrolls inside the card when it does not fit, so the
            // field itself is always on screen and tappable on a normal phone. The bottom edge fades
            // while there is more below, so the cut reads as "scroll for more", not as broken text.
            val contentScroll = rememberScrollState()
            Box(modifier = Modifier.weight(1f, fill = false)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(contentScroll),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (stage) {
                    CaptainTripStage.OFFER -> OfferSummary(task, isAr)
                    CaptainTripStage.HEADING_TO_RESTAURANT ->
                        RestaurantHeader(
                            task, isAr, onNavigateToRestaurant, onCallRestaurant,
                            distanceMeters = distanceToRestaurantMeters
                        )
                    // He is standing in the restaurant, so the shop needs one line and no more:
                    // the invoice photo and the customer's name, phone and location are what he
                    // needs in his hand at this moment.
                    CaptainTripStage.AT_RESTAURANT, CaptainTripStage.ARRIVAL_CONFIRMED -> {
                        RestaurantLine(task, isAr, distanceToRestaurantMeters)
                        InvoicePhotoSection(task, isAr, invoicePhoto, pickupState, onTakeInvoicePhoto)
                        CustomerDataSection(task, isAr)
                    }
                    CaptainTripStage.ORDER_IN_HAND -> CustomerHandoverSection(
                        task = task,
                        isAr = isAr,
                        deliveryProofPhoto = deliveryProofPhoto,
                        onCallCustomer = onCallCustomer,
                        onOpenCustomerLocation = onOpenCustomerLocation,
                        onTakeDeliveryPhoto = onTakeDeliveryPhoto
                    )
                    CaptainTripStage.DELIVERED -> DeliveredLine(task, isAr)
                }
            }
            if (contentScroll.canScrollForward) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.55f to DrovaSurface.copy(alpha = 0.75f),
                                1f to DrovaSurface
                            )
                        )
                )
            }
            }

            when (stage) {
                CaptainTripStage.OFFER -> OfferActions(task, isAr, onAccept, onDecline)
                CaptainTripStage.HEADING_TO_RESTAURANT -> FieldButton(
                    text = if (isAr) "التوجه للمطعم" else "Head to the restaurant",
                    icon = Icons.Default.Navigation,
                    tag = "captain_field_navigate_${task.orderId}",
                    onClick = onNavigateToRestaurant
                )
                CaptainTripStage.AT_RESTAURANT -> FieldButton(
                    text = if (isAr) "وصلت المطعم" else "I am at the restaurant",
                    icon = Icons.Default.LocationOn,
                    tag = "captain_field_arrived_${task.orderId}",
                    onClick = onArrive
                )
                CaptainTripStage.ARRIVAL_CONFIRMED -> FieldButton(
                    text = if (isAr) "استلمت الطلب" else "I have the order",
                    icon = Icons.Default.Check,
                    tag = "captain_field_pickup_${task.orderId}",
                    onClick = onPickup
                )
                CaptainTripStage.ORDER_IN_HAND -> FieldButton(
                    text = if (isAr) "سلمت الطلب" else "Order delivered",
                    icon = Icons.Default.Check,
                    tag = "captain_field_delivered_${task.orderId}",
                    onClick = onDeliver
                )
                CaptainTripStage.DELIVERED -> Unit
            }

            if (stage != CaptainTripStage.OFFER && stage != CaptainTripStage.DELIVERED) {
                CancellationFooter(
                    isAr = isAr,
                    request = cancellationRequest,
                    onAskToCancel = { showCancelDialog = true }
                )
            }
        }
    }

    if (showCancelDialog) {
        CancellationRequestDialog(
            isAr = isAr,
            orderNumber = task.orderNumber,
            onDismiss = { showCancelDialog = false },
            onConfirm = { reason ->
                showCancelDialog = false
                onRequestCancellation(reason)
            }
        )
    }
}

@Composable
private fun DeliveredLine(task: DeliveryTask, isAr: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = DrovaTurquoiseHover,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = if (isAr) "تم تسليم الطلب ${task.orderNumber}" else "Order ${task.orderNumber} delivered",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DrovaTextPrimary
            )
        )
    }
}

@Composable
private fun OfferSummary(task: DeliveryTask, isAr: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = task.restaurantNameAr,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                color = DrovaTextPrimary,
                fontSize = 17.sp
            ),
            modifier = Modifier.testTag("captain_offer_restaurant_${task.orderId}")
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = DrovaTurquoise,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isAr) "نقطة التسليم: ${drovaLocalizeDigits(task.customerAddressAr)}"
                else "Drop-off: ${drovaLocalizeDigits(task.customerAddressAr)}",
                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary),
                modifier = Modifier.testTag("captain_offer_dropoff_${task.orderId}")
            )
        }
        Text(
            text = if (isAr) "قيمة الأوردر: ${drovaPrice(task.orderTotalEgp)}"
            else "Order value: ${drovaPrice(task.orderTotalEgp)}",
            style = MaterialTheme.typography.bodySmall.copy(
                color = DrovaTextPrimary,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.testTag("captain_offer_value_${task.orderId}")
        )

    }
}

@Composable
private fun OfferActions(
    task: DeliveryTask,
    isAr: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("btn_reject_${task.orderId}"),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Text(
                    text = if (isAr) "رفض" else "Decline",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = DrovaTextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Surface(
                modifier = Modifier
                    .weight(2f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAccept)
                    .testTag("btn_accept_${task.orderId}"),
                shape = RoundedCornerShape(10.dp),
                color = DrovaTurquoise
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isAr) "قبول الطلب" else "Accept order",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            }
        }
}

/**
 * The restaurant once he is inside it: one line with its name, so the invoice and the customer's
 * details are on screen without scrolling at the moment he needs them.
 */
@Composable
private fun RestaurantLine(task: DeliveryTask, isAr: Boolean, distanceMeters: Double?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Storefront,
            contentDescription = null,
            tint = DrovaCharcoal,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = task.restaurantNameAr,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = DrovaTextPrimary
            ),
            modifier = Modifier.testTag("captain_restaurant_line_${task.orderId}")
        )
        if (distanceMeters != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isAr) "· ${drovaLocalizeDigits(distanceMeters.toInt().toString())} م"
                else "· ${distanceMeters.toInt()} m",
                style = MaterialTheme.typography.labelMedium.copy(color = DrovaTextSecondary),
                modifier = Modifier.testTag("captain_distance_to_restaurant_${task.orderId}")
            )
        }
    }
}

@Composable
private fun RestaurantHeader(
    task: DeliveryTask,
    isAr: Boolean,
    onNavigateToRestaurant: () -> Unit,
    onCallRestaurant: () -> Unit,
    distanceMeters: Double? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Storefront,
                contentDescription = null,
                tint = DrovaCharcoal,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = task.restaurantNameAr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = DrovaTextPrimary,
                    fontSize = 16.sp
                )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onNavigateToRestaurant)
                .testTag("captain_restaurant_location_${task.orderId}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = DrovaTurquoise,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isAr) "لوكيشن المطعم: ${drovaLocalizeDigits(task.restaurantAddressAr)}"
                else "Restaurant: ${drovaLocalizeDigits(task.restaurantAddressAr)}",
                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onCallRestaurant)
                .testTag("captain_restaurant_phone_${task.orderId}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Phone,
                contentDescription = null,
                tint = DrovaTurquoise,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isAr) "رقم المطعم: ${drovaLocalizeDigits(task.restaurantPhone)}"
                else "Restaurant phone: ${drovaLocalizeDigits(task.restaurantPhone)}",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = DrovaTurquoiseHover,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        if (distanceMeters != null) {
            // His own distance to the restaurant, so the field turning into «وصلت المطعم» at
            // twenty metres is something he (and the office) can see, not guess.
            Text(
                text = if (isAr) "المسافة للمطعم: ${drovaLocalizeDigits(distanceMeters.toInt().toString())} م"
                else "Distance to the restaurant: ${distanceMeters.toInt()} m",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = DrovaTextSecondary,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.testTag("captain_distance_to_restaurant_${task.orderId}")
            )
        }
    }
}

/** The invoice photo the captain takes at the restaurant, shown before he confirms the pickup. */
@Composable
private fun InvoicePhotoSection(
    task: DeliveryTask,
    isAr: Boolean,
    invoicePhoto: File?,
    pickupState: PickupProofUiState,
    onTakeInvoicePhoto: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
        Text(
            text = if (isAr) "صورة الفاتورة" else "Invoice photo",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = DrovaTextPrimary
            )
        )
        val bitmap = rememberPhoto(invoicePhoto)
        if (bitmap != null) {
            // The photo itself is the retake button: at this stage the customer's name, phone and
            // location matter more than a second button, and they have to be on screen with it.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onTakeInvoicePhoto)
                    .testTag("captain_invoice_retake_${task.orderId}")
            ) {
                Image(
                    bitmap = bitmap,
                    contentDescription = if (isAr) "صورة الفاتورة — اضغط لتصويرها تاني"
                    else "Invoice photo — tap to take it again",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .testTag("captain_invoice_photo_${task.orderId}")
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(26.dp),
                    shape = CircleShape,
                    color = DrovaSurface.copy(alpha = 0.9f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = DrovaTurquoiseHover,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onTakeInvoicePhoto)
                    .testTag("captain_invoice_capture_${task.orderId}"),
                shape = RoundedCornerShape(10.dp),
                color = DrovaTurquoiseLight
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = DrovaTurquoiseHover
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isAr) "صوّر الفاتورة" else "Photograph the invoice",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaTurquoiseHover
                        )
                    )
                }
            }
        }
        when (pickupState) {
            is PickupProofUiState.Failure -> Text(
                text = pickupState.messageAr,
                style = MaterialTheme.typography.bodySmall.copy(color = DrovaError)
            )
            PickupProofUiState.Validating -> Text(
                text = if (isAr) "بأتحقق من صورة الفاتورة…" else "Checking the invoice photo…",
                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
            )
            else -> Unit
        }
    }
}

/** The customer's data, shown once the captain is at the restaurant. */
@Composable
private fun CustomerDataSection(task: DeliveryTask, isAr: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
        Text(
            text = if (isAr) "بيانات العميل" else "Customer",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = DrovaTextPrimary
            )
        )
        Text(
            text = drovaLocalizeDigits(task.customerName),
            style = MaterialTheme.typography.bodySmall.copy(
                color = DrovaTextPrimary,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.testTag("captain_customer_name_${task.orderId}")
        )
        Text(
            text = if (isAr) "الرقم: ${drovaLocalizeDigits(task.customerPhone)}"
            else "Phone: ${drovaLocalizeDigits(task.customerPhone)}",
            style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary),
            modifier = Modifier.testTag("captain_customer_phone_${task.orderId}")
        )
        Text(
            text = if (isAr) "اللوكيشن: ${drovaLocalizeDigits(task.customerAddressAr)}"
            else "Location: ${drovaLocalizeDigits(task.customerAddressAr)}",
            style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary),
            modifier = Modifier.testTag("captain_customer_location_${task.orderId}")
        )
    }
}

/** The order is in his hand: the customer's location and number, and the delivery proof photo. */
@Composable
private fun CustomerHandoverSection(
    task: DeliveryTask,
    isAr: Boolean,
    deliveryProofPhoto: File?,
    onCallCustomer: () -> Unit,
    onOpenCustomerLocation: () -> Unit,
    onTakeDeliveryPhoto: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenCustomerLocation)
                    .testTag("captain_customer_location_icon_${task.orderId}"),
                shape = CircleShape,
                color = DrovaTurquoiseLight
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = if (isAr) "لوكيشن العميل" else "Customer location",
                        tint = DrovaTurquoiseHover,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (isAr) "لوكيشن العميل" else "Customer location",
                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
            )
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onCallCustomer)
                    .testTag("captain_customer_phone_link_${task.orderId}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = DrovaTurquoiseHover,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = drovaLocalizeDigits(task.customerPhone),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DrovaTurquoiseHover,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
        Text(
            text = if (isAr) "صورة إثبات التسليم" else "Delivery proof photo",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = DrovaTextPrimary
            )
        )
        val bitmap = rememberPhoto(deliveryProofPhoto)
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = if (isAr) "صورة إثبات التسليم" else "Delivery proof photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .testTag("captain_delivery_photo_${task.orderId}")
            )
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onTakeDeliveryPhoto)
                    .testTag("captain_delivery_capture_${task.orderId}"),
                shape = RoundedCornerShape(10.dp),
                color = DrovaTurquoiseLight
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = DrovaTurquoiseHover
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isAr) "صوّر إثبات التسليم" else "Photograph the delivery proof",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaTurquoiseHover
                        )
                    )
                }
            }
        }
    }
}

/** The step field: the one thing the captain presses at each step of the card. */
@Composable
private fun FieldButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    DrovaPrimaryButton(
        text = text,
        onClick = onClick,
        leadingIcon = icon,
        testTag = tag
    )
}

@Composable
private fun CancellationFooter(
    isAr: Boolean,
    request: CaptainCancellationRequest?,
    onAskToCancel: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (request != null) {
            Text(
                text = when (request.status) {
                    CancellationRequestStatus.RELEASED ->
                        if (isAr) "تم رفع طلب الإلغاء والطلب رجع للمتاح" else "Cancellation sent; the order is available again"
                    CancellationRequestStatus.CANCELLED ->
                        if (isAr) "تم إلغاء الطلب" else "The order was cancelled"
                    CancellationRequestStatus.REJECTED ->
                        if (isAr) "الإدارة رفضت طلب الإلغاء" else "Management declined the cancellation"
                    else ->
                        if (isAr) "طلب الإلغاء مرفوع — في انتظار الإدارة" else "Cancellation request sent — waiting for management"
                },
                style = MaterialTheme.typography.bodySmall.copy(
                    color = DrovaTextSecondary,
                    fontSize = 12.sp
                ),
                modifier = Modifier.testTag("captain_cancellation_state")
            )
        }
        if (request?.status != CancellationRequestStatus.PENDING) {
        TextButton(
            onClick = onAskToCancel,
            modifier = Modifier.testTag("captain_request_cancellation")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = null,
                tint = DrovaError,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isAr) "طلب إلغاء" else "Request cancellation",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = DrovaError,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        }
    }
}

@Composable
private fun CancellationRequestDialog(
    isAr: Boolean,
    orderNumber: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAr) "طلب إلغاء الطلب $orderNumber" else "Cancel order $orderNumber") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isAr) "اكتب المشكلة عشان الإدارة تراجع الطلب."
                    else "Write what the problem is so management can review the order.",
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("captain_cancellation_reason"),
                    placeholder = { Text(if (isAr) "سبب الإلغاء" else "Reason") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(reason.trim().ifBlank { if (isAr) "الكابتن طلب إلغاء الطلب" else "Captain requested cancellation" }) },
                modifier = Modifier.testTag("captain_cancellation_confirm")
            ) { Text(if (isAr) "ارفع الطلب" else "Send request") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isAr) "إغلاق" else "Close") }
        },
        containerColor = DrovaSurface
    )
}

@Composable
private fun rememberPhoto(file: File?): ImageBitmap? {
    val path = file?.absolutePath
    val size = file?.length() ?: 0L
    return remember(path, size) {
        if (file == null || !file.exists()) {
            null
        } else {
            runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
        }
    }
}
