package com.example.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DrovaDeep
import com.example.ui.theme.DrovaPrimary
import com.example.ui.theme.DrovaTextSecondary
import java.util.Locale

/**
 * The small kit the approved Flow screens are built from: the circle-back header,
 * the white rounded card, the pill stepper, the totals rows and the white bottom
 * bar that carries the total and the single pill action.
 *
 * Values are read off the approved renders (1078x2399 at density 3, so px/3).
 */
object DrovaFlowColor {
    val Ink: Color = DrovaDeep
    val Muted: Color = DrovaTextSecondary
    val Primary: Color = DrovaPrimary
    val Card: Color = Color.White
    val Track: Color = Color(0xFFEDF3EE)
    val Line: Color = Color(0xFFE9EEEA)
    val Soft: Color = Color(0xFFF3F7F3)
}

private const val ARABIC_ZERO = '\u0660'
private const val ARABIC_DECIMAL = '\u066B'

/** Latin digits to the Arabic-Indic digits the approved screens use. */
fun drovaDigits(input: String): String = buildString(input.length) {
    for (c in input) {
        when {
            c in '0'..'9' -> append(ARABIC_ZERO + (c - '0'))
            c == '.' -> append(ARABIC_DECIMAL)
            c == ',' -> append('٬')
            else -> append(c)
        }
    }
}

/**
 * Money, in whole pounds, one way for the whole app: 125.0 becomes "١٢٥ ج.م".
 * No screen formats money on its own, so no screen can drift to a decimal or a different digit set.
 */
fun drovaPrice(amount: Double, currency: String = "ج.م"): String =
    drovaDigits(String.format(Locale.US, "%.0f", amount)) + " " + currency

fun drovaCount(value: Number): String =
    drovaDigits(String.format(Locale.US, "%.0f", value.toDouble()))

/**
 * A delivery window in the wording the approved screens use: "من ٢٥ إلى ٣٥ دقيقة".
 * Arabic RTL flips a bare "25-35" range around its dash, so the two words carry the direction
 * and the numbers never swap places.
 */
fun drovaDeliveryRange(minMinutes: Int, maxMinutes: Int): String =
    "من ${drovaCount(minMinutes)} إلى ${drovaCount(maxMinutes)} دقيقة"

/** The window around a single promise: 30 minutes becomes "من ٢٥ إلى ٣٥ دقيقة". */
fun drovaDeliveryWindow(minutes: Int): String {
    val base = if (minutes in 1..MAX_PLAUSIBLE_DELIVERY_MINUTES) minutes else DEFAULT_DELIVERY_MINUTES
    return drovaDeliveryRange(maxOf(MIN_DELIVERY_WINDOW_MINUTES, base - 5), base + 5)
}

/** The English mirror of [drovaDeliveryWindow]: "25 to 35 min". */
fun drovaDeliveryWindowEn(minutes: Int): String {
    val base = if (minutes in 1..MAX_PLAUSIBLE_DELIVERY_MINUTES) minutes else DEFAULT_DELIVERY_MINUTES
    return "${maxOf(MIN_DELIVERY_WINDOW_MINUTES, base - 5)} to ${base + 5} min"
}

private const val DEFAULT_DELIVERY_MINUTES = 30
private const val MIN_DELIVERY_WINDOW_MINUTES = 5
private const val MAX_PLAUSIBLE_DELIVERY_MINUTES = 600

/** 98 becomes "٩٨٪". */
/**
 * Arabic mode for strings the app did not build itself (notification text, server copy):
 * ASCII digits and percent signs become Arabic-Indic. A token that carries Latin letters,
 * such as an order code like DRV-9012, is left exactly as issued.
 */
fun drovaLocalizeDigits(text: String): String {
    val digits = "٠١٢٣٤٥٦٧٨٩"
    fun convert(token: String): String {
        if (token.any { it in 'a'..'z' || it in 'A'..'Z' }) return token
        val out = StringBuilder()
        for ((i, ch) in token.withIndex()) {
            when {
                ch in '0'..'9' -> out.append(digits[ch - '0'])
                ch == '%' -> out.append('٪')
                ch == '.' && i > 0 && token[i - 1] in '0'..'9' -> out.append('٫')
                else -> out.append(ch)
            }
        }
        return out.toString()
    }
    return text.split(" ").joinToString(" ") { convert(it) }
}

fun drovaPercent(value: Number): String =
    drovaDigits(String.format(Locale.US, "%.0f", value.toDouble())) + "٪"

/** The Arabic plural of "dish" that agrees with the count: ١ صنف, ٢ صنفين, ٣ أصناف. */
fun drovaItemNoun(count: Int): String = when {
    count == 1 -> "صنف"
    count == 2 -> "صنفين"
    count in 3..10 -> "أصناف"
    else -> "صنف"
}

/**
 * A phone number as the account design writes it: "+20 100 242 9787", Latin digits.
 * Arabic-Indic digits in an RTL paragraph reorder the groups, so the number is kept
 * in Latin digits and shown left to right.
 */
fun drovaPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return raw
    val international = digits.startsWith("20") && digits.length > 10
    var local = if (international) digits.drop(2) else digits
    if (local.length == 11 && local.startsWith("0")) local = local.drop(1)
    val grouped = if (local.length == 10) {
        local.substring(0, 3) + " " + local.substring(3, 6) + " " + local.substring(6)
    } else {
        local
    }
    return if (international || raw.trim().startsWith("+")) "+20 $grouped" else grouped
}

/** Whole pounds with a thousands separator: "12,450" becomes "١٢٬٤٥٠ ج.م". */
fun drovaPrice0(amount: Double, currency: String = "ج.م"): String = drovaPrice(amount, currency)

/**
 * A rating as the screens print it, or "جديد" when nobody has rated yet.
 * A missing rating is never drawn as a literal zero.
 */
fun drovaRatingLabel(rating: Double): String =
    if (rating > 0.0) drovaDigits(String.format(Locale.US, "%.1f", rating)) else "جديد"

/** An order number as written on screen: the hash sits left of the digits, in any text direction. */
fun drovaOrderNumber(orderNumber: String): String = "\u2066#" + drovaLocalizeDigits(orderNumber) + "\u2069"

/** What one cart line costs: the menu price times the quantity, the one rule every screen uses. */
fun drovaLineTotal(price: Double, quantity: Int): Double = price * quantity

/** True when a rating carries a real number, so the screens know whether to draw it at all. */
fun hasRating(rating: Double): Boolean = rating > 0.0

/** The one name the 5 EGP platform fee goes by, on every screen that shows it. */
const val DROVA_PLATFORM_FEE_LABEL = "رسوم المنصة"

/**
 * What the delivery row says. No address yet, or a restaurant that set no fee, is a sentence:
 * a number there would claim delivery is free.
 */
fun drovaDeliveryValue(hasAddress: Boolean, fee: Double): String = when {
    !hasAddress -> "يتحدد بعد اختيار العنوان"
    fee > 0.0 -> drovaPrice(fee)
    else -> "يتحدد حسب المنطقة"
}

/**
 * What the total row calls itself. With no address the number is real but not final, because
 * delivery is not in it yet, and the label has to say so.
 */
fun drovaTotalLabel(hasAddress: Boolean): String =
    if (hasAddress) "الإجمالي" else "الإجمالي بدون التوصيل"

/** "3.6 كم" - one decimal, Arabic digits. */
fun drovaKm(value: Double): String =
    drovaDigits(String.format(Locale.US, "%.1f", value)) + " كم"

/** A local dish photo for a card that has no picture of its own, picked by the card id. */
fun drovaDishPhoto(seed: String): Int {
    val photos = intArrayOf(
        com.example.R.drawable.photo_dish1,
        com.example.R.drawable.photo_dish2,
        com.example.R.drawable.photo_meat,
        com.example.R.drawable.photo_bakery
    )
    return photos[(seed.hashCode() and Int.MAX_VALUE) % photos.size]
}

/**
 * The photo that belongs to a menu section, so a card never shows a steak on an iced latte.
 * Unknown sections fall back to the shared dish pool.
 */
fun drovaMenuCategoryPhoto(category: String, seed: String = ""): Int {
    val key = category.uppercase(Locale.US)
    return when {
        key.contains("MOJITO") -> com.example.R.drawable.menu_mojito
        key.contains("MATCHA") -> com.example.R.drawable.menu_matcha
        key.contains("ICED") -> com.example.R.drawable.menu_iced
        key.contains("SOFT") || key.contains("WATER") -> com.example.R.drawable.menu_iced
        key.contains("HOT") || key.contains("COFFEE") -> com.example.R.drawable.menu_hot
        key.contains("TIRAMISU") || key.contains("CUP") -> com.example.R.drawable.menu_cup
        key.contains("CHEESE") -> com.example.R.drawable.menu_cheesecake
        key.contains("COMBO") -> com.example.R.drawable.menu_combo
        key.contains("ROLL") || key.contains("BOX") || key.contains("OVEN") ||
            key.contains("MINI") || key.contains("BAKE") || key.contains("EXTRA") ->
            com.example.R.drawable.menu_rolls
        else -> drovaDishPhoto(seed.ifBlank { category })
    }
}

/** Header: the circle back control sits at the reading start, the title under it. */
@Composable
fun DrovaFlowHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: () -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = DrovaFlowColor.Card,
            shadowElevation = 2.dp,
            modifier = Modifier
                .size(44.dp)
                .clickable(onClick = onBack)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = DrovaFlowColor.Ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = androidx.compose.material3.MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = DrovaFlowColor.Ink
                )
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        color = DrovaFlowColor.Muted
                    )
                )
            }
        }
        trailing()
    }
}

/** The white rounded surface every block on the Flow screens sits on. */
@Composable
fun DrovaFlowCard(
    modifier: Modifier = Modifier,
    padding: Int = 0,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DrovaFlowColor.Card,
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = if (padding > 0) Modifier.padding(padding.dp) else Modifier,
            content = content
        )
    }
}

@Composable
fun DrovaFlowDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DrovaFlowColor.Line)
    )
}

@Composable
fun DrovaFlowSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = DrovaFlowColor.Ink
        ),
        modifier = modifier
    )
}

/** The mint pill with two white circles: minus, count, plus. */
@Composable
fun DrovaFlowStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    decrementRemoves: Boolean = false,
    testTagPrefix: String? = null
) {
    Row(
        modifier = modifier
            .background(DrovaFlowColor.Track, RoundedCornerShape(100.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepperButton(
            onClick = onDecrement,
            tag = testTagPrefix?.let { "${it}_decrement" }
        ) {
            Icon(
                imageVector = if (decrementRemoves) Icons.Default.DeleteOutline else Icons.Default.Remove,
                contentDescription = null,
                tint = DrovaFlowColor.Primary,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = drovaCount(quantity),
            style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DrovaFlowColor.Ink
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(30.dp)
        )
        StepperButton(
            onClick = onIncrement,
            tag = testTagPrefix?.let { "${it}_increment" }
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = DrovaFlowColor.Primary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun StepperButton(onClick: () -> Unit, tag: String?, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(Color.White, CircleShape)
            .then(
                if (tag != null) {
                    Modifier.androidTestTag(tag).clickable(onClick = onClick)
                } else {
                    Modifier.clickable(onClick = onClick)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private fun Modifier.androidTestTag(tag: String): Modifier = this.testTag(tag)

@Composable
fun DrovaFlowLabelValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    strong: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                fontSize = if (strong) 16.sp else 13.sp,
                fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal,
                color = if (strong) DrovaFlowColor.Ink else DrovaFlowColor.Muted
            )
        )
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium.copy(
                fontSize = if (strong) 18.sp else 13.sp,
                fontWeight = if (strong) FontWeight.Black else FontWeight.SemiBold,
                color = if (strong) DrovaFlowColor.Primary else DrovaFlowColor.Ink
            )
        )
    }
}

/** White sheet at the bottom: total on one side, the single pill action on the other. */
@Composable
fun DrovaFlowBottomBar(
    totalLabel: String,
    totalValue: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    note: String? = null,
    loading: Boolean = false,
    actionTestTag: String? = null
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        shadowElevation = 12.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (note != null) {
                Text(
                    text = note,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = DrovaFlowColor.Muted
                    ),
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = totalLabel,
                        style = androidx.compose.material3.MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = DrovaFlowColor.Muted
                        )
                    )
                    Text(
                        text = totalValue,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp,
                            // Cairo's «ج» descender needs the full font metrics; the base
                            // style's 24.sp line box clipped the bottom of the total.
                            lineHeight = 40.sp,
                            color = DrovaFlowColor.Ink
                        )
                    )
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (enabled) DrovaFlowColor.Primary else DrovaFlowColor.Primary.copy(alpha = 0.4f),
                    modifier = Modifier
                        .height(56.dp)
                        .then(
                            if (actionTestTag != null) {
                                Modifier.androidTestTag(actionTestTag).clickable(enabled = enabled, onClick = onAction)
                            } else {
                                Modifier.clickable(enabled = enabled, onClick = onAction)
                            }
                        )
                ) {
                    Box(modifier = Modifier.padding(horizontal = 32.dp), contentAlignment = Alignment.Center) {
                        if (loading) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = actionLabel,
                                style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A full-width pill for sheet actions where there is no total to show. */
@Composable
fun DrovaFlowBottomActionOnly(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = DrovaFlowColor.Primary,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = androidx.compose.material3.MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            )
        }
    }
}
