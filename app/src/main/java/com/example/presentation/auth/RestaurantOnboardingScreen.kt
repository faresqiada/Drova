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
 * The restaurant's profile, shown once after signing in with Google. A restaurant enters its
 * dashboard immediately after this screen; there is no approval step.
 */
@Composable
fun RestaurantOnboardingScreen(
    authViewModel: AuthViewModel,
    onProfileSaved: (UserRole) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by authViewModel.uiState.collectAsState()
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val focusManager = LocalFocusManager.current

    var businessName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var instagram by remember { mutableStateOf("") }
    var facebook by remember { mutableStateOf("") }
    var tiktok by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState) {
        val state = uiState
        if (state is AuthUiState.Success) onProfileSaved(state.user.role)
    }

    fun save() {
        focusManager.clearFocus()
        error = when {
            businessName.isBlank() -> if (isAr) "اكتب اسم المطعم" else "Enter the restaurant name"
            phone.isBlank() -> if (isAr) "اكتب رقم الموبايل" else "Enter the phone number"
            address.length < 8 -> if (isAr) "اكتب عنوان المطعم بالتفصيل" else "Enter the restaurant address"
            else -> null
        }
        if (error == null) {
            authViewModel.saveRestaurantProfile(businessName, phone, address, instagram, facebook, tiktok)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drovaPageGradient()
            .testTag("restaurant_onboarding_screen"),
        topBar = {
            DrovaTopBar(
                title = if (isAr) "بيانات المطعم" else "Restaurant Details",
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
                text = if (isAr) "افتح مطعمك في دروفا" else "Open your restaurant on DROVA",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isAr)
                    "املأ بيانات المطعم وصفحاته، وتدخل على لوحتك على طول من غير انتظار موافقة."
                else
                    "Fill in the restaurant details and pages; you go straight to your dashboard, with no approval wait.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DrovaTextSecondary,
                    fontSize = 13.sp
                )
            )
            Spacer(modifier = Modifier.height(20.dp))

            DrovaTextField(
                value = businessName,
                onValueChange = { businessName = it },
                label = if (isAr) "اسم المطعم" else "Restaurant name",
                testTag = "restaurant_name"
            )
            Spacer(modifier = Modifier.height(14.dp))
            DrovaTextField(
                value = phone,
                onValueChange = { phone = it },
                label = if (isAr) "رقم الموبايل" else "Mobile number",
                placeholder = "01xxxxxxxxx",
                testTag = "restaurant_phone"
            )
            Spacer(modifier = Modifier.height(14.dp))
            DrovaTextField(
                value = address,
                onValueChange = { address = it },
                label = if (isAr) "عنوان المطعم" else "Restaurant address",
                placeholder = if (isAr) "المدينة، الشارع، رقم المبنى" else "City, street, building",
                testTag = "restaurant_address"
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = if (isAr) "صفحات السوشيال" else "Social pages",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaTextSecondary,
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            DrovaTextField(
                value = instagram,
                onValueChange = { instagram = it },
                label = "Instagram",
                placeholder = "@yourpage",
                testTag = "restaurant_instagram"
            )
            Spacer(modifier = Modifier.height(12.dp))
            DrovaTextField(
                value = facebook,
                onValueChange = { facebook = it },
                label = "Facebook",
                placeholder = if (isAr) "رابط الصفحة" else "Page link",
                testTag = "restaurant_facebook"
            )
            Spacer(modifier = Modifier.height(12.dp))
            DrovaTextField(
                value = tiktok,
                onValueChange = { tiktok = it },
                label = "TikTok",
                placeholder = "@yourpage",
                testTag = "restaurant_tiktok"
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
                text = if (isAr) "افتح المطعم" else "Open the restaurant",
                onClick = { save() },
                isLoading = uiState is AuthUiState.Loading,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                testTag = "restaurant_onboarding_submit"
            )
        }
    }
}
