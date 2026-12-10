package com.example.presentation.captain.active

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.core.designsystem.*
import com.example.domain.model.DeliveryTask
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.presentation.captain.CaptainMainTab
import com.example.presentation.captain.CaptainViewModel
import com.example.presentation.captain.DeliveryProofUiState
import com.example.ui.theme.*
import java.io.File

/**
 * "رحلتي": the trips the captain actually holds in his hand.
 *
 * An order he only accepted is still a ride to the restaurant, and it stays on the home page until
 * he is there and confirms he collected it. What arrives here is one box per trip with the two
 * things he needs at the door, the customer's number and the location, and the one thing that ends
 * the trip: a photo of the building and the delivery confirmed.
 */
@Composable
fun CaptainActiveTripTab(
    captainViewModel: CaptainViewModel,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val pickedUpTasks by captainViewModel.pickedUpTasks.collectAsState()
    val deliveryProofState by captainViewModel.deliveryProofState.collectAsState()
    val context = LocalContext.current
    var showCallDialog by remember { mutableStateOf<String?>(null) }
    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    var pendingOrderId by remember { mutableStateOf<String?>(null) }

    fun createCaptureUri(): Uri {
        val directory = File(context.cacheDir, "delivery_proof").apply { mkdirs() }
        val file = File.createTempFile("delivery_proof_", ".jpg", directory)
        pendingCaptureFile = file
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { captured ->
        val file = pendingCaptureFile
        pendingCaptureFile = null
        val orderId = pendingOrderId
        pendingOrderId = null
        if (captured && file != null && orderId != null && file.exists()) {
            captainViewModel.confirmDelivery(orderId, file)
        } else {
            file?.delete()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraLauncher.launch(createCaptureUri()) }
                .onFailure {
                    pendingOrderId = null
                    pendingCaptureFile?.delete()
                    pendingCaptureFile = null
                    captainViewModel.setDeliveryProofFailure("تعذر تشغيل الكاميرا. حاول مرة أخرى.")
                }
        } else {
            pendingOrderId = null
            captainViewModel.setDeliveryProofFailure("يلزم السماح بالكاميرا لتصوير العمارة.")
        }
    }

    fun openDeliveryCamera(orderId: String) {
        captainViewModel.clearDeliveryProofState()
        pendingOrderId = orderId
        runCatching {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                cameraLauncher.launch(createCaptureUri())
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }.onFailure {
            pendingOrderId = null
            pendingCaptureFile?.delete()
            pendingCaptureFile = null
            captainViewModel.setDeliveryProofFailure("تعذر تجهيز الكاميرا. حاول مرة أخرى.")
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

    if (pickedUpTasks.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .testTag("captain_no_active_trip_container")
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DrovaSurface,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(DrovaTurquoiseLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBike,
                            contentDescription = null,
                            tint = DrovaTurquoise,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isAr) "مفيش رحلة مستلمة" else "No trip collected yet",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaTextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "أول ما تستلم الطلب من المطعم وتأكد الاستلام، الرحلة بتنزل هنا."
                        } else {
                            "Once you collect the order from the restaurant and confirm it, the trip appears here."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = DrovaTextSecondary),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { captainViewModel.selectTab(CaptainMainTab.HOME) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise),
                        modifier = Modifier.testTag("btn_go_to_home_from_active")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) "الرحلات في سكتك" else "Trips on your way",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .testTag("captain_active_trip_tab")
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = if (isAr) "رحلتي (${drovaCount(pickedUpTasks.size)})" else "My trip (${pickedUpTasks.size})",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaCharcoal
                    )
                )
            }
            items(pickedUpTasks, key = { it.orderId }) { task ->
                val isCurrent = pickedUpTasks.first().orderId == task.orderId
                TripBox(
                    task = task,
                    isCurrent = isCurrent,
                    isAr = isAr,
                    uploading = deliveryProofState is DeliveryProofUiState.Uploading,
                    proofMessage = (deliveryProofState as? DeliveryProofUiState.Failure)?.messageAr,
                    onCall = { showCallDialog = task.customerPhone },
                    onMap = { openMap(task) },
                    onDeliver = { openDeliveryCamera(task.orderId) }
                )
            }
        }
    }

    if (showCallDialog != null) {
        AlertDialog(
            onDismissRequest = { showCallDialog = null },
            title = { Text(text = if (isAr) "الاتصال بالعميل" else "Call the customer", fontWeight = FontWeight.Bold) },
            text = { Text(text = drovaLocalizeDigits(showCallDialog.orEmpty())) },
            confirmButton = {
                TextButton(onClick = {
                    val number = showCallDialog.orEmpty()
                    showCallDialog = null
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
                    }
                }) {
                    Text(if (isAr) "اتصل" else "Call")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallDialog = null }) {
                    Text(if (isAr) "إغلاق" else "Close")
                }
            },
            containerColor = DrovaSurface
        )
    }
}

/**
 * One trip, one box: who to call, where to go, what to collect, and the button that closes it with
 * a photo of the building.
 */
@Composable
private fun TripBox(
    task: DeliveryTask,
    isCurrent: Boolean,
    isAr: Boolean,
    uploading: Boolean,
    proofMessage: String?,
    onCall: () -> Unit,
    onMap: () -> Unit,
    onDeliver: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("captain_trip_box_${task.orderId}"),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.5.dp, if (isCurrent) DrovaTurquoise else DrovaBorder)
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
                DrovaStatusBadge(status = task.status, forCaptain = true)
            }

            // The customer: name, then the number he actually dials.
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = task.customerName.ifBlank { if (isAr) "عميل" else "Customer" },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaTextPrimary
                    )
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = task.customerPhone.isNotBlank()) { onCall() }
                        .testTag("trip_call_customer_${task.orderId}"),
                    shape = RoundedCornerShape(10.dp),
                    color = DrovaTurquoiseLight
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            tint = DrovaTurquoiseHover,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = task.customerPhone.ifBlank { if (isAr) "الرقم مش متسجل" else "No number" },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTurquoiseHover
                            )
                        )
                    }
                }

                // The location he rides to.
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onMap() }
                        .testTag("trip_open_map_${task.orderId}"),
                    shape = RoundedCornerShape(10.dp),
                    color = DrovaSurfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = DrovaCharcoal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = drovaLocalizeDigits(task.customerAddressAr),
                            style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (isAr) "الخريطة" else "Map",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTurquoiseHover
                            )
                        )
                    }
                }
            }

            if (task.paymentMethod == PaymentMethod.CASH_ON_DELIVERY) {
                Text(
                    text = if (isAr) "تحصيل ${drovaPrice(task.orderTotalEgp)} ج.م كاش من العميل"
                    else "Collect ${drovaPrice(task.orderTotalEgp)} EGP in cash",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaWarningText
                    )
                )
            }

            if (proofMessage != null) {
                Text(
                    text = proofMessage,
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaError),
                    modifier = Modifier.testTag("delivery_proof_error")
                )
            }

            if (isCurrent) {
                DrovaPrimaryButton(
                    text = when {
                        uploading -> if (isAr) "بأرفع صورة التسليم…" else "Uploading the photo…"
                        else -> if (isAr) "تم التسليم — صوّر العمارة" else "Delivered — photograph the building"
                    },
                    onClick = { if (!uploading) onDeliver() },
                    leadingIcon = Icons.Default.CameraAlt,
                    testTag = "trip_confirm_delivered_btn"
                )
                Text(
                    text = if (isAr) {
                        "التسليم بيتأكد بصورة العمارة، والباقي بيتحسب في محفظتك على طول."
                    } else {
                        "The delivery is confirmed with the building photo, and your earnings land in the wallet."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary)
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = DrovaSurfaceVariant
                ) {
                    Text(
                        text = if (isAr) "الرحلة دي بعد ما تخلّص اللي معاك" else "This trip opens after the current one",
                        style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
