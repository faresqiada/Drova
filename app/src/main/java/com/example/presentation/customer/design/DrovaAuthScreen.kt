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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaDivider
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaSecondaryButton
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTextField
import com.example.ui.drova.PoppinsFamily

/** 3 - Login / Registration */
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
            .padding(horizontal = DrovaSpace.screen, vertical = DrovaSpace.xxl)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(DrovaColors.Lemon),
                contentAlignment = Alignment.Center
            ) { Text("D", style = DrovaText.h6.copy(fontFamily = PoppinsFamily, color = DrovaColors.Purple)) }
            Spacer(Modifier.size(DrovaSpace.md))
            Text("DROVA", style = DrovaText.h6.copy(fontFamily = PoppinsFamily, fontSize = 22.sp, color = DrovaColors.Purple))
        }
        Spacer(Modifier.height(DrovaSpace.xxl))
        Text(if (register) "اعمل حساب جديد" else "أهلاً بيك تاني", style = DrovaText.title)
        Spacer(Modifier.height(DrovaSpace.xs))
        Text(
            if (register) "دقيقة واحدة وتقدر تطلب من أي مطعم" else "ادخل رقمك وكلمة السر وكمّل طلبك",
            style = DrovaText.body.copy(color = DrovaColors.TextMuted)
        )
        Spacer(Modifier.height(DrovaSpace.xxl))
        if (register) {
            DrovaTextField("", label = "الاسم", placeholder = "اسمك الكامل")
            Spacer(Modifier.height(DrovaSpace.lg))
        }
        DrovaTextField(
            phone,
            label = "رقم الموبايل",
            placeholder = "01xxxxxxxxx",
            leadingIcon = Icons.Filled.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaTextField(
            password,
            label = "كلمة السر",
            placeholder = "••••••••",
            leadingIcon = Icons.Filled.Lock
        )
        Spacer(Modifier.height(DrovaSpace.md))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("نسيت كلمة السر؟", style = DrovaText.small.copy(color = DrovaColors.Purple))
        }
        Spacer(Modifier.height(DrovaSpace.xl))
        DrovaPrimaryButton(if (register) "إنشاء الحساب" else "دخول", onClick = onSubmit)
        Spacer(Modifier.height(DrovaSpace.lg))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { DrovaDivider() }
            Text("  أو  ", style = DrovaText.caption)
            Box(Modifier.weight(1f)) { DrovaDivider() }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaSecondaryButton(if (register) "عندي حساب.. دخول" else "حساب جديد", onClick = onSwitchMode)
        Spacer(Modifier.height(DrovaSpace.xl))
        Text(
            "بالمتابعة أنت موافق على الشروط وسياسة الخصوصية",
            style = DrovaText.caption,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
