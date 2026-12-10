package com.example.presentation.restaurant.dashboard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.data.ocr.CallCenterOrderOcr
import com.example.domain.model.CallCenterOrderText
import com.example.domain.model.Order
import com.example.domain.model.PaymentMethod
import com.example.domain.model.OrderStatus
import com.example.domain.model.OctoberDeliveryZones
import com.example.domain.model.Restaurant
import com.example.presentation.restaurant.*
import com.example.presentation.restaurant.orders.RejectOrderDialog
import com.example.presentation.restaurant.orders.RestaurantOrderDetailDialog
import com.example.core.designsystem.drovaLocalizeDigits
import com.example.ui.theme.*

@Composable
fun RestaurantDashboardTab(
    restaurantViewModel: RestaurantViewModel,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val restaurant by restaurantViewModel.restaurantData.collectAsState()
    val activeAlert by restaurantViewModel.activeAlert.collectAsState()
    val todayOrdersCount by restaurantViewModel.todayOrdersCount.collectAsState()
    val todaySalesEgp by restaurantViewModel.todaySalesEgp.collectAsState()
    val netSettlementBalanceEgp by restaurantViewModel.netSettlementBalanceEgp.collectAsState()
    val captainOrdersCount by restaurantViewModel.captainOrdersCount.collectAsState()
    val preparingOrdersCount by restaurantViewModel.preparingOrdersCount.collectAsState()
    val readyOrdersCount by restaurantViewModel.readyOrdersCount.collectAsState()
    val completedOrdersCount by restaurantViewModel.completedOrdersCount.collectAsState()
    val pendingActionsCount by restaurantViewModel.pendingActionsCount.collectAsState()

    val restaurantOrders by restaurantViewModel.restaurantOrders.collectAsState()
    val pendingOrders = restaurantOrders.filter { it.status == OrderStatus.CREATED || it.status == OrderStatus.RESTAURANT_CONFIRMED }
    val inProgressOrders = restaurantOrders.filter { it.status == OrderStatus.PREPARING || it.status == OrderStatus.READY_FOR_PICKUP }
    val selectedOrderDetail by restaurantViewModel.selectedOrderDetail.collectAsState()

    var orderToReject by remember { mutableStateOf<Order?>(null) }
    var orderToCancel by remember { mutableStateOf<Order?>(null) }
    var showDeliveryZoneDialog by remember { mutableStateOf(false) }
    var selectedDeliveryZone by rememberSaveable { mutableStateOf(OctoberDeliveryZones.all.first()) }
    var deliveryZoneQuery by rememberSaveable { mutableStateOf("") }
    var requestCustomerName by rememberSaveable { mutableStateOf("") }
    var requestCustomerPhone by rememberSaveable { mutableStateOf("") }
    var requestAddressDetails by rememberSaveable { mutableStateOf("") }
    var requestOrderDetails by rememberSaveable { mutableStateOf("") }
    var requestPaymentMethod by rememberSaveable { mutableStateOf(PaymentMethod.CASH_ON_DELIVERY) }
    val deliveryRequestState by restaurantViewModel.deliveryRequestState.collectAsState()
    // The photo of a call-centre order sheet: kept so it can travel with the order, and read on the
    // device with the offline Arabic model.
    val appContext = LocalContext.current
    val photoScope = rememberCoroutineScope()
    var requestPhotoBytes by remember { mutableStateOf<ByteArray?>(null) }
    var isReadingPhoto by remember { mutableStateOf(false) }
    var photoReadMessage by remember { mutableStateOf<String?>(null) }
    // Once the request is created the photo lives on the order, so the form starts clean.
    LaunchedEffect(deliveryRequestState) {
        if (deliveryRequestState is DeliveryRequestState.Success) {
            requestPhotoBytes = null
            photoReadMessage = null
        }
    }
    val orderPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            photoScope.launch {
                isReadingPhoto = true
                photoReadMessage = null
                val bytes = runCatching {
                    appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
                if (bytes == null) {
                    isReadingPhoto = false
                    photoReadMessage = if (isAr) "مش قادر أفتح الصورة." else "Could not open the photo."
                    return@launch
                }
                // Send the compressed copy, not the original camera file.
                val prepared = com.example.data.ocr.OrderPhoto.prepareForUpload(bytes)
                if (prepared == null) {
                    isReadingPhoto = false
                    photoReadMessage = if (isAr) {
                        "الصورة كبيرة أوي ومقدرتش أصغّرها. جرّب صورة أوضح وأقرب."
                    } else {
                        "That photo is too large to prepare. Try a clearer, closer photo."
                    }
                    return@launch
                }
                requestPhotoBytes = prepared
                val recognized = CallCenterOrderOcr.readText(appContext, prepared)
                isReadingPhoto = false
                if (recognized == null) {
                    photoReadMessage = if (isAr) {
                        "مش قادر أقرأ الصورة. الصورة محفوظة وهتتبعت للكابتن، بس اكتب البيانات بنفسك."
                    } else {
                        "Could not read the photo. It is saved and will go to the captain; type the details yourself."
                    }
                } else {
                    val parsed = CallCenterOrderText.parse(recognized)
                    if (parsed.customerName.isNotBlank() && requestCustomerName.isBlank()) requestCustomerName = parsed.customerName
                    if (parsed.customerPhone.isNotBlank()) requestCustomerPhone = parsed.customerPhone
                    if (parsed.address.isNotBlank()) requestAddressDetails = parsed.address
                    if (parsed.details.isNotBlank()) requestOrderDetails = parsed.details
                    photoReadMessage = if (parsed.isEmpty) {
                        if (isAr) "قريت الصورة بس مالقيتش بيانات واضحة، راجع واكتب اللي ناقص."
                        else "The photo was read but no clear details were found; check and fill in what is missing."
                    } else {
                        if (isAr) "قريت البيانات من الصورة — راجعها قبل ما تبعت."
                        else "Details read from the photo; check them before sending."
                    }
                }
            }
        }
    }

    // Dialog for full order details
    if (selectedOrderDetail != null) {
        RestaurantOrderDetailDialog(
            order = selectedOrderDetail!!,
            restaurantViewModel = restaurantViewModel,
            onDismiss = { restaurantViewModel.closeOrderDetail() }
        )
    }

    // Dialog for rejecting order with mandatory reason
    if (orderToReject != null) {
        RejectOrderDialog(
            order = orderToReject!!,
            onConfirmReject = { reason ->
                restaurantViewModel.rejectOrder(orderToReject!!.id, reason)
                orderToReject = null
            },
            onDismiss = { orderToReject = null }
        )
    }

    // Cancelling an order or the delivery trip the restaurant raised.
    orderToCancel?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToCancel = null },
            title = {
                Text(
                    text = if (isAr) "تأكيد إلغاء الطلب" else "Confirm cancellation",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = if (isAr) {
                        "الطلب ${order.orderNumber} هيتلغي ومش هيتسلم لكابتن. متأكد؟"
                    } else {
                        "Order ${order.orderNumber} will be cancelled and no captain will be sent. Are you sure?"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        restaurantViewModel.cancelOrder(order.id)
                        orderToCancel = null
                    },
                    modifier = Modifier.testTag("confirm_cancel_restaurant_order")
                ) {
                    Text(if (isAr) "نعم، إلغاء" else "Yes, cancel", color = DrovaError)
                }
            },
            dismissButton = {
                TextButton(onClick = { orderToCancel = null }) {
                    Text(if (isAr) "تراجع" else "Back")
                }
            }
        )
    }

    // The alert's own copy carries a sample amount from the debug seed. When its order is
    // in the list, the banner states that order's real total instead, so the banner and
    // the order card can never disagree.
    val alertOrder = activeAlert?.orderId?.let { id -> restaurantOrders.firstOrNull { it.id == id } }
    val shownAlert = activeAlert?.let { alert ->
        if (alertOrder == null) {
            alert
        } else {
            alert.copy(
                messageAr = "طلب جديد من ${alertOrder.customerName} بقيمة ${drovaPrice(alertOrder.totalEgp)} بانتظار التأكيد",
                messageEn = "New order from ${alertOrder.customerName} worth ${drovaPrice(alertOrder.totalEgp)} awaiting your confirmation"
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("restaurant_dashboard_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Restaurant Status & Live Toggle Card
        item {
            StoreStatusHeroCard(
                restaurant = restaurant,
                isOpen = restaurant?.isOpen == true,
                onToggleStatus = { restaurantViewModel.toggleRestaurantStatus(it) }
            )
        }

        // 2. Interactive Alert Banner (if active)
        if (shownAlert != null) {
            item {
                RestaurantAlertBanner(
                    alert = shownAlert,
                    onDismiss = { restaurantViewModel.dismissAlert() },
                    onAction = {
                        val orderId = shownAlert.orderId
                        if (orderId != null) {
                            val order = restaurantOrders.find { it.id == orderId }
                            if (order != null) {
                                restaurantViewModel.openOrderDetail(order)
                            }
                        }
                    }
                )
            }
        }

        // 3. Operational KPI Metrics Section (Today's orders, Active orders, Today's sales, Pending settlement, status breakdown)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isAr) "مؤشرات التشغيل والأرباح" else "Operations & Sales KPIs",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaCharcoal
                    )
                )

                // Row 1: Today's Sales & Pending Settlement
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiMetricCard(
                        title = if (isAr) "مبيعات اليوم" else "Today's Sales",
                        value = "${drovaPrice0(todaySalesEgp)}",
                        subtitle = if (isAr) "${drovaCount(todayOrdersCount)} طلبات مسجلة" else "${drovaCount(todayOrdersCount)} orders",
                        icon = Icons.Default.Payments,
                        containerColor = DrovaCharcoal,
                        contentColor = DrovaCyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = if (isAr) "التسوية المستحقة" else "Pending Settlement",
                        value = "${drovaPrice0(netSettlementBalanceEgp)}",
                        subtitle = if (isAr) "تحويل بنكي أسبوعي" else "Weekly bank transfer",
                        icon = Icons.Default.AccountBalance,
                        containerColor = DrovaTurquoise,
                        contentColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Row 2: Status Breakdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniKpiCard(
                        title = if (isAr) "طلب معلق" else "Pending",
                        count = drovaCount(pendingActionsCount),
                        color = if (pendingActionsCount > 0) DrovaWarning else DrovaTextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    MiniKpiCard(
                        title = if (isAr) "في المطبخ" else "In Kitchen",
                        count = drovaCount(preparingOrdersCount),
                        color = DrovaTurquoise,
                        modifier = Modifier.weight(1f)
                    )
                    MiniKpiCard(
                        title = if (isAr) "جاهز للاستلام" else "Ready",
                        count = drovaCount(readyOrdersCount),
                        color = DrovaCyanAccent,
                        modifier = Modifier.weight(1f)
                    )
                    MiniKpiCard(
                        title = if (isAr) "مع الكابتن" else "With captain",
                        count = drovaCount(captainOrdersCount),
                        color = DrovaCharcoal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Quick Actions (Orders, Menu, Finance, Settings)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isAr) "الوصول السريع" else "Quick Actions",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaCharcoal
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionCard(
                        title = if (isAr) "الطلبات" else "Orders",
                        icon = Icons.Default.RestaurantMenu,
                        onClick = { restaurantViewModel.selectTab(RestaurantMainTab.ORDERS) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (isAr) "القائمة" else "Menu",
                        icon = Icons.Default.MenuBook,
                        onClick = { restaurantViewModel.selectTab(RestaurantMainTab.MENU) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (isAr) "المالية" else "Finance",
                        icon = Icons.Default.AccountBalanceWallet,
                        onClick = { restaurantViewModel.selectTab(RestaurantMainTab.FINANCE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = if (isAr) "إعدادات المطعم" else "Settings",
                        icon = Icons.Default.Storefront,
                        onClick = { restaurantViewModel.selectTab(RestaurantMainTab.PROFILE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Restaurant-to-Captain delivery request
        item {
            Card(
                onClick = {
                    restaurantViewModel.resetDeliveryRequestState()
                    showDeliveryZoneDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DrovaCharcoal)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "اطلب دليفري" else "Request Delivery",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isAr) "أرسل طلب كابتن لمنطقتك" else "Send a captain request for your zone",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = DrovaCyanAccent, modifier = Modifier.size(30.dp))
                }
            }
        }

        if (deliveryRequestState is DeliveryRequestState.Success) {
            item {
                val orderId = (deliveryRequestState as DeliveryRequestState.Success).orderId
                Text(
                    text = if (isAr) "تم إرسال طلب الكابتن — $orderId" else "Captain request sent — $orderId",
                    color = DrovaTurquoise,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (deliveryRequestState is DeliveryRequestState.Error) {
            item {
                Text(
                    text = (deliveryRequestState as DeliveryRequestState.Error).message,
                    color = DrovaError,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 6. Orders Waiting for Confirmation & Preparation
        if (pendingOrders.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(DrovaWarning)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isAr) "طلبات بانتظار اتخاذ إجراء (${drovaCount(pendingOrders.size)})" else "Orders Requiring Action (${drovaCount(pendingOrders.size)})",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaCharcoal
                                )
                            )
                        }

                        TextButton(onClick = { restaurantViewModel.selectTab(RestaurantMainTab.ORDERS) }) {
                            Text(
                                text = if (isAr) "عرض الكل" else "View All",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaTurquoiseHover
                                )
                            )
                        }
                    }

                    pendingOrders.forEach { order ->
                        DashboardOrderActionCard(
                            order = order,
                            onConfirm = { restaurantViewModel.confirmOrder(order.id) },
                            onStartPrep = { restaurantViewModel.startPreparing(order.id) },
                            onReject = { orderToReject = order },
                            onClick = { restaurantViewModel.openOrderDetail(order) }
                        )
                    }
                }
            }
        }

        // 6. In Kitchen / Ready Quick Queue
        if (inProgressOrders.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "الطلبات قيد التحضير والتسليم (${inProgressOrders.size})" else "Orders In Kitchen & Handover (${inProgressOrders.size})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaCharcoal
                            )
                        )

                        TextButton(onClick = { restaurantViewModel.selectTab(RestaurantMainTab.ORDERS) }) {
                            Text(
                                text = if (isAr) "طابور المطبخ" else "Kitchen Queue",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaTurquoiseHover
                                )
                            )
                        }
                    }

                    inProgressOrders.forEach { order ->
                        DashboardActivePrepCard(
                            order = order,
                            onMarkReady = { restaurantViewModel.markReadyForPickup(order.id) },
                            onCancel = { orderToCancel = order },
                            onClick = { restaurantViewModel.openOrderDetail(order) }
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDeliveryZoneDialog) {
        // Nothing but the chosen area is required: the photo and every field are optional, so a
        // restaurant can send a captain with whatever it actually knows.
        val canSubmit = deliveryRequestState !is DeliveryRequestState.Loading
        AlertDialog(
            onDismissRequest = { if (deliveryRequestState !is DeliveryRequestState.Loading) showDeliveryZoneDialog = false },
            title = { Text(if (isAr) "طلب دليفري للكابتن" else "Request a captain") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "zone_title") {
                        Text(
                            text = if (isAr) "المنطقة وسعر التوصيل" else "Zone and delivery price",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTextPrimary
                            ),
                            modifier = Modifier.testTag("delivery_zone_title")
                        )
                    }
                    item(key = "zone_search") {
                        OutlinedTextField(
                            value = deliveryZoneQuery,
                            onValueChange = { deliveryZoneQuery = it },
                            label = { Text(if (isAr) "دوّر على منطقتك" else "Search your zone") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth().testTag("delivery_zone_search")
                        )
                    }
                    // The owner's own 62 zones, in his words, each with the price this shop charges
                    // for it. A zone the shop has not priced yet is listed with no price beside it.
                    run {
                        val zoneQuery = deliveryZoneQuery.trim()
                        val visibleZones = OctoberDeliveryZones.all.filter {
                            zoneQuery.isBlank() || it.contains(zoneQuery, ignoreCase = true)
                        }
                        items(visibleZones, key = { "zone_$it" }) { zone ->
                            val price = restaurant?.zoneFees?.get(zone)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedDeliveryZone = zone }
                                    .testTag("zone_row_$zone"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedDeliveryZone == zone,
                                    onClick = { selectedDeliveryZone = zone }
                                )
                                Text(
                                    text = zone,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = DrovaTextPrimary),
                                    modifier = Modifier.padding(start = 4.dp).weight(1f)
                                )
                                if (price != null) {
                                    Text(
                                        text = "${drovaLocalizeDigits(price.toInt().toString())} ج.م",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = DrovaTurquoiseHover
                                        ),
                                        modifier = Modifier.testTag("zone_price_$zone")
                                    )
                                }
                            }
                        }
                    }
                    item(key = "selected_zone") {
                        Text(
                            text = if (isAr) "المختار: $selectedDeliveryZone" else "Selected: $selectedDeliveryZone",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaTextPrimary
                            ),
                            modifier = Modifier.testTag("delivery_zone_selected")
                        )
                    }
                    item(key = "order_photo") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            DrovaOutlinedButton(
                                text = when {
                                    isReadingPhoto -> if (isAr) "بقرأ الصورة…" else "Reading the photo…"
                                    requestPhotoBytes != null -> if (isAr) "تغيير صورة الأوردر" else "Change the order photo"
                                    else -> if (isAr) "صورة الأوردر (اختياري) — اقرأ البيانات تلقائيًا" else "Order photo (optional) — read it automatically"
                                },
                                onClick = { if (!isReadingPhoto) orderPhotoPicker.launch("image/*") },
                                modifier = Modifier.fillMaxWidth().testTag("delivery_order_photo_btn")
                            )
                            photoReadMessage?.let { message ->
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = DrovaTextSecondary,
                                    modifier = Modifier.testTag("delivery_order_photo_status")
                                )
                            }
                        }
                    }
                    item(key = "optional_hint") {
                        Text(
                            text = if (isAr) {
                                "كل البيانات دي اختيارية — اختار المنطقة وابعت الطلب على طول لو مش معاك التفاصيل."
                            } else {
                                "Everything here is optional — pick the area and send the request if you do not have the details."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = DrovaTextSecondary,
                            modifier = Modifier.testTag("delivery_optional_hint")
                        )
                    }
                    item(key = "customer_name") {
                        OutlinedTextField(
                            value = requestCustomerName,
                            onValueChange = { requestCustomerName = it },
                            label = { Text(if (isAr) "اسم العميل (اختياري)" else "Customer name (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("delivery_customer_name")
                        )
                    }
                    item(key = "customer_phone") {
                        OutlinedTextField(
                            value = requestCustomerPhone,
                            onValueChange = { requestCustomerPhone = it },
                            label = { Text(if (isAr) "رقم العميل (اختياري)" else "Customer phone (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("delivery_customer_phone")
                        )
                    }
                    item(key = "order_details") {
                        OutlinedTextField(
                            value = requestOrderDetails,
                            onValueChange = { requestOrderDetails = it },
                            label = { Text(if (isAr) "تفاصيل الطلب (اختياري)" else "Order details (optional)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("delivery_order_details")
                        )
                    }
                    item(key = "address_details") {
                        OutlinedTextField(
                            value = requestAddressDetails,
                            onValueChange = { requestAddressDetails = it },
                            label = { Text(if (isAr) "العنوان بالتفصيل (اختياري)" else "Full address (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("delivery_address_details")
                        )
                    }
                    item(key = "payment_title") {
                        Text(
                            text = if (isAr) "طريقة الدفع" else "Payment method",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, color = DrovaTextPrimary)
                        )
                    }
                    item(key = "payment_cash") {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                requestPaymentMethod = PaymentMethod.CASH_ON_DELIVERY
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = requestPaymentMethod == PaymentMethod.CASH_ON_DELIVERY,
                                onClick = { requestPaymentMethod = PaymentMethod.CASH_ON_DELIVERY }
                            )
                            Text(
                                text = if (isAr) "كاش عند الاستلام" else "Cash on delivery",
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                    item(key = "payment_card") {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                requestPaymentMethod = PaymentMethod.CREDIT_CARD
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = requestPaymentMethod == PaymentMethod.CREDIT_CARD,
                                onClick = { requestPaymentMethod = PaymentMethod.CREDIT_CARD }
                            )
                            Text(
                                text = if (isAr) "فيزا عند الاستلام" else "Card on delivery",
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canSubmit,
                    onClick = {
                        showDeliveryZoneDialog = false
                        restaurantViewModel.submitDeliveryRequest(
                            zone = selectedDeliveryZone,
                            customerName = requestCustomerName,
                            customerPhone = requestCustomerPhone,
                            addressDetails = requestAddressDetails,
                            orderDetails = requestOrderDetails,
                            paymentMethod = requestPaymentMethod,
                            orderPhotoBytes = requestPhotoBytes
                        )
                    }
                ) { Text(if (deliveryRequestState is DeliveryRequestState.Loading) "جارٍ الإرسال…" else "طلب كابتن") }
            },
            dismissButton = {
                TextButton(
                    enabled = deliveryRequestState !is DeliveryRequestState.Loading,
                    onClick = { showDeliveryZoneDialog = false }
                ) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun StoreStatusHeroCard(
    restaurant: Restaurant?,
    isOpen: Boolean,
    onToggleStatus: (Boolean) -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, if (isOpen) DrovaTurquoise.copy(alpha = 0.4f) else DrovaBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (isOpen) DrovaSuccess else DrovaError)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = restaurant?.nameAr ?: "",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = DrovaTextPrimary
                            )
                        )
                        Text(
                            text = if (isOpen) (if (isAr) "متاح للطلب واستقبال الزبائن" else "Open & Accepting Orders")
                            else (if (isAr) "المطعم مغلق مؤقتاً" else "Store is Closed / Paused"),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (isOpen) DrovaSuccessText else DrovaErrorText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Switch(
                    checked = isOpen,
                    onCheckedChange = onToggleStatus,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = DrovaTurquoise,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = DrovaTextSecondary.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.testTag("toggle_store_open_status")
                )
            }
        }
    }
}

@Composable
private fun RestaurantAlertBanner(
    alert: RestaurantAlert,
    onDismiss: () -> Unit,
    onAction: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    val containerColor = when (alert.type) {
        AlertType.NEW_ORDER -> DrovaTurquoiseLight
        AlertType.SUCCESS -> DrovaSuccessContainer
        AlertType.WARNING -> DrovaWarningContainer
        AlertType.INFO -> DrovaSurfaceVariant
    }

    val textColor = when (alert.type) {
        AlertType.NEW_ORDER -> DrovaTurquoiseHover
        AlertType.SUCCESS -> DrovaSuccessText
        AlertType.WARNING -> DrovaWarningText
        AlertType.INFO -> DrovaTextPrimary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAction() }
            .testTag("restaurant_alert_banner"),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (alert.type) {
                    AlertType.NEW_ORDER -> Icons.Default.NotificationsActive
                    AlertType.SUCCESS -> Icons.Default.CheckCircle
                    AlertType.WARNING -> Icons.Default.Warning
                    AlertType.INFO -> Icons.Default.Info
                },
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isAr) alert.titleAr else alert.titleEn,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                )
                Text(
                    text = if (isAr) alert.messageAr else alert.messageEn,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DrovaTextPrimary.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "إغلاق",
                    tint = DrovaTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun KpiMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Medium
                    )
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = contentColor,
                    fontSize = 20.sp
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
private fun MiniKpiCard(
    title: String,
    count: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, DrovaBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = color,
                    fontSize = 16.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = DrovaTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DashboardOrderActionCard(
    order: Order,
    onConfirm: () -> Unit,
    onStartPrep: () -> Unit,
    onReject: () -> Unit,
    onClick: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("dashboard_pending_order_${order.id}"),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(
            1.5.dp,
            if (order.status == OrderStatus.CREATED) DrovaWarning.copy(alpha = 0.8f) else DrovaTurquoise.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.orderNumber,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaTextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    DrovaStatusBadge(status = order.status)
                }

                Text(
                    text = "${drovaPrice(order.totalEgp)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = DrovaTurquoiseHover
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${order.customerName} (${order.customerPhone}) · ${order.createdAtFormatted}",
                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Items summary
            Text(
                text = order.items.joinToString(" + ") { "${drovaCount(it.quantity)} × ${it.nameAr}" },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = DrovaTextPrimary
                ),
                maxLines = 2
            )

            if (order.specialInstructions.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ملاحظة: ${order.specialInstructions}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = DrovaWarningText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Strict contextual transitions for CREATED / RESTAURANT_CONFIRMED
            if (order.status == OrderStatus.CREATED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onReject,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DrovaErrorContainer,
                            contentColor = DrovaErrorText
                        )
                    ) {
                        Text(
                            text = if (isAr) "رفض" else "Reject",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) "تأكيد الطلب" else "Confirm",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            } else if (order.status == OrderStatus.RESTAURANT_CONFIRMED) {
                Button(
                    onClick = onStartPrep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise)
                ) {
                    Icon(
                        imageVector = Icons.Default.SoupKitchen,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAr) "بدء التحضير بالمطبخ" else "Start Kitchen Prep",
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

@Composable
private fun DashboardActivePrepCard(
    order: Order,
    onMarkReady: () -> Unit,
    onCancel: () -> Unit,
    onClick: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, DrovaBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.orderNumber,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaTextPrimary
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    DrovaStatusBadge(status = order.status)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = order.items.joinToString("، ") { "${it.quantity}x ${it.nameAr}" },
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary),
                    maxLines = 1
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (order.status == OrderStatus.PREPARING) {
                    Button(
                        onClick = onMarkReady,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = if (isAr) "جاهز للاستلام" else "Ready",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = DrovaTurquoiseLight
                    ) {
                        Text(
                            text = if (isAr) "بانتظار الكابتن" else "Awaiting Captain",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = DrovaTurquoiseHover,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                // The restaurant can still pull the order back until the captain has the food.
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("dashboard_cancel_order_${order.id}")
                ) {
                    Text(
                        text = if (isAr) "إلغاء" else "Cancel",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaError
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, DrovaBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DrovaTurquoise,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaTextPrimary,
                    fontSize = 11.sp
                ),
                maxLines = 1
            )
        }
    }
}
