package com.example.presentation.restaurant.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.domain.model.Restaurant
import com.example.domain.model.UserRole
import com.example.presentation.restaurant.ComplaintState
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.ui.theme.*

@Composable
fun RestaurantProfileTab(
    restaurantViewModel: RestaurantViewModel,
    onRoleSwitch: (UserRole) -> Unit,
    onContactUs: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val restaurant by restaurantViewModel.restaurantData.collectAsState()
    val currentUser by restaurantViewModel.currentUser.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    val deliveryOnly by restaurantViewModel.deliveryOnly.collectAsState()
    val complaintState by restaurantViewModel.complaintState.collectAsState()
    var showComplaintDialog by remember { mutableStateOf(false) }
    var showCaptainRequestDialog by remember { mutableStateOf(false) }
    var captainRequestCount by remember { mutableStateOf("1") }
    var captainRequestNotes by remember { mutableStateOf("") }

    if (showEditProfileDialog && restaurant != null) {
        EditStoreProfileDialog(
            restaurant = restaurant!!,
            onSave = { name, desc, addr, phone, hours ->
                restaurantViewModel.updateStoreProfile(name, desc, addr, phone, hours)
                showEditProfileDialog = false
            },
            onDismiss = { showEditProfileDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("restaurant_profile_tab"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Restaurant Header Identity Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DrovaSurface,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            DrovaApprovedMark(size = 48.dp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = restaurant?.nameAr ?: (currentUser?.businessName ?: "مطعم DROVA 6 أكتوبر"),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = DrovaTextPrimary,
                                    fontSize = 18.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${restaurant?.categoryAr ?: "شاورما ومشويات"} · ⭐ ${drovaDigits((restaurant?.rating ?: 4.8).toString())} (${drovaCount(restaurant?.reviewCount ?: 1420)} تقييم)",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
                            )
                        }

                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier.testTag("btn_edit_store_profile")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "تعديل البيانات",
                                tint = DrovaTurquoise
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Contact & Location Rows
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = DrovaTurquoise,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = restaurant?.addressAr ?: "محور 26 يوليو، 6 أكتوبر",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = DrovaTurquoise,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = restaurant?.phone ?: "+20 100 887 9922",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = DrovaTurquoise,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = restaurant?.openingHours ?: "11:00 ص - 02:00 ص (يومياً)",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextPrimary)
                            )
                        }
                    }
                }
            }
        }

        // 2. Active Subscription & Partner Tier Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DrovaSurface,
                border = BorderStroke(1.5.dp, DrovaTurquoise.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = DrovaTurquoise,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = restaurant?.activeSubscriptionTier ?: "DROVA Pro Partner",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaTextPrimary
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DrovaSuccessContainer
                        ) {
                            Text(
                                text = if (isAr) "اشتراك نشط" else "Active",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = DrovaSuccessText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "1000.00 ج.م / شهرياً · موعد التجديد: ${restaurant?.subscriptionRenewalDate ?: "15 سبتمبر 2026"}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DrovaTurquoiseHover,
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Tier Included Benefits
                    val benefits = listOf(
                        "أولوية الظهور للعملاء في نطاق 6 أكتوبر والشيخ زايد وحدائق أكتوبر",
                        "توزيع وتوجيه تلقائي ذكي لأقرب كباتن DROVA",
                        "لوحة تحكم تشغيلية متقدمة وإشعارات حية فورية"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        benefits.forEach { benefit ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = DrovaSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = benefit,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = DrovaTextPrimary,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Delivery preference and operational services
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DrovaSurface,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isAr) "خدمات التشغيل والتسويق" else "Operations & Marketing Services",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DrovaTextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "اطلب دليفري فقط" else "Delivery only",
                                fontWeight = FontWeight.SemiBold,
                                color = DrovaTextPrimary
                            )
                            Text(
                                text = if (isAr) "استخدم DROVA للتوصيل فقط حسب إعدادات التشغيل." else "Use DROVA for delivery-only operations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DrovaTextSecondary
                            )
                        }
                        Switch(
                            checked = deliveryOnly,
                            onCheckedChange = { restaurantViewModel.setDeliveryOnly(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = DrovaPrimary)
                        )
                    }
                    HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
                    DrovaOutlinedButton(
                        text = if (isAr) "طلب تعيين مناديب ثابتة" else "Request dedicated captains",
                        onClick = { showCaptainRequestDialog = true },
                        leadingIcon = Icons.Default.GroupAdd,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "restaurant_dedicated_captains_btn"
                    )
                    Text(
                        text = if (isAr) "التسويق وصناعة المحتوى والإعلانات" else "Marketing, content & advertising",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DrovaTextPrimary
                    )
                    listOf(
                        if (isAr) "طلب تسويق" else "Marketing request",
                        if (isAr) "صناعة محتوى" else "Content creation",
                        if (isAr) "تصوير وإنتاج محتوى" else "Content production",
                        if (isAr) "إعلانات وحملات إعلانية" else "Ads and campaigns"
                    ).forEach { service ->
                        DrovaOutlinedButton(
                            text = service,
                            onClick = onContactUs,
                            leadingIcon = Icons.Default.Campaign,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "restaurant_marketing_${service.hashCode()}"
                        )
                    }
                }
            }
        }

        // 4. Complaints
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DrovaSurface,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isAr) "الشكاوى والاقتراحات" else "Complaints & suggestions",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DrovaTextPrimary
                    )
                    Text(
                        text = if (isAr) "سجّل شكوى في طلب معين أو في المطعم نفسه، والإدارة بترد عليك."
                        else "Raise a complaint about an order or the restaurant itself; the admin team replies.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DrovaTextSecondary
                    )
                    DrovaOutlinedButton(
                        text = if (isAr) "تسجيل شكوى" else "Register a complaint",
                        onClick = {
                            restaurantViewModel.resetComplaintState()
                            showComplaintDialog = true
                        },
                        leadingIcon = Icons.Default.SupportAgent,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "restaurant_complaint_btn"
                    )
                }
            }
        }

        // 5. Language & Settings
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DrovaSurface,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isAr) "إعدادات التطبيق" else "App Settings",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaCharcoal
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "لغة التطبيق (العربية / English)" else "App Language",
                            style = MaterialTheme.typography.bodyMedium.copy(color = DrovaTextPrimary)
                        )
                        DrovaLanguageToggle()
                    }
                }
            }
        }

        // Role switching is intentionally disabled; roles come from verified claims.
        item {
            if (false) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DrovaSurfaceVariant,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isAr) "تبديل الواجهة للتجربة:" else "Preview Role Views:",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaCharcoal
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onRoleSwitch(UserRole.CUSTOMER) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAr) "تطبيق العميل" else "Customer App",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }

                        Button(
                            onClick = { onRoleSwitch(UserRole.CAPTAIN) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DrovaCyanAccent)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsBike,
                                contentDescription = null,
                                tint = DrovaCharcoal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAr) "تطبيق الكابتن" else "Captain App",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaCharcoal
                                )
                            )
                        }
                    }
                }
            }
            }
        }

        // 5. Logout Button
        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("restaurant_logout_action"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DrovaErrorText),
                border = BorderStroke(1.dp, DrovaErrorText.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    tint = DrovaErrorText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isAr) "تسجيل الخروج من حساب المطعم" else "Logout from Partner Account",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showComplaintDialog) {
        RestaurantComplaintDialog(
            complaintState = complaintState,
            onSubmit = { subject, body, orderId ->
                restaurantViewModel.submitComplaint(subject, body, orderId)
            },
            onDismiss = {
                showComplaintDialog = false
                restaurantViewModel.resetComplaintState()
            }
        )
    }

    if (showCaptainRequestDialog) {
        AlertDialog(
            onDismissRequest = { showCaptainRequestDialog = false },
            title = { Text(if (isAr) "طلب تعيين مناديب ثابتة" else "Request dedicated captains") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = captainRequestCount,
                        onValueChange = { captainRequestCount = it.filter(Char::isDigit).take(2) },
                        label = { Text(if (isAr) "عدد الكباتن" else "Number of captains") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = captainRequestNotes,
                        onValueChange = { captainRequestNotes = it },
                        label = { Text(if (isAr) "ملاحظات المطعم" else "Restaurant notes") },
                        minLines = 3
                    )
                    Text(
                        text = if (isAr) "تم تجهيز الطلب. سيتم إرساله للإدارة عند توفر تكامل الخادم." else "The request is ready and will be sent when server integration is available.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DrovaTextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showCaptainRequestDialog = false }) {
                    Text(if (isAr) "حفظ الطلب" else "Save request")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCaptainRequestDialog = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun EditStoreProfileDialog(
    restaurant: Restaurant,
    onSave: (String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    var nameAr by remember { mutableStateOf(restaurant.nameAr) }
    var descriptionAr by remember { mutableStateOf(restaurant.descriptionAr) }
    var addressAr by remember { mutableStateOf(restaurant.addressAr) }
    var phone by remember { mutableStateOf(restaurant.phone) }
    var openingHours by remember { mutableStateOf(restaurant.openingHours) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isAr) "تعديل بيانات المطعم" else "Edit Restaurant Profile",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text("اسم المطعم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = addressAr,
                    onValueChange = { addressAr = it },
                    label = { Text("العنوان التفصيلي") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = openingHours,
                    onValueChange = { openingHours = it },
                    label = { Text("ساعات العمل") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descriptionAr,
                    onValueChange = { descriptionAr = it },
                    label = { Text("نبذة عن المطعم") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(nameAr, descriptionAr, addressAr, phone, openingHours)
                },
                colors = ButtonDefaults.buttonColors(containerColor = DrovaTurquoise)
            ) {
                Text(if (isAr) "حفظ التعديلات" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "إلغاء" else "Cancel")
            }
        },
        containerColor = DrovaSurface
    )
}

@Composable
private fun RestaurantComplaintDialog(
    complaintState: ComplaintState,
    onSubmit: (subject: String, body: String, orderId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var orderId by remember { mutableStateOf("") }
    val sending = complaintState is ComplaintState.Sending
    val sent = complaintState is ComplaintState.Sent

    AlertDialog(
        onDismissRequest = { if (!sending) onDismiss() },
        title = { Text(if (isAr) "تسجيل شكوى" else "Register a complaint", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (sent) {
                    Text(
                        text = if (isAr) "تم تسجيل الشكوى. الإدارة هترد عليك." else "Complaint registered. The admin team will reply.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaSuccessText
                        )
                    )
                } else {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text(if (isAr) "موضوع الشكوى" else "Subject") },
                        singleLine = true,
                        enabled = !sending,
                        modifier = Modifier.fillMaxWidth().testTag("complaint_subject")
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text(if (isAr) "تفاصيل الشكوى" else "Details") },
                        minLines = 3,
                        enabled = !sending,
                        modifier = Modifier.fillMaxWidth().testTag("complaint_body")
                    )
                    OutlinedTextField(
                        value = orderId,
                        onValueChange = { orderId = it },
                        label = { Text(if (isAr) "رقم الطلب (اختياري)" else "Order number (optional)") },
                        singleLine = true,
                        enabled = !sending,
                        modifier = Modifier.fillMaxWidth().testTag("complaint_order")
                    )
                    if (complaintState is ComplaintState.Error) {
                        Text(
                            text = complaintState.message,
                            style = MaterialTheme.typography.bodySmall.copy(color = DrovaErrorText)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (sent) {
                TextButton(onClick = onDismiss) { Text(if (isAr) "تمام" else "Done") }
            } else {
                TextButton(
                    enabled = !sending,
                    onClick = { onSubmit(subject, body, orderId) }
                ) { Text(if (sending) (if (isAr) "جارٍ الإرسال…" else "Sending…") else (if (isAr) "إرسال الشكوى" else "Send")) }
            }
        },
        dismissButton = {
            if (!sent) {
                TextButton(enabled = !sending, onClick = onDismiss) { Text(if (isAr) "إلغاء" else "Cancel") }
            }
        }
    )
}
