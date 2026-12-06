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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaBottomBar
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSearchField
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** 5 - Categories */
@Composable
fun DrovaCategoriesScreen(modifier: Modifier = Modifier, onBack: () -> Unit = {}) {
    Box(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.lg, bottom = 96.dp)
        ) {
            DrovaTopBar(title = "الأقسام", onBack = onBack)
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaSearchField("")
            Spacer(Modifier.height(DrovaSpace.lg))
            DrovaSample.categories.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { category ->
                        DrovaCard(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(DrovaSpace.md)) {
                                Box(
                                    Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(DrovaRadius.md))
                                        .background(DrovaColors.LemonSoft),
                                    contentAlignment = Alignment.Center
                                ) { Text(category.emoji, fontSize = 24.sp) }
                                Spacer(Modifier.height(DrovaSpace.sm))
                                Text(category.name, style = DrovaText.bodyStrong)
                                Text(category.count, style = DrovaText.caption)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(DrovaSpace.md))
            }
        }
        DrovaBottomBar(
            items = listOf(
                Icons.Filled.Home to "الرئيسية",
                Icons.Filled.Search to "دوّر",
                Icons.Filled.Receipt to "طلباتي",
                Icons.Filled.Person to "حسابي"
            ),
            selectedIndex = 1,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = DrovaSpace.screen, vertical = DrovaSpace.lg)
        )
    }
}
