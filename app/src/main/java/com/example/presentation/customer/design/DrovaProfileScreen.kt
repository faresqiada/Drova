package com.example.presentation.customer.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Profile from the board: avatar, name, edit pill, then the settings rows. */
@Composable
fun DrovaProfileScreen(
    modifier: Modifier = Modifier,
    name: String = "",
    phone: String = ""
) {
    // Shows whoever is signed in. Previews pass stand-in values, never a real person's details.
    val displayName = name.ifBlank { "اسم المستخدم" }
    val displayPhone = phone.ifBlank { "+201000000000" }
    val rows = listOf(
        Icons.Filled.Person to "بياناتي الشخصية",
        Icons.Filled.Receipt to "طلباتي",
        Icons.Filled.FavoriteBorder to "المفضلة",
        Icons.Filled.CreditCard to "طرق الدفع",
        Icons.Filled.Home to "عناويني",
        Icons.Filled.HelpOutline to "المساعدة والدعم",
        Icons.Filled.Settings to "الإعدادات"
    )
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.xxl)
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(84.dp).background(DrovaColors.Lemon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(displayName.trim().firstOrNull()?.toString() ?: "؟", style = DrovaText.title.copy(color = DrovaColors.Purple))
                }
                Spacer(Modifier.height(DrovaSpace.sm))
                Text(displayName, style = DrovaText.h6)
                Text("\u2066$displayPhone\u2069", style = DrovaText.caption)
                Spacer(Modifier.height(DrovaSpace.md))
                Surface(
                    shape = RoundedCornerShape(DrovaRadius.pill),
                    color = DrovaColors.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, DrovaColors.Divider),
                    modifier = Modifier.width(160.dp)
                ) {
                    Text(
                        "تعديل البيانات",
                        style = DrovaText.bodyStrong.copy(color = DrovaColors.Purple),
                        modifier = Modifier.padding(vertical = DrovaSpace.sm),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(DrovaSpace.xl))
            rows.forEach { (icon, label) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = DrovaSpace.sm)
                        .background(DrovaColors.White, RoundedCornerShape(DrovaRadius.lg))
                        .padding(DrovaSpace.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(DrovaSpace.md))
                    Text(label, style = DrovaText.body, modifier = Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))
        }
        DrovaCustomerBottomBar(selected = 4)
    }
}
