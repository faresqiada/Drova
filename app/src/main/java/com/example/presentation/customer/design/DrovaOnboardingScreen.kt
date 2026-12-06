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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaSecondaryButton
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

data class OnboardingPage(val title: String, val subtitle: String, val emoji: String)

val DrovaOnboardingPages = listOf(
    OnboardingPage("بقالة طازة كل يوم", "خضار وفاكهة بتوصل من السوق على بيتك في نفس اليوم", "\uD83E\uDD66"),
    OnboardingPage("توصيل سريع", "أوردرك يوصلك في أقل من نص ساعة من أقرب فرع ليك", "\uD83D\uDEF5"),
    OnboardingPage("توفير حقيقي", "عروض وخصومات على كل طلب.. وفلوسك تفضل في جيبك", "\uD83D\uDCB0")
)

/** 2 - Onboarding (three slides) */
@Composable
fun DrovaOnboardingScreen(
    page: Int = 0,
    modifier: Modifier = Modifier,
    onNext: () -> Unit = {},
    onSkip: () -> Unit = {}
) {
    val data = DrovaOnboardingPages[page.coerceIn(0, 2)]
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .padding(horizontal = DrovaSpace.screen, vertical = DrovaSpace.xl)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("تخطي", style = DrovaText.small.copy(color = DrovaColors.Purple), modifier = Modifier.padding(DrovaSpace.sm))
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaPhoto(modifier = Modifier.fillMaxWidth().height(300.dp), emoji = data.emoji)
        Spacer(Modifier.height(DrovaSpace.xxl))
        Text(data.title, style = DrovaText.title, textAlign = TextAlign.Start)
        Spacer(Modifier.height(DrovaSpace.md))
        Text(data.subtitle, style = DrovaText.body.copy(color = DrovaColors.TextMuted))
        Spacer(Modifier.height(DrovaSpace.xxl))
        Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
            repeat(3) { index ->
                Box(
                    Modifier
                        .height(6.dp)
                        .size(width = if (index == page) 26.dp else 8.dp, height = 6.dp)
                        .clip(CircleShape)
                        .background(if (index == page) DrovaColors.Purple else DrovaColors.Divider)
                )
            }
        }
        Spacer(Modifier.weight(1f))
        DrovaPrimaryButton(if (page == 2) "يلا نبدأ" else "التالي", onClick = onNext)
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaSecondaryButton("عندي حساب بالفعل", onClick = onSkip)
        Spacer(Modifier.height(DrovaSpace.sm))
    }
}
