package com.example.presentation.customer.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemLimeButton
import com.example.core.designsystem.GemOutlineButton
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemType

/**
 * The reconnect screen on the approved design. It is the retry after an order that could not be
 * sent: the order itself is still built and held, and this screen sends the same one again.
 *
 * The design's first row names an order number. No order exists until the write succeeds, so that
 * row states what is actually true, that the order is held and will go out on the next tap, and
 * the sync row carries the real time the send failed.
 */
@Composable
fun ReconnectScreen(
    lastSyncLabel: String,
    onRetry: () -> Unit,
    onSignInAgain: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GemColor.Page)
            .testTag("reconnect_screen")
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(GemSize.topBarHeight)
                .padding(horizontal = GemSize.screenPad),
            contentAlignment = Alignment.Center
        ) {
            Text("إعادة الربط", style = GemType.screenTitle)
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .size(36.dp)
                    .clickable(onClick = onBack)
                    .testTag("reconnect_back_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = "رجوع",
                    tint = GemColor.Text,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = GemSize.screenPad),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(GemColor.TealDeep),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(GemColor.Teal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = GemColor.Lime,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            Spacer(Modifier.height(26.dp))
            Text(
                "التطبيق اتقفل قبل ما الطلب يتسجل، متقلقش",
                style = GemType.screenTitle.copy(fontSize = 22.sp),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "الطلب محفوظ وهيرجع زي ما هو",
                style = GemType.body.copy(color = GemColor.Muted),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))

            GemCard(padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
                SyncRow("الطلب محفوظ وهيبعت زي ما هو")
                Spacer(Modifier.height(10.dp))
                SyncRow("الحالة اتزامنت آخر تحديث " + lastSyncLabel)
                Spacer(Modifier.height(10.dp))
                SyncRow("هتكمّل من نفس النقطة")
            }

            Spacer(Modifier.height(14.dp))
            Text(
                "آخر مراجعة: " + lastSyncLabel,
                style = GemType.small.copy(fontSize = 11.sp),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
            Spacer(Modifier.height(18.dp))
        }

        Column(Modifier.padding(horizontal = GemSize.screenPad, vertical = 12.dp)) {
            GemLimeButton(
                text = "رفع الطلب وكمّل",
                icon = Icons.Filled.Refresh,
                cornerRadius = 18.dp,
                iconAtEnd = true,
                onClick = onRetry,
                modifier = Modifier.testTag("reconnect_retry_btn")
            )
            Spacer(Modifier.height(10.dp))
            GemOutlineButton(
                text = "تسجيل الدخول تاني",
                onClick = onSignInAgain,
                modifier = Modifier.testTag("reconnect_sign_in_btn")
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "بياناتك محفوظة، مش هتضيع",
                style = GemType.small.copy(fontSize = 11.sp),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SyncRow(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(GemColor.Lime),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = GemColor.OnLime,
                modifier = Modifier.size(12.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = GemType.body.copy(fontSize = 13.sp),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}
