package com.example.presentation.customer.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.designsystem.AppLanguage
import com.example.core.designsystem.DrovaLanguageManager
import com.example.core.designsystem.drovaCount
import com.example.core.designsystem.drovaDeliveryWindow
import com.example.core.designsystem.drovaDeliveryWindowEn
import com.example.core.designsystem.drovaDishPhoto
import com.example.core.designsystem.drovaDigits
import com.example.core.designsystem.drovaPrice
import com.example.domain.model.Restaurant
import androidx.compose.foundation.border
import com.example.core.designsystem.DrovaApprovedMark
import com.example.core.designsystem.drovaEntrance
import com.example.core.designsystem.drovaShimmer
import com.example.ui.theme.DrovaBorder
import com.example.ui.theme.DrovaMint
import com.example.ui.theme.DrovaPrimary
import com.example.ui.theme.DrovaTextPrimary
import com.example.ui.theme.DrovaTurquoiseHover

/** The gold banner in the approved v2 design. */
private val DrovaGold = Color(0xFFD79A2B)
private val DrovaGoldInk = Color(0xFF2A1E07)
private val DrovaGoldSubInk = Color(0xFF3D2C0C)
private val DrovaPillYellow = Color(0xFFF2E14A)

/** One category tile: its picture, the wash behind it and the words under it. */
data class DrovaCategoryTile(
    val labelAr: String,
    val labelEn: String,
    val imageRes: Int,
    val wash: Color
)

/**
 * The v2 header: the DROVA mark, the delivery promise, the address and a round search button on
 * the brand green, exactly the sizes and gaps of the approved mockup.
 */
@Composable
fun DrovaBrowseHeader(
    addressLabel: String,
    deliveryPromise: String,
    isArabic: Boolean,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
            .background(DrovaPrimary)
            .padding(start = 16.dp, end = 16.dp, top = 34.dp, bottom = 14.dp)
            .drovaEntrance(index = 0, riseDp = 6f)
            .testTag("drova_browse_header")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isArabic) "دروفا" else "DROVA",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = DrovaPillYellow
                ),
                modifier = Modifier
                    .border(2.dp, DrovaPillYellow, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = deliveryPromise,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                DrovaApprovedMark(size = 30.dp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (isArabic) "يوصل على" else "Delivering to",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.5.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = addressLabel,
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .clickable { onSearchClick() }
                    .testTag("drova_header_search"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = if (isArabic) "بحث" else "Search",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/** The mint line that sits under the header in the approved design. */
@Composable
fun DrovaOfferStrip(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(DrovaMint)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = DrovaTurquoiseHover
            )
        )
    }
}

/** "شوف الأقسام" with its "شوف الكل" link, the same line the mockup uses above every section. */
@Composable
fun DrovaSectionHead(
    title: String,
    action: String?,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Black,
                color = DrovaTextPrimary
            )
        )
        if (action != null) {
            Text(
                text = action,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DrovaPrimary
                ),
                modifier = if (onAction != null) Modifier.clickable { onAction() } else Modifier
            )
        }
    }
}

/** The four category cards: 82 wide, 14 rounded, their own wash and picture. */
@Composable
fun DrovaCategoryRow(
    tiles: List<DrovaCategoryTile>,
    selectedLabel: String,
    isArabic: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        tiles.forEachIndexed { tileIndex, tile ->
            val label = if (isArabic) tile.labelAr else tile.labelEn
            val isSelected = selectedLabel == tile.labelAr
            Column(
                modifier = Modifier
                    .width(82.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tile.wash)
                    .clickable { onSelect(tile.labelAr) }
                    .padding(start = 5.dp, end = 5.dp, top = 7.dp, bottom = 8.dp)
                    .drovaEntrance(index = tileIndex + 1, riseDp = 6f)
                    .testTag("drova_category_${tile.labelAr}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(tile.imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(44.dp)
                        .width(56.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) DrovaTurquoiseHover else DrovaTextPrimary
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

/** The gold "اكتشف عالم دروفا" card from the approved design. */
@Composable
fun DrovaGoldPromo(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DrovaGold)
            .drovaShimmer()
            .drovaEntrance(index = 1, riseDp = 8f)
            .padding(horizontal = 14.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = DrovaGoldInk
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtitle,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = DrovaGoldSubInk
            ),
            textAlign = TextAlign.Center
        )
    }
}

/** The four sections, in the order فارس set: restaurants, supermarket, cafes, pharmacies. */
val drovaHomeCategoryTiles = listOf(
    DrovaCategoryTile("مطاعم", "Restaurants", com.example.R.drawable.cat_meat, Color(0xFFE7F5EE)),
    DrovaCategoryTile("سوبر ماركت", "Supermarket", com.example.R.drawable.cat_dairy, Color(0xFFFBF0D9)),
    DrovaCategoryTile("كافيهات", "Cafes", com.example.R.drawable.cat_drinks, Color(0xFFEAF1F8)),
    DrovaCategoryTile("صيدليات", "Pharmacies", com.example.R.drawable.cat_more, Color(0xFFF7E9E7))
)

/** A hairline the cards in the grid use, the same one the mockup draws. */
internal val DrovaCardLine = Color(0xFFE7F0D8)

/**
 * One store in the two-up grid of the approved design: the picture with its saving badge and the
 * round add button, the name, the rating and the delivery window, then the money line.
 */
@Composable
fun DrovaStoreCard(
    restaurant: Restaurant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0
) {
    val isAr = DrovaLanguageManager.currentLanguage == AppLanguage.ARABIC
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.5.dp, DrovaCardLine, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(bottom = 8.dp)
            .drovaEntrance(index = index, riseDp = 10f)
            .testTag("store_card_${restaurant.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            if (!restaurant.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = restaurant.imageUrl,
                    contentDescription = restaurant.nameAr,
                    placeholder = painterResource(drovaDishPhoto(restaurant.id)),
                    fallback = painterResource(drovaDishPhoto(restaurant.id)),
                    error = painterResource(drovaDishPhoto(restaurant.id)),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(drovaDishPhoto(restaurant.id)),
                    contentDescription = restaurant.nameAr,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFDEBC8))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isAr) "وفّر ${drovaCount(restaurant.deliveryFeeEgp)} ج" else "Save ${restaurant.deliveryFeeEgp.toInt()} EGP",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF8A5B06)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(y = 14.dp)
                    .padding(start = 8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(DrovaPrimary)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }

        Text(
            text = if (isAr) restaurant.nameAr else restaurant.nameEn,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = DrovaTextPrimary,
                lineHeight = 16.sp
            ),
            maxLines = 2,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(start = 8.dp, end = 8.dp, top = 9.dp)
                .heightIn(min = 21.dp)
        )

        Row(
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (restaurant.rating > 0f) "★ " + drovaDigits(String.format(java.util.Locale.US, "%.1f", restaurant.rating)) else if (isAr) "جديد" else "New",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    color = DrovaTurquoiseHover
                )
            )
            Text(
                text = " · " + if (isAr) drovaDeliveryWindow(restaurant.deliveryTimeMin) else drovaDeliveryWindowEn(restaurant.deliveryTimeMin),
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    color = DrovaTextPrimary.copy(alpha = 0.6f)
                ),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }

        if (restaurant.minOrderEgp > 0.0) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = drovaPrice(restaurant.minOrderEgp),
                style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = DrovaPrimary
                )
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (isAr) "الحد الأدنى" else "min",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    color = DrovaTextPrimary.copy(alpha = 0.5f)
                )
            )
        }
        }
    }
}
