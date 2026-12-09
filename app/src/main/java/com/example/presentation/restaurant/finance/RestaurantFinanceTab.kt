package com.example.presentation.restaurant.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.*
import com.example.domain.model.DrovaPayout
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.restaurant.SettlementRecord
import com.example.ui.theme.*

@Composable
fun RestaurantFinanceTab(
    restaurantViewModel: RestaurantViewModel,
    modifier: Modifier = Modifier
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    val restaurant by restaurantViewModel.restaurantData.collectAsState()
    val todaySalesEgp by restaurantViewModel.todaySalesEgp.collectAsState()
    val todayOrdersCount by restaurantViewModel.todayOrdersCount.collectAsState()
    val grossSalesSumEgp by restaurantViewModel.grossSalesSumEgp.collectAsState()
    val netSettlementBalanceEgp by restaurantViewModel.netSettlementBalanceEgp.collectAsState()
    val totalOrdersCount by restaurantViewModel.settledOrdersCount.collectAsState()
    val settlements = restaurantViewModel.settlementHistory

    // Sales, payout and the order count all come from the same settled orders.
    val weeklySalesEgp = grossSalesSumEgp
    val completedSettlementsSumEgp = settlements.sumOf { it.netPayoutEgp }


    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("restaurant_finance_tab"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Card: Pending Net Settlement Balance (Pending Settlement)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = DrovaCharcoal
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "رصيد التسوية المستحقة" else "Pending Payout Settlement",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.75f),
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = DrovaCyanAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "${drovaPrice(netSettlementBalanceEgp)}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = DrovaCyanAccent,
                            fontSize = 32.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.15f), thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isAr) "موعد التحويل التلقائي القادم:" else "Next automated transfer:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.65f),
                                    fontSize = 11.sp
                                )
                            )
                            Text(
                                text = if (isAr) "لسه مفيش تحويل مجدول" else "No transfer scheduled yet",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // No payout backend exists yet, so the action stays closed instead of
                        // promising a transfer that would never arrive.
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DrovaTurquoise,
                                disabledContainerColor = Color.White.copy(alpha = 0.16f),
                                disabledContentColor = Color.White.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.testTag("btn_request_instant_payout")
                        ) {
                            Text(
                                text = if (isAr) "التحويل لسه مش متاح" else "Payout not open yet",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Financial Metrics Overview Grid (Today's sales, Weekly sales, Total orders, Completed settlement)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isAr) "نظرة عامة على المبيعات والعمليات" else "Sales & Revenue Overview",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaCharcoal
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FinanceMetricBox(
                        title = if (isAr) "مبيعات اليوم" else "Today's Sales",
                        value = "${drovaPrice0(todaySalesEgp)}",
                        subtitle = if (isAr) "${drovaCount(todayOrdersCount)} طلب اليوم" else "$todayOrdersCount orders today",
                        icon = Icons.Default.Today,
                        color = DrovaTurquoiseHover,
                        modifier = Modifier.weight(1f)
                    )
                    FinanceMetricBox(
                        title = if (isAr) "المبيعات الأسبوعية" else "Weekly Sales",
                        value = "${drovaPrice0(weeklySalesEgp)}",
                        subtitle = if (isAr) "آخر ${drovaCount(7)} أيام" else "Last 7 days",
                        icon = Icons.Default.DateRange,
                        color = DrovaCharcoal,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FinanceMetricBox(
                        title = if (isAr) "إجمالي الطلبات" else "Total Orders",
                        value = "${drovaCount(totalOrdersCount)} طلب",
                        subtitle = if (isAr) "طلبات ناجحة" else "Completed orders",
                        icon = Icons.Default.ReceiptLong,
                        color = DrovaCharcoal,
                        modifier = Modifier.weight(1f)
                    )
                    FinanceMetricBox(
                        title = if (isAr) "تسويات مكتملة" else "Completed Settlements",
                        value = "${drovaPrice0(completedSettlementsSumEgp)}",
                        subtitle = if (settlements.isEmpty()) {
                            if (isAr) "مفيش تسويات لسه" else "No settlements yet"
                        } else {
                            if (isAr) "تم تحويلها بنجاح" else "Transferred to bank"
                        },
                        icon = Icons.Default.CheckCircle,
                        color = DrovaSuccess,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Financial Breakdown Card (Gross sales, DROVA commission, Platform fees, Net settlement)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = DrovaSurface,
                border = BorderStroke(1.dp, DrovaBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isAr) "هيكل الحسابات واستقطاعات المنصة" else "Revenue Breakdown & Deductions",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaCharcoal
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    FinancialRowItem(
                        label = if (isAr) "إجمالي المبيعات" else "Gross Sales",
                        value = "${drovaPrice(grossSalesSumEgp)}",
                        valueColor = DrovaTextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Worded from the rate itself: with a commission the line says a deduction
                    // happens, and with none it says there is none. Net and gross then agree.
                    FinancialRowItem(
                        label = if (isAr) "رسوم المنصة والخدمة" else "Platform & Tech Fees",
                        value = if (DrovaPayout.takesCommission) {
                            if (isAr) "بتتخصم من إجمالي المبيعات" else "Deducted from gross sales"
                        } else {
                            if (isAr) "بدون خصم" else "No deduction"
                        },
                        valueColor = if (DrovaPayout.takesCommission) DrovaTextSecondary else DrovaSuccessText
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    FinancialRowItem(
                        label = if (isAr) "صافي مستحقات المطعم" else "Net Settlement Amount",
                        value = "${drovaPrice(netSettlementBalanceEgp)}",
                        valueColor = DrovaTurquoiseHover
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // No bank account is stored on the restaurant yet; nothing is invented here.
                    FinancialRowItem(
                        label = if (isAr) "الحساب البنكي المعتمد للتحويل" else "Designated Bank Account",
                        value = if (isAr) "لسه مفيش حساب مسجل" else "No account on file yet",
                        valueColor = DrovaTextSecondary
                    )
                }
            }
        }

        // 4. Past Settlements History Section (Completed Settlements)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isAr) "سجل التحويلات والتسويات المكتملة (Completed Settlements)" else "Completed Settlements History",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaCharcoal
                    )
                )

                if (settlements.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().testTag("settlements_empty_state"),
                        shape = RoundedCornerShape(14.dp),
                        color = DrovaSurface,
                        border = BorderStroke(1.dp, DrovaBorder)
                    ) {
                        Text(
                            text = if (isAr) {
                                "مفيش تسويات مكتملة لسه. أول ما يتم تحويل مستحقاتك هتظهر هنا بالتفاصيل."
                            } else {
                                "No completed settlements yet. Each payout will appear here once it is transferred."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    settlements.forEach { settlement ->
                        SettlementHistoryCard(settlement = settlement)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FinanceMetricBox(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, DrovaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = DrovaTextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    color = color,
                    fontSize = 17.sp
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = DrovaTextSecondary,
                    fontSize = 10.sp
                )
            )
        }
    }
}

@Composable
private fun FinancialRowItem(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = DrovaTextSecondary)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        )
    }
}

@Composable
private fun SettlementHistoryCard(
    settlement: SettlementRecord
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = DrovaSurface,
        border = BorderStroke(1.dp, DrovaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = settlement.periodAr,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaTextPrimary
                        )
                    )
                    Text(
                        text = "${settlement.dateFormatted} · مرجع: ${settlement.referenceNumber}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DrovaTextSecondary,
                            fontSize = 11.sp
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = DrovaSuccessContainer
                ) {
                    Text(
                        text = settlement.statusAr,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = DrovaSuccessText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = DrovaBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isAr) "عدد الطلبات" else "Orders",
                        style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary, fontSize = 11.sp)
                    )
                    Text(
                        text = "${drovaCount(settlement.ordersCount)} طلب",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = DrovaTextPrimary)
                    )
                }

                Column {
                    Text(
                        text = if (isAr) "إجمالي المبيعات" else "Gross Sales",
                        style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary, fontSize = 11.sp)
                    )
                    Text(
                        text = "${drovaPrice0(settlement.grossSalesEgp)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = DrovaTextPrimary)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isAr) "صافي المحول" else "Net Payout",
                        style = MaterialTheme.typography.labelSmall.copy(color = DrovaTextSecondary, fontSize = 11.sp)
                    )
                    Text(
                        text = "${drovaPrice0(settlement.netPayoutEgp)}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = DrovaTurquoiseHover
                        )
                    )
                }
            }
        }
    }
}
