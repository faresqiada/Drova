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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** Checkout from the board: address, delivery time, payment, total, confirm pill. */
@Composable
fun DrovaCheckoutScreen(
    selectedTime: Int = 1,
    selectedPayment: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onConfirm: () -> Unit = {}
) {
    val times = listOf("دلوقتي", "خلال ساعة", "الليلة")
    val payments = listOf("كاش عند الاستلام", "بطاقة")
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DrovaSpace.screen)
                .padding(top = DrovaSpace.lg)
        ) {
            DrovaTopBar(title = "إتمام الطلب", onBack = onBack)
            Spacer(Modifier.height(DrovaSpace.md))
            DrovaCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(36.dp).background(DrovaColors.LemonSoft, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(DrovaSpace.md))
                    Column(Modifier.weight(1f)) {
                        Text("عنوان التوصيل", style = DrovaText.caption)
                        Text(DrovaSample.address, style = DrovaText.bodyStrong, maxLines = 2)
                    }
                    Text("تغيير", style = DrovaText.caption.copy(color = DrovaColors.Purple))
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
            Text("وقت التوصيل", style = DrovaText.h6)
            Spacer(Modifier.height(DrovaSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
                times.forEachIndexed { i, t ->
                    Surface(
                        shape = RoundedCornerShape(DrovaRadius.pill),
                        color = if (i == selectedTime) DrovaColors.Purple else DrovaColors.White,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            t,
                            style = DrovaText.caption.copy(color = if (i == selectedTime) DrovaColors.White else DrovaColors.Ink),
                            modifier = Modifier.padding(vertical = DrovaSpace.sm),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
            Text("طريقة الدفع", style = DrovaText.h6)
            Spacer(Modifier.height(DrovaSpace.sm))
            payments.forEachIndexed { i, p ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = DrovaSpace.sm)
                        .background(DrovaColors.White, RoundedCornerShape(DrovaRadius.lg))
                        .padding(DrovaSpace.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(20.dp)
                            .border(2.dp, if (i == selectedPayment) DrovaColors.Purple else DrovaColors.Divider, CircleShape)
                            .padding(4.dp)
                    ) {
                        if (i == selectedPayment) {
                            Box(Modifier.fillMaxSize().background(DrovaColors.Purple, CircleShape))
                        }
                    }
                    Spacer(Modifier.width(DrovaSpace.md))
                    Text(p, style = DrovaText.body)
                }
            }
            Spacer(Modifier.height(DrovaSpace.sm))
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
                onClick = onConfirm
            ) {
                Row(
                    Modifier.fillMaxWidth().height(54.dp).padding(horizontal = DrovaSpace.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("تأكيد الطلب", style = DrovaText.button.copy(color = DrovaColors.Purple))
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
    }
}
