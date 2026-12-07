package com.example.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.ui.theme.*

/** Shown to a captain whose application is still under review. */
@Composable
fun CaptainPendingScreen(
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drovaPageGradient()
            .testTag("captain_pending_screen"),
        topBar = { DrovaTopBar(title = if (isAr) "طلبك" else "Your application") },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.HourglassTop,
                contentDescription = null,
                tint = DrovaTurquoise,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = if (isAr) "طلبك تحت المراجعة" else "Your application is under review",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DrovaTextPrimary
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isAr)
                    "وصلتنا بياناتك وصور المستندات. بعد الموافقة هيوصلك إيميل تفعيل، وبعدها تقدر تسجل دخول وتشتغل."
                else
                    "We received your details and documents. After approval you get an activation email, then you can sign in and start.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DrovaTextSecondary,
                    fontSize = 14.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(26.dp))
            DrovaOutlinedButton(
                text = if (isAr) "رجوع لتسجيل الدخول" else "Back to sign in",
                onClick = onBackToLogin,
                testTag = "captain_pending_back"
            )
        }
    }
}
