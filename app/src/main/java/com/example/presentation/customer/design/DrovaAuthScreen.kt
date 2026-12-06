package com.example.presentation.customer.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTextField

/** Login from the board: logo, tagline, email and password, dark pill, Google pill. */
@Composable
fun DrovaAuthScreen(
    register: Boolean = false,
    phone: String = "",
    password: String = "",
    modifier: Modifier = Modifier,
    onSubmit: () -> Unit = {},
    onSwitchMode: () -> Unit = {}
) {
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DrovaSpace.xl)
    ) {
        Spacer(Modifier.height(56.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(56.dp).background(DrovaColors.Lemon, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("D", style = DrovaText.h5.copy(color = DrovaColors.Purple))
            }
            Spacer(Modifier.height(DrovaSpace.sm))
            Text("DROVA", style = DrovaText.h5.copy(fontSize = 24.sp2()))
            Text("طلباتك على بابك", style = DrovaText.caption)
        }
        Spacer(Modifier.height(DrovaSpace.xxl))
        DrovaTextField(value = phone, label = "الإيميل أو الموبايل", modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaTextField(value = password, label = "كلمة السر", modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(DrovaSpace.sm))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
            Text("نسيت كلمة السر؟", style = DrovaText.caption)
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        Surface(
            shape = RoundedCornerShape(DrovaRadius.pill),
            color = DrovaColors.Purple,
            modifier = Modifier.fillMaxWidth(),
            onClick = onSubmit
        ) {
            Text(
                if (register) "سجل حساب" else "دخول",
                style = DrovaText.button.copy(color = DrovaColors.White),
                modifier = Modifier.padding(vertical = DrovaSpace.md),
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(DrovaSpace.md))
        Surface(
            shape = RoundedCornerShape(DrovaRadius.pill),
            color = DrovaColors.White,
            border = BorderStroke(1.dp, DrovaColors.Divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "كمّل بحساب جوجل",
                style = DrovaText.button.copy(color = DrovaColors.Ink),
                modifier = Modifier.padding(vertical = DrovaSpace.md),
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(DrovaSpace.xl))
        Text(
            if (register) "عندك حساب؟ سجل دخول" else "معندكش حساب؟ سجل حساب جديد",
            style = DrovaText.caption.copy(color = DrovaColors.Purple),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(DrovaSpace.xxl))
    }
}

private fun Int.sp2() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)
