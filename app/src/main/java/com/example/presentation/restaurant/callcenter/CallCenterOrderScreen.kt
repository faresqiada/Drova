package com.example.presentation.restaurant.callcenter

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemDivider
import com.example.core.designsystem.GemLimeButton
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaLocalizeDigits
import com.example.domain.model.PaymentMethod

/**
 * The call-centre order screen on the approved design: the dashed upload area, the sheet that was
 * read, the four details it produced, the zone the captain rides to, and one lime button that
 * sends it.
 *
 * The design also prints the order's total. Nothing on a call-centre sheet is parsed into a
 * price, and this screen never invents money, so the total row is left out and the details the
 * sheet actually carried are shown in full instead. The payment method the captain collects by
 * stays here as a row, because the restaurant has to choose it before sending.
 */
@Composable
fun CallCenterOrderScreen(
    customerName: String,
    customerPhone: String,
    address: String,
    details: String,
    paymentMethod: PaymentMethod,
    zoneLabel: String,
    /** What this shop charges to deliver to the chosen zone, when it has priced it. */
    zonePrice: Double? = null,
    photoBytes: ByteArray?,
    isReadingPhoto: Boolean,
    photoReadMessage: String?,
    submitting: Boolean,
    onBack: () -> Unit,
    onPickPhoto: () -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onDetailsChange: (String) -> Unit,
    onPaymentChange: (PaymentMethod) -> Unit,
    onZoneClick: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editing by remember { mutableStateOf<String?>(null) }
    var editValue by remember { mutableStateOf("") }
    var choosingPayment by remember { mutableStateOf(false) }

    val preview = remember(photoBytes) {
        photoBytes?.let { bytes ->
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GemColor.Page)
            .testTag("call_center_order_screen")
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(GemSize.topBarHeight)
                .padding(horizontal = GemSize.screenPad),
            contentAlignment = Alignment.Center
        ) {
            Text("أوردر الكول سنتر", style = GemType.screenTitle)
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .size(36.dp)
                    .clickable(onClick = onBack)
                    .testTag("call_center_back_btn"),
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Upload area.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(GemSize.cardRadius))
                    .dashedBorder(GemColor.Lime, GemSize.cardRadius)
                    .clickable(enabled = !isReadingPhoto, onClick = onPickPhoto)
                    .padding(vertical = 22.dp)
                    .testTag("call_center_photo_btn"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(GemColor.Teal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.AddAPhoto,
                        contentDescription = null,
                        tint = GemColor.Text,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = when {
                        isReadingPhoto -> "بقرأ الصورة…"
                        photoBytes != null -> "تغيير صورة الأوردر"
                        else -> "صور أو ارفع صورة الأوردر"
                    },
                    style = GemType.cardTitle.copy(fontSize = 15.sp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "صورة واضحة للورقة — التطبيق هيقراها لوحده",
                    style = GemType.small.copy(fontSize = 11.sp),
                    textAlign = TextAlign.Center
                )
            }

            // What was read off the sheet.
            if (photoBytes != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(GemSize.innerRadius))
                        .background(GemColor.CardAlt)
                        .border(1.dp, GemColor.Border, RoundedCornerShape(GemSize.innerRadius))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(52.dp)) {
                        Box(
                            Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GemColor.Chip),
                            contentAlignment = Alignment.Center
                        ) {
                            if (preview != null) {
                                Image(
                                    bitmap = preview,
                                    contentDescription = "صورة الأوردر",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            } else {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = GemColor.Muted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(GemColor.Lime),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = GemColor.OnLime,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isReadingPhoto) "بقرأ الأوردر" else "تم قراءة الأوردر",
                                style = GemType.cardTitle.copy(fontSize = 15.sp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                Modifier
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(GemColor.Lime),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = GemColor.OnLime,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = photoReadMessage ?: "راجع البيانات قبل ما تبعت",
                            style = GemType.small.copy(fontSize = 11.sp),
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // The details, each row editable so the restaurant can fix what the sheet said.
            GemCard(padding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
                Text(
                    "تفاصيل الأوردر",
                    style = GemType.cardTitle.copy(fontSize = 15.sp),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
                Spacer(Modifier.height(8.dp))
                DetailRow("العميل", customerName) {
                    editing = "name"
                    editValue = customerName
                }
                // No number on the order means no number on the screen: never a placeholder that looks real.
                if (customerPhone.isNotBlank()) {
                    DetailRow("الموبايل", customerPhone) {
                        editing = "phone"
                        editValue = customerPhone
                    }
                }
                DetailRow("العنوان", address) {
                    editing = "address"
                    editValue = address
                }
                DetailRow("الأصناف", details, maxLines = 3) {
                    editing = "details"
                    editValue = details
                }
                DetailRow(
                    "طريقة الدفع",
                    paymentMethod.titleAr
                ) { choosingPayment = true }
                Spacer(Modifier.height(8.dp))
                GemDivider()
                Spacer(Modifier.height(8.dp))
                Text(
                    "كل البيانات اختيارية — ابعت الطلب باللي معاك.",
                    style = GemType.small.copy(fontSize = 11.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delivery_optional_hint"),
                    textAlign = TextAlign.End
                )
            }

            // Where the captain rides to.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(GemSize.innerRadius))
                    .background(GemColor.CardAlt)
                    .border(1.dp, GemColor.Border, RoundedCornerShape(GemSize.innerRadius))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GemColor.MapGround),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = GemColor.Lime,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        "اللوكيشن اتحدد",
                        style = GemType.cardTitle.copy(fontSize = 15.sp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        if (zonePrice != null) {
                            zoneLabel + " · " + drovaLocalizeDigits(zonePrice.toInt().toString()) + " ج.م"
                        } else {
                            zoneLabel
                        },
                        style = GemType.small.copy(fontSize = 12.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("call_center_zone_label")
                    )
                }
                Spacer(Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, GemColor.Border, RoundedCornerShape(50))
                        .clickable(onClick = onZoneClick)
                        .padding(horizontal = 14.dp)
                        .testTag("call_center_zone_edit"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = null,
                        tint = GemColor.Text,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("تعديل", style = GemType.bodyStrong.copy(fontSize = 13.sp))
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        Box(Modifier.padding(horizontal = GemSize.screenPad, vertical = 12.dp)) {
            GemLimeButton(
                text = if (submitting) "جارٍ الإرسال…" else "تأكيد وإرسال للكابتن",
                icon = Icons.Filled.Send,
                enabled = !submitting,
                cornerRadius = 18.dp,
                iconAtEnd = true,
                onClick = onSubmit,
                modifier = Modifier.testTag("call_center_submit")
            )
        }
    }

    if (editing != null) {
        val label = when (editing) {
            "name" -> "اسم العميل"
            "phone" -> "رقم العميل"
            "address" -> "العنوان بالتفصيل"
            else -> "تفاصيل الطلب"
        }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(label, style = GemType.cardTitle) },
            text = {
                OutlinedTextField(
                    value = editValue,
                    onValueChange = { editValue = it },
                    singleLine = editing != "details",
                    minLines = if (editing == "details") 3 else 1,
                    modifier = Modifier.fillMaxWidth().testTag("call_center_edit_field")
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    when (editing) {
                        "name" -> onCustomerNameChange(editValue)
                        "phone" -> onCustomerPhoneChange(editValue)
                        "address" -> onAddressChange(editValue)
                        else -> onDetailsChange(editValue)
                    }
                    editing = null
                }) { Text("حفظ", color = GemColor.Lime) }
            },
            dismissButton = {
                TextButton(onClick = { editing = null }) { Text("إلغاء", color = GemColor.Muted) }
            }
        )
    }

    if (choosingPayment) {
        AlertDialog(
            onDismissRequest = { choosingPayment = false },
            title = { Text("طريقة الدفع", style = GemType.cardTitle) },
            text = {
                Column {
                    PaymentMethod.values().filter {
                        it == PaymentMethod.CASH_ON_DELIVERY || it == PaymentMethod.CREDIT_CARD
                    }.forEach { method ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPaymentChange(method)
                                    choosingPayment = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (method == paymentMethod) "●" else "○",
                                style = GemType.bodyStrong.copy(
                                    color = if (method == paymentMethod) GemColor.Lime else GemColor.Muted
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(method.titleAr, style = GemType.body)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { choosingPayment = false }) {
                    Text("إغلاق", color = GemColor.Lime)
                }
            }
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    maxLines: Int = 1,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = value.ifBlank { "—" },
            style = if (value.isBlank()) {
                GemType.small.copy(fontSize = 13.sp)
            } else {
                GemType.body.copy(fontSize = 13.sp)
            },
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Start
        )
        Spacer(Modifier.width(12.dp))
        Text(
            label,
            style = GemType.small.copy(fontSize = 12.sp),
            modifier = Modifier.width(76.dp),
            textAlign = TextAlign.End
        )
    }
}

/** A dashed rounded outline, the way the design draws the upload area. */
private fun Modifier.dashedBorder(
    color: androidx.compose.ui.graphics.Color,
    radius: androidx.compose.ui.unit.Dp = 20.dp
): Modifier = this.drawBehind {
    val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
        width = 1.5.dp.toPx(),
        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
            floatArrayOf(9.dp.toPx(), 7.dp.toPx())
        )
    )
    drawRoundRect(
        color = color,
        topLeft = androidx.compose.ui.geometry.Offset.Zero,
        size = size,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx(), radius.toPx()),
        style = stroke
    )
}
