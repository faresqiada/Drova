package com.example.presentation.customer.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaText

/** Splash from the board: the mark centred with the DROVA wordmark under it. */
@Composable
fun DrovaSplashScreen(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().background(DrovaColors.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(88.dp).background(DrovaColors.Lemon, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("D", style = DrovaText.title.copy(color = DrovaColors.Purple))
            }
            Spacer(Modifier.height(14.dp))
            Text("DROVA", style = DrovaText.h5)
        }
    }
}
