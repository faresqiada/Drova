package com.example.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.UserRole
import kotlinx.coroutines.delay
import com.example.core.designsystem.*
import com.example.ui.theme.*

/** Shown to a captain whose application is still under review. */
@Composable
fun CaptainPendingScreen(
    authViewModel: AuthViewModel,
    onApproved: (UserRole) -> Unit,
    onRejected: (String) -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val uiState by authViewModel.uiState.collectAsState()

    // The approval happens on the admin's side. The waiting screen re-reads the applicant's own
    // profile, so the decision shows up here without anyone sending anything.
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            authViewModel.refreshApplicationState()
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is AuthUiState.Success -> onApproved(state.user.role)
            is AuthUiState.ApplicationRejected -> onRejected(state.messageAr)
            else -> Unit
        }
    }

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
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isAr) "بنحدّث حالة طلبك تلقائياً." else "Your application status updates by itself.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = DrovaTextMuted,
                    fontSize = 11.sp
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
