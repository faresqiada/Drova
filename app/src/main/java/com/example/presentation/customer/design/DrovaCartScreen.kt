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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaDivider
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaPrice
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaQtyStepper
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** 9 - Shopping cart */
@Composable
fun DrovaCartScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onCheckout: () -> Unit = {}
) {
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DrovaSpace.screen)
            .padding(top = DrovaSpace.lg, bottom = DrovaSpace.xxl)
    ) {
        DrovaTopBar(title = "سلة الطلبات", onBack = onBack)
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaSample.cart.forEach { line ->
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                    DrovaPhoto(Modifier.size(width = 64.dp, height = 64.dp), line.emoji)
                    Spacer(Modifier.width(DrovaSpace.md))
                    Column(Modifier.weight(1f)) {
                        Text(line.name, style = DrovaText.bodyStrong)
                        Text(line.note, style = DrovaText.caption, maxLines = 1)
                        Spacer(Modifier.height(DrovaSpace.xs))
                        DrovaPrice(line.price)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "امسح",
                            tint = DrovaColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.height(DrovaSpace.sm))
                        DrovaQtyStepper(line.qty)
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.sm))
        }
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(DrovaSpace.md)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("كوبون خصم", style = DrovaText.bodyStrong, modifier = Modifier.weight(1f))
                    Text("عندك كوبون؟", style = DrovaText.small.copy(color = DrovaColors.Purple))
                }
                Spacer(Modifier.height(DrovaSpace.md))
                DrovaDivider()
                Spacer(Modifier.height(DrovaSpace.md))
                Row(Modifier.fillMaxWidth()) {
                    Text("المجموع", style = DrovaText.body, modifier = Modifier.weight(1f))
                    DrovaPrice(DrovaSample.subtotal)
                }
                Spacer(Modifier.height(DrovaSpace.xs))
                Row(Modifier.fillMaxWidth()) {
                    Text("التوصيل", style = DrovaText.body, modifier = Modifier.weight(1f))
                    DrovaPrice(DrovaSample.delivery)
                }
                Spacer(Modifier.height(DrovaSpace.md))
                DrovaDivider()
                Spacer(Modifier.height(DrovaSpace.md))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("الإجمالي", style = DrovaText.h6, modifier = Modifier.weight(1f))
                    DrovaPrice(DrovaSample.total, large = true)
                }
            }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        DrovaPrimaryButton("أكمل الدفع", onClick = onCheckout)
    }
}
