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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.drova.DrovaCard
import com.example.ui.drova.DrovaColors
import com.example.ui.drova.DrovaPhoto
import com.example.ui.drova.DrovaRadius
import com.example.ui.drova.DrovaSpace
import com.example.ui.drova.DrovaText

/** Product details from the board: big photo, price row, description, stepper and add button. */
@Composable
fun DrovaProductDetailsScreen(
    quantity: Int = 1,
    selectedOption: Int = 0,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onAddToCart: () -> Unit = {}
) {
    Box(modifier.fillMaxSize().background(DrovaColors.Background)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box {
                DrovaPhoto(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    photoRes = R.drawable.photo_avocado,
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                Row(
                    Modifier.fillMaxWidth().padding(DrovaSpace.lg),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(shape = CircleShape, color = DrovaColors.White, modifier = Modifier.size(38.dp), onClick = onBack) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = DrovaColors.Ink, modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(shape = CircleShape, color = DrovaColors.White, modifier = Modifier.size(38.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.FavoriteBorder, contentDescription = "المفضلة", tint = DrovaColors.Ink, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Column(Modifier.padding(horizontal = DrovaSpace.screen)) {
                Spacer(Modifier.height(DrovaSpace.md))
                Text("أفوكادو طازة", style = DrovaText.h5)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = DrovaColors.Star, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("٤.٨", style = DrovaText.caption)
                    Spacer(Modifier.width(DrovaSpace.sm))
                    Text("٢٤ تقييم", style = DrovaText.caption)
                }
                Spacer(Modifier.height(DrovaSpace.md))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("١٢ ج.م", style = DrovaText.priceLarge)
                    Spacer(Modifier.width(DrovaSpace.sm))
                    Text("١٥ ج.م", style = DrovaText.small.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough))
                    Spacer(Modifier.width(DrovaSpace.md))
                    Surface(shape = RoundedCornerShape(DrovaRadius.pill), color = DrovaColors.LemonSoft) {
                        Text(
                            "متوفر",
                            style = DrovaText.caption.copy(color = DrovaColors.Success),
                            modifier = Modifier.padding(horizontal = DrovaSpace.sm, vertical = DrovaSpace.xxs)
                        )
                    }
                }
                Spacer(Modifier.height(DrovaSpace.md))
                Text(
                    "أفوكادو مستورد طازة، بيوصل من المخزن على بيتك في نفس اليوم. مناسب للسلطات والسندوتشات.",
                    style = DrovaText.body.copy(color = DrovaColors.TextMuted)
                )
                Spacer(Modifier.height(DrovaSpace.lg))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier
                            .background(DrovaColors.White, RoundedCornerShape(DrovaRadius.pill))
                            .padding(horizontal = DrovaSpace.sm, vertical = DrovaSpace.xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "قلل", tint = DrovaColors.Purple, modifier = Modifier.size(16.dp))
                        Text(
                            drovaNum(quantity),
                            style = DrovaText.bodyStrong,
                            modifier = Modifier.padding(horizontal = DrovaSpace.md)
                        )
                        Icon(Icons.Filled.Add, contentDescription = "زود", tint = DrovaColors.Purple, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(DrovaSpace.md))
                    Surface(
                        shape = RoundedCornerShape(DrovaRadius.pill),
                        color = DrovaColors.Lemon,
                        modifier = Modifier.weight(1f),
                        onClick = onAddToCart
                    ) {
                        Row(
                            Modifier.fillMaxWidth().height(52.dp).padding(horizontal = DrovaSpace.lg),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ضيف للسلة", style = DrovaText.button.copy(color = DrovaColors.Purple))
                            Box(
                                Modifier.size(28.dp).background(DrovaColors.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(DrovaSpace.lg))
                Text("ممكن يعجبك", style = DrovaText.h6)
                Spacer(Modifier.height(DrovaSpace.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(DrovaSpace.md)) {
                    listOf(
                        Triple(R.drawable.photo_apples, "تفاح أحمر", "٣٥ ج.م"),
                        Triple(R.drawable.photo_veg, "خضار طازة", "٢٥ ج.م"),
                        Triple(R.drawable.photo_drink, "عصير برتقان", "٣٠ ج.م")
                    ).forEach { (res, name, price) ->
                        DrovaCard(modifier = Modifier.weight(1f)) {
                            Column(Modifier.padding(DrovaSpace.sm)) {
                                DrovaPhoto(
                                    modifier = Modifier.fillMaxWidth().height(70.dp),
                                    photoRes = res,
                                    shape = RoundedCornerShape(DrovaRadius.md)
                                )
                                Spacer(Modifier.height(DrovaSpace.xs))
                                Text(name, style = DrovaText.caption.copy(color = DrovaColors.Ink), maxLines = 1)
                                Text(price, style = DrovaText.caption)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(DrovaSpace.xxl))
            }
        }
    }
}
