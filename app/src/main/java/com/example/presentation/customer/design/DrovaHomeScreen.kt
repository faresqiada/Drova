package com.example.presentation.customer.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Customer home, laid out to the owner's board: avatar top-left, headline, CTA, hero photo, lemon bottom bar. */
@Composable
fun DrovaHomeScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = DrovaSpace.screen, end = DrovaSpace.screen, top = DrovaSpace.xxl)
        ) {
            // The board places the avatar at the top-left, so this row ignores RTL mirroring.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(DrovaColors.Lemon),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Eco,
                            contentDescription = null,
                            tint = DrovaColors.Purple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.lg))
            Text("بقالة طازة", style = DrovaText.h5.copy(fontSize = 26.sp, color = DrovaColors.Olive))
            Text(
                "توصلك لحد\nباب البيت",
                style = DrovaText.title.copy(fontSize = 34.sp, lineHeight = 42.sp)
            )
            Spacer(Modifier.height(DrovaSpace.sm))
            Text("خضار وفاكهة تختارها بنفسك", style = DrovaText.small.copy(color = DrovaColors.TextMuted))
            Text("وتوصلك في نفس اليوم", style = DrovaText.small.copy(color = DrovaColors.TextMuted))
            Spacer(Modifier.height(DrovaSpace.lg))
            Surface(
                shape = RoundedCornerShape(DrovaRadius.pill),
                color = DrovaColors.Lemon,
                modifier = Modifier.width(210.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = DrovaSpace.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("اطلب دلوقتي", style = DrovaText.button, color = DrovaColors.Purple)
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(DrovaColors.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = null,
                            tint = DrovaColors.Purple,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(DrovaSpace.md))
        }

        // Hero photo sits directly under the CTA and takes the rest of the screen down to the bar.
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(DrovaColors.White),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.home_hero),
                contentDescription = "خضار وفاكهة طازة",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = DrovaSpace.screen, vertical = DrovaSpace.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("توصيل في ٢٠ دقيقة", style = DrovaText.caption.copy(color = DrovaColors.Ink))
            Surface(shape = RoundedCornerShape(DrovaRadius.pill), color = DrovaColors.Lemon) {
                Text(
                    "٤.٨ ★",
                    style = DrovaText.caption.copy(color = DrovaColors.Purple),
                    modifier = Modifier.padding(horizontal = DrovaSpace.md, vertical = DrovaSpace.xs)
                )
            }
        }

        DrovaCustomerBottomBar()
    }
}

@Composable
private fun DrovaCustomerBottomBar() {
    Surface(
        color = DrovaColors.Lemon,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(Modifier.fillMaxWidth().height(72.dp)) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = DrovaSpace.xl),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BottomItem(Icons.Filled.Home, "الرئيسية", selected = true)
                BottomItem(Icons.Filled.Search, "الأقسام")
                Spacer(Modifier.width(64.dp))
                BottomItem(Icons.Filled.List, "طلباتي")
                BottomItem(Icons.Filled.Person, "حسابي")
            }
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-14).dp)
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(DrovaColors.Purple),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ShoppingCart,
                    contentDescription = "السلة",
                    tint = DrovaColors.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomItem(icon: ImageVector, label: String, selected: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) DrovaColors.Purple else DrovaColors.Purple.copy(alpha = 0.55f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = DrovaText.caption.copy(
                fontSize = 10.sp,
                color = if (selected) DrovaColors.Purple else DrovaColors.Purple.copy(alpha = 0.55f)
            )
        )
    }
}
