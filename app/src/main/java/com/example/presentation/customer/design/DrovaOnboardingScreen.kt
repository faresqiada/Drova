package com.example.presentation.customer.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.drovaDeliveryWindow
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

data class OnboardingPage(val title: String, val subtitle: String, val photo: Int)

/** Onboarding from the board: photo, heading, subtitle, dots and the lemon pill. */
@Composable
fun DrovaOnboardingScreen(
    page: Int = 0,
    modifier: Modifier = Modifier,
    onNext: () -> Unit = {},
    onSkip: () -> Unit = {}
) {
    val pages = listOf(
        OnboardingPage("بقالة طازة\nعلى بابك", "اختار من آلاف الأصناف الطازة ووصلها في نفس اليوم.", R.drawable.photo_veg),
        OnboardingPage("توصيل سريع\n${drovaDeliveryWindow(20)}", "كباتننا بيوصلوا الطلب سخن وطازة لحد باب البيت.", R.drawable.photo_dish1),
        OnboardingPage("وفّر أكتر\nمع كل طلب", "عروض وخصومات كل يوم على الأصناف اللي بتحبها.", R.drawable.photo_apples)
    )
    val data = pages[page.coerceIn(0, pages.lastIndex)]
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Row(Modifier.fillMaxWidth().padding(DrovaSpace.lg), horizontalArrangement = Arrangement.End) {
            Text("تخطي", style = DrovaText.bodyStrong.copy(color = DrovaColors.TextMuted))
        }
        Box(Modifier.weight(1f).padding(horizontal = DrovaSpace.lg)) {
            DrovaPhoto(
                modifier = Modifier.fillMaxSize(),
                photoRes = data.photo,
                shape = RoundedCornerShape(DrovaRadius.xl)
            )
        }
        Column(Modifier.padding(DrovaSpace.xl)) {
            Text(data.title, style = DrovaText.title.copy(fontSize = 30.sp2()))
            Spacer(Modifier.height(DrovaSpace.sm))
            Text(data.subtitle, style = DrovaText.body.copy(color = DrovaColors.TextMuted))
            Spacer(Modifier.height(DrovaSpace.lg))
            Row(verticalAlignment = Alignment.CenterVertically) {
                pages.indices.forEach { i ->
                    Box(
                        Modifier
                            .padding(end = DrovaSpace.xs)
                            .size(width = if (i == page) 22.dp else 8.dp, height = 8.dp)
                            .background(
                                if (i == page) DrovaColors.Purple else DrovaColors.Divider,
                                CircleShape
                            )
                    )
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))
            Surface(
                shape = RoundedCornerShape(DrovaRadius.pill),
                color = DrovaColors.Lemon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext
            ) {
                Text(
                    "يلا بينا",
                    style = DrovaText.button.copy(color = DrovaColors.Purple),
                    modifier = Modifier.padding(vertical = DrovaSpace.md),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

private fun Int.sp2() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
