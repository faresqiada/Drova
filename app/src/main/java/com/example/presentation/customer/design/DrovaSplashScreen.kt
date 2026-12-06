package com.example.presentation.customer.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.PoppinsFamily

/** 1 - Splash */
@Composable
fun DrovaSplashScreen(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.Lemon)
                )
                Box(
                    Modifier
                        .size(26.dp)
                        .offset(x = 26.dp, y = (-30).dp)
                        .clip(CircleShape)
                        .background(DrovaColors.Olive)
                )
            }
            Spacer(Modifier.height(DrovaSpace.xxl))
            Text(
                "DROVA",
                style = DrovaText.title.copy(fontFamily = PoppinsFamily, fontSize = 34.sp, color = DrovaColors.Purple)
            )
            Spacer(Modifier.height(DrovaSpace.sm))
            Text(
                "أكل البيت.. لحد باب البيت",
                style = DrovaText.body.copy(color = DrovaColors.TextMuted),
                textAlign = TextAlign.Center
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(DrovaColors.Background)
                .height(70.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("من دروفا.. بألف هنا", style = DrovaText.caption)
        }
    }
}
