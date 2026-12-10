package com.example.presentation.captain.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.domain.model.CaptainMode
import com.example.domain.model.DeliveryTask
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.presentation.captain.CaptainMainTab
import com.example.presentation.captain.CaptainOrderOfferPolicy
import com.example.presentation.captain.CaptainViewModel
import com.example.presentation.captain.PickupProofUiState
import com.example.ui.theme.*
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import kotlin.math.roundToInt

@Composable
fun CaptainHomeTab(
    captainViewModel: CaptainViewModel,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val currentUser by captainViewModel.currentUser.collectAsState()
    val isOnline by captainViewModel.isOnline.collectAsState()
    val captainMode by captainViewModel.captainMode.collectAsState()
    val earnings by captainViewModel.earnings.collectAsState()
    val availableTasks by captainViewModel.availableTasks.collectAsState()
    val activeTask by captainViewModel.activeTask.collectAsState()
    val inYourWayOffer = CaptainOrderOfferPolicy.findOrderInYourWay(activeTask, availableTasks)
    val inYourWayTask = inYourWayOffer?.task
    val queuedTasks by captainViewModel.queuedTasks.collectAsState()
    var ignoredInYourWayOrderId by remember { mutableStateOf<String?>(null) }
    var showInYourWayDetails by remember { mutableStateOf(false) }

    // The trips he is riding to the restaurant for, and the ones already in his hand.
    val assignedTasks by captainViewModel.assignedTasks.collectAsState()
    val pickedUpTasks by captainViewModel.pickedUpTasks.collectAsState()
    val pickupProofState by captainViewModel.pickupProofState.collectAsState()
    val context = LocalContext.current
    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    var pendingOrderId by remember { mutableStateOf<String?>(null) }
    var callNumber by remember { mutableStateOf<String?>(null) }

    fun createCaptureUri(): Uri {
        val directory = File(context.cacheDir, "pickup_proof").apply { mkdirs() }
        val file = File.createTempFile("pickup_proof_", ".jpg", directory)
        pendingCaptureFile = file
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    val pickupCamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { captured ->
        val file = pendingCaptureFile
        pendingCaptureFile = null
        val orderId = pendingOrderId
        pendingOrderId = null
        if (captured && file != null && orderId != null && file.exists()) {
            captainViewModel.confirmPickupWithProof(orderId, file)
        } else {
            file?.delete()
        }
    }

    val pickupPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { pickupCamera.launch(createCaptureUri()) }
                .onFailure {
                    pendingOrderId = null
                    pendingCaptureFile?.delete()
                    pendingCaptureFile = null
                    captainViewModel.setPickupProofFailure("تعذر تشغيل الكاميرا. حاول مرة أخرى.")
                }
        } else {
            pendingOrderId = null
            captainViewModel.setPickupProofFailure("يلزم السماح بالكاميرا لتأكيد الاستلام.")
        }
    }

    fun openPickupCamera(orderId: String) {
        captainViewModel.clearPickupProofState()
        pendingOrderId = orderId
        runCatching {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                pickupCamera.launch(createCaptureUri())
            } else {
                pickupPermission.launch(Manifest.permission.CAMERA)
            }
        }.onFailure {
            pendingOrderId = null
            pendingCaptureFile?.delete()
            pendingCaptureFile = null
            captainViewModel.setPickupProofFailure("تعذر تجهيز الكاميرا. حاول مرة أخرى.")
        }
    }

    fun openMap(task: DeliveryTask) {
        val lat = task.dropoffLatitude
        val lng = task.dropoffLongitude
        val uri = if (lat != null && lng != null) {
            Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(task.customerAddressAr)})")
        } else {
            Uri.parse("geo:0,0?q=${Uri.encode(task.customerAddressAr)}")
        }
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    // A trip in his hand means the home page shows his route, not the open requests.
    val hasTrip = activeTask != null || pickedUpTasks.isNotEmpty()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("captain_home_tab")
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Online / Offline Status Banner & Mode Quick Switch
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (isOnline) DrovaSurface else DrovaSurfaceVariant,
                border = BorderStroke(1.5.dp, if (isOnline) DrovaTurquoise else DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) DrovaSuccess else DrovaTextMuted)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isOnline) (if (isAr) "أنت متصل (جاهز لاستقبال الطلبات)" else "You are Online")
                                    else (if (isAr) "أنت غير متصل حالياً" else "You are Offline"),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOnline) DrovaTextPrimary else DrovaTextSecondary
                                    )
                                )
                                Text(
                                    text = if (isOnline) (if (isAr) "نظام العمل: ${captainMode.titleAr}" else "Mode: ${captainMode.titleEn}")
                                    else (if (isAr) "قم بالاتصال لبدء استقبال الطلبات" else "Go online to start receiving orders"),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaTextSecondary,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        // Big Prominent Online Toggle Switch
                        Switch(
                            checked = isOnline,
                            onCheckedChange = { captainViewModel.toggleOnline(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DrovaTurquoise,
                                uncheckedThumbColor = DrovaTextMuted,
                                uncheckedTrackColor = DrovaBorder
                            ),
                            modifier = Modifier.testTag("captain_online_toggle_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Mode Selection Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "تبديل نظام العمل:" else "Switch Mode:",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = DrovaTextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (captainMode == CaptainMode.SHIFT_MODE) DrovaTurquoise else DrovaSurfaceVariant,
                                border = BorderStroke(1.dp, if (captainMode == CaptainMode.SHIFT_MODE) DrovaTurquoise else DrovaBorder),
                                modifier = Modifier
                                    .clickable { captainViewModel.setCaptainMode(CaptainMode.SHIFT_MODE) }
                                    .testTag("mode_chip_shift")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = if (captainMode == CaptainMode.SHIFT_MODE) Color.White else DrovaTextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isAr) "نظام الوردية" else "Shift Mode",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (captainMode == CaptainMode.SHIFT_MODE) Color.White else DrovaTextSecondary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (captainMode == CaptainMode.FREE_MODE) DrovaTurquoise else DrovaSurfaceVariant,
                                border = BorderStroke(1.dp, if (captainMode == CaptainMode.FREE_MODE) DrovaTurquoise else DrovaBorder),
                                modifier = Modifier
                                    .clickable { captainViewModel.setCaptainMode(CaptainMode.FREE_MODE) }
                                    .testTag("mode_chip_free")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Moped,
                                        contentDescription = null,
                                        tint = if (captainMode == CaptainMode.FREE_MODE) Color.White else DrovaTextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isAr) "العمل الحر" else "Free Mode",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (captainMode == CaptainMode.FREE_MODE) Color.White else DrovaTextSecondary,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Today's Earnings Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("captain_earnings_summary_card"),
                shape = RoundedCornerShape(16.dp),
                color = DrovaCharcoal
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = if (isAr) "صافي أرباح اليوم" else "Today Net Earnings",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${drovaPrice(earnings.todayNetEarningsEgp)}",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = DrovaCyanAccent,
                                    fontSize = 26.sp
                                )
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isAr) "الرصيد المتاح بالمحفظة" else "Available Balance",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${drovaPrice(earnings.walletBalanceEgp)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.15f), thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircleOutline,
                                contentDescription = null,
                                tint = DrovaCyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${drovaCount(earnings.todayDeliveriesCount)} ${if (isAr) "طلبات مكتملة اليوم" else "trips completed"}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = DrovaWarning,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "معدل القبول: ${drovaPercent(earnings.acceptanceRatePercent)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }

        // 3. رحلات في سكتك: the trips he is riding for, with the pickup confirmation on them.
        if (assignedTasks.isNotEmpty()) {
            item {
                Text(
                    text = if (isAr) "رحلات في سكتك" else "Trips on your way",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaCharcoal
                    )
                )
            }
            items(assignedTasks, key = { "assigned_${it.orderId}" }) { task ->
                AssignedTripCard(
                    task = task,
                    isAr = isAr,
                    isCurrent = activeTask?.orderId == task.orderId,
                    pickupState = if (activeTask?.orderId == task.orderId) pickupProofState else PickupProofUiState.Idle,
                    onCall = { callNumber = task.customerPhone },
                    onMap = { openMap(task) },
                    onConfirmPickup = { openPickupCamera(task.orderId) }
                )
            }
        }

        // 3b. A trip already in his hand lives in "رحلتي"; this is the way there.
        if (pickedUpTasks.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { captainViewModel.selectTab(CaptainMainTab.ACTIVE_TRIP) }
                        .testTag("captain_active_trip_alert_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = DrovaTurquoiseLight,
                    border = BorderStroke(1.5.dp, DrovaTurquoise)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBike,
                            contentDescription = null,
                            tint = DrovaTurquoiseHover
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "الطلب معاك — رحلتي (${drovaCount(pickedUpTasks.size)})"
                                else "In your hands — My trip (${pickedUpTasks.size})",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaTextPrimary
                                )
                            )
                            Text(
                                text = if (isAr) "افتح رحلتي عشان تأكد التسليم بصورة العمارة"
                                else "Open My trip to confirm delivery with the building photo",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
                            )
                        }
                        Button(
                            onClick = { captainViewModel.selectTab(CaptainMainTab.ACTIVE_TRIP) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isAr) "متابعة" else "Open",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
        // 4. Non-blocking "Order in your way" notification.
        val offer = inYourWayOffer
        if (activeTask != null && offer != null && ignoredInYourWayOrderId != offer.task.orderId) {
            @Suppress("NAME_SHADOWING")
            val inYourWayTask = offer.task
            val detourKmText = ((offer.detourDistanceKm * 10).roundToInt() / 10.0).toString()
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("captain_order_in_your_way_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = DrovaWarningContainer,
                    border = BorderStroke(1.5.dp, DrovaWarning)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NearMe, contentDescription = null, tint = DrovaWarningText)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAr) "طلب في سكتك" else "Order in your way",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DrovaWarningText
                            )
                        }
                        Text(
                            text = if (isAr)
                                "يوجد طلب مناسب بالقرب من مسارك الحالي. الطلب الحالي مستمر ولن يتم تغييره."
                            else
                                "A suitable order is near your current route. Your active order remains unchanged.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DrovaTextPrimary
                        )
                        Text(
                            text = "${inYourWayTask.restaurantNameAr} → ${inYourWayTask.customerAddressAr} · +${drovaPrice(inYourWayTask.estimatedEarningsEgp)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = DrovaTextPrimary,
                            maxLines = 2
                        )
                        Text(
                            text = if (isAr)
                                "$detourKmText كم من مسارك · +${offer.extraTimeMin} دقيقة · استلام ~${offer.pickupMinutes} دقيقة"
                            else
                                "$detourKmText km off your route · +${offer.extraTimeMin} min · ~${offer.pickupMinutes} min pickup",
                            style = MaterialTheme.typography.bodySmall,
                            color = DrovaTextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { ignoredInYourWayOrderId = inYourWayTask.orderId },
                                modifier = Modifier.weight(1f).testTag("captain_order_in_your_way_ignore"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(if (isAr) "تجاهل" else "Ignore")
                            }
                            Button(
                                onClick = { showInYourWayDetails = true },
                                modifier = Modifier.weight(1f).testTag("captain_order_in_your_way_details"),
                                colors = ButtonDefaults.buttonColors(containerColor = DrovaWarning),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(if (isAr) "التفاصيل" else "Details", color = Color.White)
                            }
                            Button(
                                onClick = {
                                    captainViewModel.acceptOnTheWay(inYourWayTask.orderId) {
                                        ignoredInYourWayOrderId = inYourWayTask.orderId
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("captain_order_in_your_way_accept"),
                                colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(if (isAr) "أضفه لسكتي" else "Add to my trip", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // 4b. Orders picked up on the way, waiting for the current trip to finish
        if (queuedTasks.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("captain_queued_orders_card"),
                    shape = RoundedCornerShape(14.dp),
                    color = DrovaSurface,
                    border = BorderStroke(1.dp, DrovaTurquoise)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isAr) "طلبات في سكتك" else "Orders on your way",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DrovaTextPrimary
                        )
                        queuedTasks.forEach { queued ->
                            Text(
                                text = "${queued.orderNumber} · ${queued.restaurantNameAr} → ${queued.customerAddressAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DrovaTextSecondary,
                                maxLines = 2
                            )
                        }
                        Text(
                            text = if (isAr) "بتفتح تلقائيًا بعد ما تخلّص الطلب الحالي."
                            else "They open automatically once the current trip is delivered.",
                            style = MaterialTheme.typography.labelSmall,
                            color = DrovaTextSecondary
                        )
                    }
                }
            }
        }

        // No trip in his hand: the page carries the requests that need his answer.
        if (!hasTrip) {
        // 5. Incoming Delivery Requests Section Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAr) "طلبات محتاجة موافقتك" else "Requests that need your answer",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaCharcoal
                    )
                )

                if (availableTasks.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DrovaTurquoiseLight
                    ) {
                        Text(
                            text = "${drovaCount(availableTasks.size)} ${if (isAr) "طلبات متاحة" else "available"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTurquoiseHover
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 5. Incoming Delivery Requests List / Empty State
        if (!isOnline) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = DrovaSurfaceVariant,
                    border = BorderStroke(1.dp, DrovaBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = DrovaTextMuted,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isAr) "أنت غير متصل لاستقبال الطلبات" else "You are offline",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isAr) "اضغط على زر الاتصال بالأعلى لبدء استلام إشعارات التوصيل القريبة" else "Toggle online status above to start receiving trips",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DrovaTextSecondary
                            )
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { captainViewModel.toggleOnline(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("btn_go_online_prompt")
                        ) {
                            Text(
                                text = if (isAr) "الاتصال الآن" else "Go Online Now",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        } else if (availableTasks.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = DrovaSurface,
                    border = BorderStroke(1.dp, DrovaBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = DrovaTurquoise,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isAr) "جاري البحث عن طلبات توصيل في منطقتك..." else "Searching for orders in your zone...",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isAr) "ستصلك إشعارات فورية فور تجهيز المطاعم لطلبات جديدة" else "You'll receive alerts as soon as orders are ready",
                            style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
                        )
                    }
                }
            }
        } else {
            items(availableTasks, key = { it.orderId }) { task ->
                DeliveryRequestCard(
                    task = task,
                    onAccept = { captainViewModel.acceptTask(task.orderId) },
                    onReject = { captainViewModel.rejectTask(task.orderId) }
                )
            }
        }
        }
    }

    if (showInYourWayDetails && inYourWayTask != null) {
        val detailOffer = inYourWayOffer
        AlertDialog(
            onDismissRequest = { showInYourWayDetails = false },
            title = { Text(if (isAr) "تفاصيل طلب في سكتك" else "Order in your way details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${inYourWayTask.restaurantNameAr} → ${inYourWayTask.customerAddressAr}")
                    Text(drovaDigits(inYourWayTask.itemsSummary))
                    Text("+${drovaPrice(inYourWayTask.estimatedEarningsEgp)} · ${drovaCount(inYourWayTask.estimatedTimeMin)} دقيقة")
                    if (detailOffer != null) {
                        val detour = ((detailOffer.detourDistanceKm * 10).roundToInt() / 10.0).toString()
                        Text(
                            if (isAr)
                                "المسافة عن مسارك: $detour كم\nوقت الاستلام المتوقع: ${detailOffer.pickupMinutes} دقيقة\nالزيادة في وقتك: ${detailOffer.extraTimeMin} دقيقة"
                            else
                                "Off your route: $detour km\nExpected pickup: ${detailOffer.pickupMinutes} min\nAdded to your time: ${detailOffer.extraTimeMin} min"
                        )
                    }
                    Text(
                        if (isAr) "الطلب الحالي مستمر زي ما هو، والطلب الجديد بيبدأ بعد تسليمه."
                        else "The current order stays as it is; the new one starts after it is delivered."
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    captainViewModel.acceptOnTheWay(inYourWayTask.orderId) {
                        showInYourWayDetails = false
                        ignoredInYourWayOrderId = inYourWayTask.orderId
                    }
                }) {
                    Text(if (isAr) "أضفه لسكتي" else "Add to my trip")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInYourWayDetails = false }) {
                    Text(if (isAr) "إغلاق" else "Close")
                }
            }
        )
    }

    if (callNumber != null) {
        AlertDialog(
            onDismissRequest = { callNumber = null },
            title = { Text(if (isAr) "الاتصال" else "Call", fontWeight = FontWeight.Bold) },
            text = { Text(drovaLocalizeDigits(callNumber.orEmpty())) },
            confirmButton = {
                TextButton(onClick = {
                    val number = callNumber.orEmpty()
                    callNumber = null
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
                    }
                }) { Text(if (isAr) "اتصل" else "Call") }
            },
            dismissButton = {
                TextButton(onClick = { callNumber = null }) { Text(if (isAr) "إغلاق" else "Close") }
            },
            containerColor = DrovaSurface
        )
    }
}

/**
 * A trip he accepted and is riding to the restaurant for: the two stops, the money, and the one
 * thing that moves it into "رحلتي" — being at the restaurant and confirming he collected the order.
 */
@Composable
private fun AssignedTripCard(
    task: DeliveryTask,
    isAr: Boolean,
    isCurrent: Boolean,
    pickupState: PickupProofUiState,
    onCall: () -> Unit,
    onMap: () -> Unit,
    onConfirmPickup: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("captain_assigned_trip_${task.orderId}"),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.5.dp, DrovaTurquoise)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.orderNumber,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DrovaTextPrimary
                    )
                )
                DrovaStatusBadge(status = task.status)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isAr) "الاستلام: ${drovaLocalizeDigits(task.restaurantAddressAr)}"
                    else "Pickup: ${drovaLocalizeDigits(task.restaurantAddressAr)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DrovaTextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = if (isAr) "التسليم: ${task.customerName} — ${drovaLocalizeDigits(task.customerAddressAr)}"
                    else "Drop-off: ${task.customerName} — ${drovaLocalizeDigits(task.customerAddressAr)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DrovaTextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = "+${drovaPrice(task.estimatedEarningsEgp)} · " +
                        (if (task.paymentMethod == PaymentMethod.CASH_ON_DELIVERY)
                            (if (isAr) "تحصيل ${drovaPrice(task.orderTotalEgp)} كاش" else "collect ${drovaPrice(task.orderTotalEgp)} cash")
                        else (if (isAr) "مدفوع إلكترونيًا" else "paid online")),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaTurquoiseHover
                    )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("assigned_trip_call_${task.orderId}"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "العميل" else "Customer")
                }
                OutlinedButton(
                    onClick = onMap,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("assigned_trip_map_${task.orderId}"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "الخريطة" else "Map")
                }
            }

            when (pickupState) {
                is PickupProofUiState.Failure -> Text(
                    text = pickupState.messageAr,
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaError)
                )
                PickupProofUiState.Validating -> Text(
                    text = if (isAr) "بأتحقق من صورة الاستلام…" else "Checking the pickup photo…",
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
                )
                PickupProofUiState.Success -> Text(
                    text = if (isAr) "تم تأكيد الاستلام" else "Pickup confirmed",
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaSuccessText)
                )
                PickupProofUiState.Idle -> Unit
            }

            if (isCurrent) {
                DrovaPrimaryButton(
                    text = if (isAr) "وصلت المطعم — استلمت الطلب" else "At the restaurant — order collected",
                    onClick = onConfirmPickup,
                    leadingIcon = Icons.Default.CameraAlt,
                    testTag = "assigned_trip_confirm_pickup_${task.orderId}"
                )
                Text(
                    text = if (isAr) {
                        "أكد الاستلام بصورة الوصل، والرحلة تتنقل لرحلتي وتظهر بيانات العميل."
                    } else {
                        "Confirm with the receipt photo; the trip moves to My trip with the customer details."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary)
                )
            }
        }
    }
}

@Composable
private fun DeliveryRequestCard(
    task: DeliveryTask,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .testTag("delivery_request_card_${task.orderId}"),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, DrovaBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Restaurant Name + Total Expected Earning
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DrovaTurquoiseLight
                        ) {
                            Text(
                                text = task.orderNumber,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaTurquoiseHover,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = task.restaurantNameAr,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTextPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = drovaDigits(task.itemsSummary),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DrovaTextSecondary,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${drovaPrice(task.estimatedEarningsEgp)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = DrovaTurquoiseHover,
                            fontSize = 20.sp
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (task.bonusEgp > 0) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = DrovaSuccessContainer
                            ) {
                                Text(
                                    text = "${drovaDigits(String.format(java.util.Locale.US, "%.1f", task.bonusEgp))}+",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = DrovaSuccessText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Route Details (Pickup & Dropoff addresses + Distances + ETA)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                        tint = DrovaCharcoal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "الاستلام: ${drovaLocalizeDigits(task.restaurantAddressAr)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DrovaTextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = DrovaTurquoise,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "التسليم: ${task.customerAddressAr} (${task.customerName})",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DrovaTextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metrics row: Pickup Km, Dropoff Km, Total Time, Payment Method
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = task.pickupDistanceKm?.let { pickup ->
                            task.dropoffDistanceKm?.let { dropoff -> "🚗 مسافة: ${drovaKm(pickup + dropoff)}" }
                        } ?: "🚗 المسافة غير متاحة",
                        style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary)
                    )
                    Text(
                        text = "⏱️ الوقت: ${drovaCount(task.estimatedTimeMin)} دقيقة",
                        style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary)
                    )
                }

                Text(
                    text = if (task.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) "💵 كاش ${drovaPrice(task.orderTotalEgp)}" else "💳 دفع إلكتروني",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (task.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) DrovaWarningText else DrovaSuccessText
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons: Reject vs Accept
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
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

                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .weight(2f)
                        .height(46.dp)
                        .testTag("btn_accept_${task.orderId}"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAr) "قبول الطلب" else "Accept Order",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}
