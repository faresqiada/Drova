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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/**
 * Customer bottom bar from the owner's reference: white bar edge to edge,
 * five items, the cart raised in a teal circle with a count badge.
 */
@Composable
fun DrovaCustomerBottomBar(modifier: Modifier = Modifier, selected: Int = 0, cartCount: Int = 3) {
    Box(modifier.fillMaxWidth().background(Color.Transparent)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(DrovaColors.White)
                .padding(horizontal = DrovaSpace.lg)
                .height(68.dp)
                .padding(top = DrovaSpace.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NavItem(Icons.Filled.Home, "الرئيسية", selected == 0)
            NavItem(Icons.Filled.Widgets, "الأقسام", selected == 1)
            Spacer(Modifier.width(64.dp))
            NavItem(Icons.Filled.Receipt, "طلباتي", selected == 3)
            NavItem(Icons.Filled.Person, "حسابي", selected == 4)
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-24).dp)
                .size(58.dp)
                .clip(CircleShape)
                .background(DrovaColors.Primary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.ShoppingCart,
                contentDescription = "السلة",
                tint = DrovaColors.White,
                modifier = Modifier.size(24.dp)
            )
            if (cartCount > 0) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(DrovaColors.Danger),
                    contentAlignment = Alignment.Center
                ) {
                    Text(drovaNum(cartCount), style = DrovaText.caption.copy(fontSize = 9.sp, color = DrovaColors.White))
                }
            }
        }
    }
}

@Composable
private fun NavItem(icon: ImageVector, label: String, selected: Boolean) {
    val tint = if (selected) DrovaColors.Primary else DrovaColors.TextMuted
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = DrovaText.caption.copy(fontSize = 10.sp, color = tint))
    }
}

/** Arabic-Indic digits, so prices and counters match the reference numerals. */
fun drovaNum(n: Int): String = n.toString()
    .map { if (it.isDigit()) ('\u0660' + (it - '0')) else it }
    .joinToString("")
