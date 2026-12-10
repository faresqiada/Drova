package com.example.presentation.customer.product

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.designsystem.GemCard
import com.example.core.designsystem.GemColor
import com.example.core.designsystem.GemLimeButton
import com.example.core.designsystem.GemSize
import com.example.core.designsystem.GemStepper
import com.example.core.designsystem.GemType
import com.example.core.designsystem.hasRating
import com.example.core.designsystem.drovaRatingLabel
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaLineTotal
import com.example.core.designsystem.drovaDishPhoto
import com.example.core.designsystem.drovaPrice0
import com.example.domain.model.MenuItem
import com.example.domain.model.Restaurant

/**
 * The product sheet on the approved design: the photo with its two round actions, the card
 * that names the dish with its lime price, the note field and the lime add-to-cart pill that
 * carries the running total.
 *
 * The design also shows a size row and a paid-extras list. The menu model has neither - a
 * MenuItem carries one price and no options - so those rows are left out rather than filled
 * with prices the restaurant never set.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailModal(
    item: MenuItem,
    restaurant: Restaurant,
    onDismiss: () -> Unit,
    onAddToCart: (quantity: Int, notes: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var quantity by remember { mutableStateOf(1) }
    var specialNotes by remember { mutableStateOf("") }
    val totalPrice = remember(quantity, item.price) { drovaLineTotal(item.price, quantity) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = GemColor.Page,
        modifier = modifier.testTag("product_detail_modal")
    ) {
        Column(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                Image(
                    painter = painterResource(drovaDishPhoto(item.id)),
                    contentDescription = item.nameAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Close on the leading (right) edge, favourite on the trailing (left) edge.
                RoundAction(
                    icon = Icons.Filled.ChevronRight,
                    description = "إغلاق",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .testTag("close_product_modal_btn"),
                    onClick = onDismiss
                )
                RoundAction(
                    icon = Icons.Filled.FavoriteBorder,
                    description = "المفضلة",
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                ) { }
            }

            GemCard(
                modifier = Modifier
                    .padding(horizontal = GemSize.screenPad)
                    .offset(y = (-34).dp),
                padding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GemColor.Chip)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "DROVA",
                            style = GemType.smallStrong.copy(color = GemColor.Text, fontSize = 11.sp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Filled.Verified,
                            contentDescription = null,
                            tint = GemColor.Text,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Verified,
                        contentDescription = null,
                        tint = GemColor.Text,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = item.nameAr,
                        style = GemType.cardTitle.copy(fontSize = 20.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(drovaPrice0(item.price), style = GemType.priceLarge)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Arabic-Indic digits, and nothing at all when there is no rating.
                    if (hasRating(restaurant.rating.toDouble())) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = GemColor.Lime,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = drovaRatingLabel(restaurant.rating.toDouble()),
                            style = GemType.smallStrong.copy(color = GemColor.Muted, fontSize = 11.sp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(
                        text = restaurant.nameAr + " · " + item.category,
                        style = GemType.small.copy(fontSize = 11.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (item.descriptionAr.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(item.descriptionAr, style = GemType.small.copy(fontSize = 12.sp))
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .offset(y = (-18).dp)
                    .padding(horizontal = GemSize.screenPad)
            ) {
                Text("ملاحظة على الصنف", style = GemType.bodyStrong.copy(fontSize = 13.sp))
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = specialNotes,
                    onValueChange = { specialNotes = it },
                    placeholder = { Text("مثال: بدون مخلل", style = GemType.small) },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_special_notes_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GemColor.Lime,
                        unfocusedBorderColor = GemColor.Border,
                        focusedContainerColor = GemColor.Chip,
                        unfocusedContainerColor = GemColor.Chip,
                        focusedTextColor = GemColor.Text,
                        unfocusedTextColor = GemColor.Text,
                        cursorColor = GemColor.Lime
                    )
                )
                Spacer(Modifier.height(14.dp))
                // The design puts the lime action on the leading (right) side and the stepper on
                // the trailing (left) side, with the running total written on the button itself.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(1f).testTag("product_modal_add_to_cart_btn")) {
                        GemLimeButton(
                            text = "أضف للسلة " + drovaPrice0(totalPrice),
                            icon = null,
                            onClick = { onAddToCart(quantity, specialNotes.trim()) }
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GemColor.Lime)
                                .clickable { quantity += 1 }
                                .testTag("product_modal_increment_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", style = GemType.bodyStrong.copy(color = GemColor.OnLime, fontSize = 18.sp))
                        }
                        Text(
                            text = drovaCount(quantity),
                            style = GemType.bodyStrong.copy(fontSize = 15.sp),
                            modifier = Modifier.width(34.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GemColor.Chip)
                                .clickable {
                                    if (quantity > 1) quantity -= 1
                                }
                                .testTag("product_modal_decrement_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("−", style = GemType.bodyStrong.copy(color = GemColor.Text, fontSize = 18.sp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color(0xCC0A2A21))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = GemColor.Text, modifier = Modifier.size(20.dp))
    }
}
