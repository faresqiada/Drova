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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** Cart from the board: item rows with steppers, totals, then the checkout pill. */
@Composable
fun DrovaCartScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onCheckout: () -> Unit = {}
) {
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.lg)
        ) {
            DrovaTopBar(title = "السلة", onBack = onBack)
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaSample.cart.forEach { line ->
                DrovaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(DrovaSpace.sm), verticalAlignment = Alignment.CenterVertically) {
                        DrovaPhoto(
                            modifier = Modifier.size(64.dp),
                            photoRes = line.photo,
                            shape = RoundedCornerShape(DrovaRadius.md)
                        )
                        Spacer(Modifier.width(DrovaSpace.md))
                        Column(Modifier.weight(1f)) {
                            Text(line.name, style = DrovaText.bodyStrong, maxLines = 1)
                            Text(line.note, style = DrovaText.caption, maxLines = 1)
                            Spacer(Modifier.height(DrovaSpace.xxs))
                            Text(line.price, style = DrovaText.price)
                        }
                        Row(
                            Modifier
                                .background(DrovaColors.SurfaceAlt, RoundedCornerShape(DrovaRadius.pill))
                                .padding(horizontal = DrovaSpace.sm, vertical = DrovaSpace.xs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "قلل", tint = DrovaColors.Purple, modifier = Modifier.size(14.dp))
                            Text(
                                drovaNum(line.qty),
                                style = DrovaText.caption.copy(color = DrovaColors.Ink),
                                modifier = Modifier.padding(horizontal = DrovaSpace.sm)
                            )
                            Icon(Icons.Filled.Add, contentDescription = "زود", tint = DrovaColors.Purple, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Spacer(Modifier.height(DrovaSpace.sm))
            }
            Spacer(Modifier.height(DrovaSpace.sm))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DrovaSpace.md)) {
                    Text("ملاحظات على الطلب", style = DrovaText.bodyStrong)
                    Spacer(Modifier.height(DrovaSpace.xs))
                    Text("اكتب أي ملاحظة للمطعم أو للكابتن", style = DrovaText.small)
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(DrovaSpace.md)) {
                    TotalRow("المجموع الفرعي", DrovaSample.subtotal)
                    Spacer(Modifier.height(DrovaSpace.xs))
                    TotalRow("التوصيل", DrovaSample.delivery)
                    Spacer(Modifier.height(DrovaSpace.sm))
                    TotalRow("الإجمالي", DrovaSample.total, strong = true)
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))
            Surface(
                shape = RoundedCornerShape(DrovaRadius.pill),
                color = DrovaColors.Lemon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onCheckout
            ) {
                Row(
                    Modifier.fillMaxWidth().height(54.dp).padding(horizontal = DrovaSpace.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("كمّل الطلب", style = DrovaText.button.copy(color = DrovaColors.Purple))
                    Box(
                        Modifier.size(28.dp).background(DrovaColors.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))
        }
        DrovaCustomerBottomBar(selected = 2)
    }
}

@Composable
internal fun TotalRow(label: String, value: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = if (strong) DrovaText.bodyStrong else DrovaText.small,
            modifier = Modifier.weight(1f)
        )
        Text(value, style = if (strong) DrovaText.priceLarge else DrovaText.price)
    }
}
