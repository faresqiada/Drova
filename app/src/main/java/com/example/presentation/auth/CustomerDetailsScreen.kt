package com.example.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.domain.model.UserRole
import com.example.ui.theme.*

/**
 * The customer's profile, shown once after signing in with Google before the app opens.
 * Collects the name, the phone and the full address the orders will be delivered to.
 */
@Composable
fun CustomerDetailsScreen(
    authViewModel: AuthViewModel,
    onProfileSaved: (UserRole) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by authViewModel.uiState.collectAsState()
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val focusManager = LocalFocusManager.current

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is AuthUiState.Success) onProfileSaved(state.user.role)
    }

    fun save() {
        focusManager.clearFocus()
        error = when {
            fullName.isBlank() -> if (isAr) "اكتب اسمك" else "Enter your name"
            phone.isBlank() -> if (isAr) "اكتب رقم الموبايل" else "Enter your phone number"
            address.length < 8 -> if (isAr) "اكتب العنوان بالتفصيل" else "Enter your full address"
            else -> null
        }
        if (error == null) authViewModel.saveCustomerProfile(fullName, phone, address)
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drovaPageGradient()
            .testTag("customer_profile_screen"),
        topBar = {
            DrovaTopBar(
                title = if (isAr) "بياناتك" else "Your Details",
                onBackClick = onBackClick
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = if (isAr) "كمّل بياناتك عشان نوصّل طلبك" else "Complete your details so we can deliver your orders",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isAr)
                    "الاسم ورقم الموبايل والعنوان بالتفصيل — العنوان ده اللي الكابتن هيوصّل عليه."
                else
                    "Name, phone and full address. This is the address the captain delivers to.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DrovaTextSecondary,
                    fontSize = 13.sp
                )
            )
            Spacer(modifier = Modifier.height(20.dp))

            DrovaTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = if (isAr) "الاسم بالكامل" else "Full name",
                placeholder = if (isAr) "مثال: فارس فارس" else "e.g. Fares Fares",
                testTag = "customer_profile_name"
            )
            Spacer(modifier = Modifier.height(14.dp))
            DrovaTextField(
                value = phone,
                onValueChange = { phone = it },
                label = if (isAr) "رقم الموبايل" else "Mobile number",
                placeholder = "01xxxxxxxxx",
                testTag = "customer_profile_phone"
            )
            Spacer(modifier = Modifier.height(14.dp))
            DrovaTextField(
                value = address,
                onValueChange = { address = it },
                label = if (isAr) "العنوان بالتفصيل" else "Full address",
                placeholder = if (isAr) "المدينة، الشارع، رقم العمارة، الدور، علامة مميزة" else "City, street, building, floor, landmark",
                testTag = "customer_profile_address"
            )

            error?.let {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall.copy(color = DrovaError, fontSize = 12.sp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            DrovaSecondaryButton(
                text = if (isAr) "حفظ والدخول" else "Save and continue",
                onClick = { save() },
                isLoading = uiState is AuthUiState.Loading,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                testTag = "customer_profile_submit"
            )
        }
    }
}
