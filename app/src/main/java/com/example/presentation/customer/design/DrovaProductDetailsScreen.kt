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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaChip
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaDivider
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaPrice
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaQtyStepper
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** 8 - Product details */
@Composable
fun DrovaProductDetailsScreen(
    quantity: Int = 1,
    selectedOption: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onAddToCart: () -> Unit = {}
) {
    val product = DrovaSample.products.first()
    val options = listOf("عادي", "وسط", "كبير")
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DrovaSpace.screen)
            .padding(top = DrovaSpace.lg, bottom = DrovaSpace.xxl)
    ) {
        DrovaTopBar(title = "تفاصيل الصنف", onBack = onBack)
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaPhoto(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            emoji = product.emoji
        )
        Spacer(Modifier.height(DrovaSpace.lg))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(product.name, style = DrovaText.h5, modifier = Modifier.weight(1f))
            DrovaPrice(product.price, large = true)
        }
        Spacer(Modifier.height(DrovaSpace.sm))
        Text(product.description, style = DrovaText.body.copy(color = DrovaColors.TextMuted))
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaDivider()
        Spacer(Modifier.height(DrovaSpace.lg))
        Text("الحجم", style = DrovaText.bodyStrong)
        Spacer(Modifier.height(DrovaSpace.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
            options.forEachIndexed { index, option -> DrovaChip(option, selected = index == selectedOption) }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        Text("إضافات", style = DrovaText.bodyStrong)
        Spacer(Modifier.height(DrovaSpace.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
            DrovaChip("جبنة زيادة")
            DrovaChip("صوص حار")
            DrovaChip("بدون بصل")
        }
        Spacer(Modifier.height(DrovaSpace.xl))
        Row(verticalAlignment = Alignment.CenterVertically) {
            DrovaQtyStepper(quantity)
            Spacer(Modifier.width(DrovaSpace.md))
            DrovaPrimaryButton("أضف للسلة", modifier = Modifier.weight(1f), onClick = onAddToCart)
        }
        Spacer(Modifier.height(DrovaSpace.xl))
        Text("أصناف مشابهة", style = DrovaText.h6)
        Spacer(Modifier.height(DrovaSpace.md))
        Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
            DrovaSample.products.drop(1).take(2).forEach { similar ->
                Column(Modifier.width(150.dp)) {
                    DrovaPhoto(
                        Modifier
                            .fillMaxWidth()
                            .height(96.dp),
                        similar.emoji
                    )
                    Spacer(Modifier.height(DrovaSpace.xs))
                    Text(similar.name, style = DrovaText.caption.copy(color = DrovaColors.Ink), maxLines = 1)
                    DrovaPrice(similar.price)
                }
            }
        }
    }
}
