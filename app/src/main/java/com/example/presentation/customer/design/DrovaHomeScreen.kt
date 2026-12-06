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
                .padding(start = DrovaSpace.screen, end = DrovaSpace.screen, top = DrovaSpace.lg)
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
            Spacer(Modifier.height(DrovaSpace.md))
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
        Image(
            painter = painterResource(id = R.drawable.home_hero),
            contentDescription = "سلة خضار وفاكهة طازة",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
        )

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
