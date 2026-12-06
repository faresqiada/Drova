package com.example.presentation.customer.design

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSearchField
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** Categories screen from the board: search, one featured banner, then the category list. */
@Composable
fun DrovaCategoriesScreen(modifier: Modifier = Modifier, onBack: () -> Unit = {}) {
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.lg)
        ) {
            DrovaTopBar(title = "الأقسام", onBack = onBack)
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaSearchField(value = "", placeholder = "دور على قسم أو صنف")
            Spacer(Modifier.height(DrovaSpace.lg))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("خصم ٢٥٪", style = DrovaText.h6)
                        Text("على أول طلب من قسم الخضار", style = DrovaText.small)
                        Spacer(Modifier.height(DrovaSpace.sm))
                        Surface(shape = RoundedCornerShape(DrovaRadius.pill), color = DrovaColors.Lemon) {
                            Text(
                                "اطلب دلوقتي",
                                style = DrovaText.caption.copy(color = DrovaColors.Purple),
                                modifier = Modifier.padding(horizontal = DrovaSpace.md, vertical = DrovaSpace.xs)
                            )
                        }
                    }
                    Spacer(Modifier.width(DrovaSpace.md))
                    DrovaPhoto(
                        modifier = Modifier.size(width = 108.dp, height = 84.dp),
                        photoRes = R.drawable.photo_veg,
                        shape = RoundedCornerShape(DrovaRadius.lg),
                        scale = androidx.compose.ui.layout.ContentScale.Fit
                    )
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))
            DrovaSample.categories.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                    row.forEach { category ->
                        DrovaCard(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(DrovaSpace.sm)) {
                                DrovaPhoto(
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1.75f),
                                    photoRes = category.photo,
                                    shape = RoundedCornerShape(DrovaRadius.md)
                                )
                                Spacer(Modifier.height(DrovaSpace.xs))
                                Text(category.name, style = DrovaText.bodyStrong, maxLines = 1)
                                Text(category.count, style = DrovaText.caption)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(DrovaSpace.md))
            }
            Spacer(Modifier.height(DrovaSpace.xxl))
        }
        DrovaCustomerBottomBar(selected = 1)
    }
}
