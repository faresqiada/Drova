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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaChip
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaDivider
import com.example.ui.drova.DrovaPrice
import com.example.ui.drova.DrovaPrimaryButton
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText
import com.example.ui.drova.DrovaTopBar

/** 10 - Checkout */
@Composable
fun DrovaCheckoutScreen(
    selectedTime: Int = 1,
    selectedPayment: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onConfirm: () -> Unit = {}
) {
    val times = listOf("في أقرب وقت", "بعد ٣٠ دقيقة", "بعد ساعة")
    Column(
        modifier
            .fillMaxSize()
            .background(DrovaColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DrovaSpace.screen)
            .padding(top = DrovaSpace.lg, bottom = DrovaSpace.xxl)
    ) {
        DrovaTopBar(title = "إتمام الطلب", onBack = onBack)
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaCard(modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.LemonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(DrovaSpace.md))
                Column(Modifier.weight(1f)) {
                    Text("عنوان التوصيل", style = DrovaText.bodyStrong)
                    Text(DrovaSample.address, style = DrovaText.caption)
                }
                Text("تغيير", style = DrovaText.small.copy(color = DrovaColors.Purple))
            }
        }
        Spacer(Modifier.height(DrovaSpace.md))
        Text("ميعاد التوصيل", style = DrovaText.bodyStrong)
        Spacer(Modifier.height(DrovaSpace.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.sm)) {
            times.forEachIndexed { index, label -> DrovaChip(label, selected = index == selectedTime) }
        }
        Spacer(Modifier.height(DrovaSpace.lg))
        Text("طريقة الدفع", style = DrovaText.bodyStrong)
        Spacer(Modifier.height(DrovaSpace.sm))
        listOf(
            Triple("كاش عند التسليم", "هتدفع للكابتن لما يوصلك", Icons.Filled.Payments),
            Triple("بطاقة بنكية", "فيزا **** ٤٢١٧", Icons.Filled.CreditCard)
        ).forEachIndexed { index, item ->
            DrovaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (index == selectedPayment) Modifier.border(1.5.dp, DrovaColors.Purple, RoundedCornerShape(DrovaRadius.lg))
                        else Modifier
                    )
            ) {
                Row(Modifier.padding(DrovaSpace.md), verticalAlignment = Alignment.CenterVertically) {
                    Icon(item.third, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(DrovaSpace.md))
                    Column(Modifier.weight(1f)) {
                        Text(item.first, style = DrovaText.bodyStrong)
                        Text(item.second, style = DrovaText.caption)
                    }
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (index == selectedPayment) DrovaColors.Purple else DrovaColors.Divider)
                    )
                }
            }
            Spacer(Modifier.height(DrovaSpace.sm))
        }
        Spacer(Modifier.height(DrovaSpace.md))
        DrovaCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(DrovaSpace.md)) {
                Text("ملخص الطلب", style = DrovaText.bodyStrong)
                Spacer(Modifier.height(DrovaSpace.md))
                Row(Modifier.fillMaxWidth()) {
                    Text("المجموع الفرعي", style = DrovaText.body, modifier = Modifier.weight(1f))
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
        DrovaPrimaryButton("تأكيد الطلب", onClick = onConfirm)
    }
}
