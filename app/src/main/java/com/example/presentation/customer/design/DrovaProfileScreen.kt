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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaBottomBar
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaDivider
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** 12 - Profile */
@Composable
fun DrovaProfileScreen(modifier: Modifier = Modifier) {
    val rows = listOf(
        Icons.Filled.Receipt to "طلباتي",
        Icons.Filled.Home to "عناويني",
        Icons.Filled.FavoriteBorder to "المفضلة",
        Icons.Filled.CreditCard to "طرق الدفع",
        Icons.Filled.HelpOutline to "المساعدة والدعم",
        Icons.Filled.Settings to "الإعدادات"
    )
    Box(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.xl, bottom = 112.dp)
        ) {
            Text("حسابي", style = DrovaText.h5)
            Spacer(Modifier.height(DrovaSpace.lg))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DrovaColors.Purple),
                        contentAlignment = Alignment.Center
                    ) { Text("ف", style = DrovaText.h5.copy(color = DrovaColors.Lemon)) }
                    Spacer(Modifier.width(DrovaSpace.md))
                    Column(Modifier.weight(1f)) {
                        Text("فارس فارس", style = DrovaText.bodyStrong)
                        Text("\u2066+20 100 242 9787\u2069", style = DrovaText.caption)
                    }
                    Text("تعديل", style = DrovaText.small.copy(color = DrovaColors.Purple))
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    rows.forEachIndexed { index, row ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DrovaSpace.md, vertical = DrovaSpace.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(row.first as ImageVector, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(DrovaSpace.md))
                            Text(row.second as String, style = DrovaText.body, modifier = Modifier.weight(1f))
                            Text("‹", style = DrovaText.body.copy(color = DrovaColors.TextMuted))
                        }
                        if (index != rows.lastIndex) DrovaDivider(Modifier.padding(horizontal = DrovaSpace.md))
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaCard(modifier = Modifier.fillMaxWidth(), color = DrovaColors.SurfaceAlt) {
                Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Logout, contentDescription = null, tint = DrovaColors.Danger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(DrovaSpace.md))
                    Text("تسجيل خروج", style = DrovaText.bodyStrong.copy(color = DrovaColors.Danger))
                }
            }
        }
        DrovaBottomBar(
            items = listOf(
                Icons.Filled.Home to "الرئيسية",
                Icons.Filled.Search to "دور",
                Icons.Filled.Receipt to "طلباتي",
                Icons.Filled.Person to "حسابي"
            ),
            selectedIndex = 3,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = DrovaSpace.screen, vertical = DrovaSpace.lg)
        )
    }
}
