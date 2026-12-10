package com.example.presentation.customer.profile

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.DrovaLanguageManager
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemDivider
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemType
import com.example.core.designsystem.drovaLocalizeDigits
import com.example.core.designsystem.drovaPhone
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.presentation.customer.CustomerViewModel

@Composable
fun CustomerProfileScreen(
    user: User?,
    viewModel: CustomerViewModel,
    onSwitchRole: (UserRole) -> Unit,
    onContactUs: () -> Unit,
    onFeedback: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val savedAddresses by viewModel.savedAddresses.collectAsState()
    val selectedPaymentMethod by viewModel.selectedPaymentMethod.collectAsState()
    var showAddAddressDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GemColor.Page)
            .testTag("customer_profile_screen"),
        contentPadding = PaddingValues(
            start = GemSize.screenPad,
            end = GemSize.screenPad,
            top = 4.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "الحساب",
                style = GemType.screenTitle,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            )
        }

        item {
            GemCard(padding = PaddingValues(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(GemColor.Teal),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (user?.fullName?.take(1) ?: "ع"),
                            style = GemType.cardTitle.copy(fontSize = 22.sp, color = GemColor.Text)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = user?.fullName ?: "مستخدم دروفا",
                            style = GemType.cardTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = drovaPhone(user?.phone ?: ""),
                            style = GemType.small.copy(
                                fontSize = 12.sp,
                                textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.dp, GemColor.Border, CircleShape)
                            .clickable { onSwitchRole(user?.role ?: UserRole.CUSTOMER) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "تعديل",
                            tint = GemColor.Muted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }

        item {
            GemCard(padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                Text("عناويني", style = GemType.small, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                savedAddresses.forEach { address ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = GemColor.Lime,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = drovaLocalizeDigits(
                                address.detailedAddressAr + " — " + address.districtAr
                            ),
                            style = GemType.body.copy(fontSize = 13.sp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                GemDivider()
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, GemColor.Border, RoundedCornerShape(50))
                        .clickable { showAddAddressDialog = true }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = GemColor.Text,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("إضافة عنوان", style = GemType.bodyStrong)
                }
            }
        }

        item {
            GemCard(padding = PaddingValues(0.dp)) {
                SettingsRow(
                    icon = Icons.Filled.Language,
                    label = "اللغة",
                    value = DrovaLanguageManager.currentLanguage.labelAr,
                    testTag = "profile_language_row",
                    onClick = { DrovaLanguageManager.toggleLanguage() }
                )
                GemDivider()
                SettingsRow(
                    icon = Icons.Filled.Notifications,
                    label = "الإشعارات",
                    value = "مفعّلة",
                    testTag = "profile_notifications_row",
                    onClick = null
                )
                GemDivider()
                SettingsRow(
                    icon = Icons.Filled.CreditCard,
                    label = "طريقة الدفع",
                    value = if (selectedPaymentMethod.isElectronic) "إلكتروني" else "كاش",
                    testTag = "profile_payment_row",
                    onClick = null
                )
                GemDivider()
                SettingsRow(
                    icon = Icons.Filled.SwapHoriz,
                    label = "تحويل نوع الحساب",
                    value = "",
                    testTag = "profile_switch_role_row",
                    onClick = { onSwitchRole(user?.role ?: UserRole.CUSTOMER) }
                )
                GemDivider()
                SettingsRow(
                    icon = Icons.Outlined.RateReview,
                    label = "رأيك في التطبيق",
                    value = "",
                    testTag = "profile_feedback_row",
                    onClick = onFeedback
                )
            }
        }

        item {
            GemCard(padding = PaddingValues(0.dp)) {
                SettingsRow(
                    icon = Icons.Filled.SupportAgent,
                    label = "كلمنا",
                    value = "",
                    iconTint = GemColor.Lime,
                    testTag = "profile_contact_row",
                    onClick = onContactUs
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(50))
                    .border(1.dp, GemColor.Border, RoundedCornerShape(50))
                    .clickable(onClick = onLogout)
                    .testTag("profile_logout_btn"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = null,
                    tint = GemColor.Text,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("تسجيل الخروج", style = GemType.button.copy(color = GemColor.Text))
            }
        }
    }

    if (showAddAddressDialog) {
        AddAddressSheet(
            onDismiss = { showAddAddressDialog = false },
            onConfirm = { label, district, details ->
                viewModel.addNewAddress(label, district, details)
                showAddAddressDialog = false
            }
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    value: String,
    testTag: String,
    iconTint: androidx.compose.ui.graphics.Color = GemColor.Muted,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag(testTag)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, style = GemType.bodyStrong.copy(fontSize = 14.sp), modifier = Modifier.weight(1f))
        if (value.isNotBlank()) {
            Text(value, style = GemType.small.copy(fontSize = 12.sp))
            Spacer(Modifier.width(6.dp))
        }
        if (onClick != null) {
            // RTL: the row opens forward, and forward is to the left.
            Icon(
                imageVector = Icons.Filled.ChevronLeft,
                contentDescription = null,
                tint = GemColor.Muted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AddAddressSheet(
    onDismiss: () -> Unit,
    onConfirm: (label: String, district: String, details: String) -> Unit
) {
    var label by remember { mutableStateOf("البيت") }
    var district by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GemColor.Card,
        title = { Text("عنوان جديد", style = GemType.cardTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AddressField(label, "الاسم (البيت، الشغل...)") { label = it }
                AddressField(district, "المنطقة") { district = it }
                AddressField(details, "العنوان بالتفصيل") { details = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(label, district, details) }) {
                Text("حفظ", style = GemType.bodyStrong.copy(color = GemColor.Lime))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", style = GemType.bodyStrong.copy(color = GemColor.Muted))
            }
        }
    )
}

@Composable
private fun AddressField(value: String, placeholder: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, style = GemType.small) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GemColor.Lime,
            unfocusedBorderColor = GemColor.Border,
            focusedContainerColor = GemColor.Chip,
            unfocusedContainerColor = GemColor.Chip,
            focusedTextColor = GemColor.Text,
            unfocusedTextColor = GemColor.Text,
            cursorColor = GemColor.Lime
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
