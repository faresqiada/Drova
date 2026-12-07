package com.example.presentation.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.ui.theme.*

/**
 * Captain sign-up: the account, the phone number and the three documents the review needs
 * (ID card, driver licence, vehicle licence). Nothing here grants captain access; the profile is
 * written in the waiting state and the review approves it.
 */
@Composable
fun CaptainApplicationScreen(
    authViewModel: AuthViewModel,
    onSubmitted: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by authViewModel.uiState.collectAsState()
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var nationalId by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("دراجة نارية (موتوسكيل)") }
    var cardPhoto by remember { mutableStateOf<Uri?>(null) }
    var driverLicensePhoto by remember { mutableStateOf<Uri?>(null) }
    var vehicleLicensePhoto by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    // An account that is already signed in (Google, or a test account) only supplies the details
    // and the documents; a brand-new captain also chooses the email and the password here.
    val alreadySignedIn = remember { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.PendingApproval) onSubmitted()
    }

    val cardPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { cardPhoto = it }
    val licensePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { driverLicensePhoto = it }
    val vehiclePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { vehicleLicensePhoto = it }

    fun submit() {
        focusManager.clearFocus()
        error = when {
            !alreadySignedIn && !email.contains("@") -> if (isAr) "اكتب بريد إلكتروني صحيح" else "Enter a valid email"
            !alreadySignedIn && password.length < 6 -> if (isAr) "كلمة المرور ٦ رموز على الأقل" else "Password needs at least 6 characters"
            fullName.isBlank() -> if (isAr) "اكتب اسمك" else "Enter your name"
            phone.isBlank() -> if (isAr) "اكتب رقم الموبايل" else "Enter your phone number"
            nationalId.isBlank() -> if (isAr) "اكتب الرقم القومي" else "Enter the national ID"
            cardPhoto == null -> if (isAr) "ضيف صورة البطاقة" else "Add the ID card photo"
            driverLicensePhoto == null -> if (isAr) "ضيف صورة رخصة القيادة" else "Add the driver licence photo"
            vehicleLicensePhoto == null -> if (isAr) "ضيف صورة رخصة المركبة" else "Add the vehicle licence photo"
            else -> null
        }
        val card = cardPhoto
        val license = driverLicensePhoto
        val vehicle = vehicleLicensePhoto
        if (error == null && card != null && license != null && vehicle != null) {
            val signedIn = alreadySignedIn
            scope.launch {
                val cardData = withContext(Dispatchers.IO) { ImageCompressor.compressToBase64(context, card) }
                val licenseData = withContext(Dispatchers.IO) { ImageCompressor.compressToBase64(context, license) }
                val vehicleData = withContext(Dispatchers.IO) { ImageCompressor.compressToBase64(context, vehicle) }
                if (cardData == null || licenseData == null || vehicleData == null) {
                    error = if (isAr) "تعذر قراءة الصور. جرّب صور تانية." else "Could not read the photos. Please pick them again."
                    return@launch
                }
                if (signedIn) {
                    authViewModel.submitCaptainDocuments(
                        fullName = fullName,
                        phone = phone,
                        nationalId = nationalId,
                        vehicleType = vehicleType,
                        cardPhotoBase64 = cardData,
                        driverLicensePhotoBase64 = licenseData,
                        vehicleLicensePhotoBase64 = vehicleData
                    )
                } else {
                    authViewModel.registerCaptainWithDocuments(
                        email = email,
                        password = password,
                        fullName = fullName,
                        phone = phone,
                        nationalId = nationalId,
                        vehicleType = vehicleType,
                        cardPhotoBase64 = cardData,
                        driverLicensePhotoBase64 = licenseData,
                        vehicleLicensePhotoBase64 = vehicleData
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drovaPageGradient()
            .testTag("captain_application_screen"),
        topBar = {
            DrovaTopBar(
                title = if (isAr) "تسجيل كابتن" else "Captain Sign-up",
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
                text = if (isAr) "بياناتك ومستنداتك" else "Your details and documents",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaTextPrimary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isAr)
                    "هنراجع البطاقة والرخصتين، وبعد الموافقة هيتفتح حسابك وتقدر تشتغل."
                else
                    "We review the card and the two licences. After approval your account opens and you can start.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DrovaTextSecondary,
                    fontSize = 13.sp
                )
            )
            Spacer(modifier = Modifier.height(20.dp))

            if (!alreadySignedIn) {
                DrovaTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = if (isAr) "البريد الإلكتروني" else "Email",
                    testTag = "captain_email"
                )
                Spacer(modifier = Modifier.height(14.dp))
                DrovaTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = if (isAr) "كلمة المرور" else "Password",
                    isPassword = true,
                    testTag = "captain_password"
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
            DrovaTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = if (isAr) "الاسم بالكامل" else "Full name",
                testTag = "captain_name"
            )
            Spacer(modifier = Modifier.height(14.dp))
            DrovaTextField(
                value = phone,
                onValueChange = { phone = it },
                label = if (isAr) "رقم الموبايل" else "Mobile number",
                placeholder = "01xxxxxxxxx",
                testTag = "captain_phone"
            )
            Spacer(modifier = Modifier.height(14.dp))
            DrovaTextField(
                value = nationalId,
                onValueChange = { nationalId = it },
                label = if (isAr) "الرقم القومي (١٤ رقم)" else "National ID (14 digits)",
                testTag = "captain_national_id"
            )
            Spacer(modifier = Modifier.height(14.dp))
            DrovaTextField(
                value = vehicleType,
                onValueChange = { vehicleType = it },
                label = if (isAr) "نوع وسيلة التوصيل" else "Vehicle type",
                testTag = "captain_vehicle"
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = if (isAr) "المستندات" else "Documents",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaTextSecondary,
                    fontSize = 11.sp
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            PhotoField(
                label = if (isAr) "صورة البطاقة" else "ID card photo",
                picked = cardPhoto,
                isAr = isAr,
                testTag = "captain_card_photo",
                onClick = { cardPicker.launch("image/*") }
            )
            Spacer(modifier = Modifier.height(10.dp))
            PhotoField(
                label = if (isAr) "رخصة القيادة" else "Driver licence",
                picked = driverLicensePhoto,
                isAr = isAr,
                testTag = "captain_driver_license_photo",
                onClick = { licensePicker.launch("image/*") }
            )
            Spacer(modifier = Modifier.height(10.dp))
            PhotoField(
                label = if (isAr) "رخصة المركبة" else "Vehicle licence",
                picked = vehicleLicensePhoto,
                isAr = isAr,
                testTag = "captain_vehicle_license_photo",
                onClick = { vehiclePicker.launch("image/*") }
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
                text = if (isAr) "إرسال الطلب للمراجعة" else "Submit for review",
                onClick = { submit() },
                isLoading = uiState is AuthUiState.Loading,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                testTag = "captain_submit"
            )
        }
    }
}

@Composable
private fun PhotoField(
    label: String,
    picked: Uri?,
    isAr: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, if (picked == null) DrovaBorder else DrovaTurquoise)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.AddAPhoto,
                contentDescription = null,
                tint = if (picked == null) DrovaTextMuted else DrovaTurquoise
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaTextPrimary,
                        fontSize = 13.sp
                    )
                )
                Text(
                    text = when {
                        picked != null -> if (isAr) "تم اختيار الصورة" else "Photo selected"
                        else -> if (isAr) "اضغط لاختيار صورة" else "Tap to choose a photo"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (picked == null) DrovaTextMuted else DrovaTurquoise,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Start
                    )
                )
            }
        }
    }
}
