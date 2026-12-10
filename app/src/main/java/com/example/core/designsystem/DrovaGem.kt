package com.example.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.CairoFamily
import com.example.ui.drova.PoppinsFamily

/**
 * The owner's approved Drova interface language: deep green ground, near-black green cards,
 * a lime accent for every primary action and a teal secondary for calls and avatars.
 * Every colour and size here is read off the approved screens; screens compose these
 * pieces instead of drawing their own, so one change keeps all of them in step.
 */
object GemColor {
    /** Page ground behind every screen. */
    val Page = Color(0xFF001F17)

    /** Card and sheet surface. */
    val Card = Color(0xFF00281D)

    /** One step lighter, for inner chips and inset rows. */
    val CardAlt = Color(0xFF01291E)

    /** Inactive chips, search field, nav ground. */
    val Chip = Color(0xFF0A2E24)

    /** The accent the owner's screens use for primary actions and active states. */
    val Lime = Color(0xFFC8EF0C)

    /** Text and icons that sit on lime. */
    val OnLime = Color(0xFF08240F)

    /** Secondary accent: call buttons, avatar, camera. */
    val Teal = Color(0xFF0A9C7B)
    val TealDeep = Color(0xFF04352A)

    /** Body copy. */
    val Text = Color(0xFFF2F7F4)

    /** Labels, secondary lines, timestamps. */
    val Muted = Color(0xFF9DB3AA)

    /** Hairlines between rows. */
    val Border = Color(0xFF134335)
    val BorderSoft = Color(0xFF0E3B2E)

    /** Warning card (captain's active order). */
    val Amber = Color(0xFFF2C94C)
    val AmberBg = Color(0xFF2A270F)
    val AmberBorder = Color(0xFF6E5A1A)

    val Danger = Color(0xFFF2695C)
    val DangerBg = Color(0xFF2C1614)

    /** Ground of the approved map card. */
    val MapGround = Color(0xFF102227)
    val Route = Color(0xFF059D77)

    val Scrim = Color(0xCC00160F)
}

object GemType {
    private fun cairo(weight: FontWeight, size: Int, line: Int, color: Color = GemColor.Text) =
        androidx.compose.ui.text.TextStyle(
            fontFamily = CairoFamily,
            fontWeight = weight,
            fontSize = size.sp,
            lineHeight = line.sp,
            color = color
        )

    /** Screen title in the top bar. */
    val screenTitle = cairo(FontWeight.Bold, 20, 28)
    val cardTitle = cairo(FontWeight.Bold, 16, 24)
    val body = cairo(FontWeight.Normal, 14, 22)
    val bodyStrong = cairo(FontWeight.SemiBold, 14, 22)
    val small = cairo(FontWeight.Normal, 12, 18, GemColor.Muted)
    val smallStrong = cairo(FontWeight.SemiBold, 12, 18, GemColor.Muted)
    val label = cairo(FontWeight.SemiBold, 13, 20, GemColor.Muted)
    val button = cairo(FontWeight.Bold, 16, 22)
    val chip = cairo(FontWeight.SemiBold, 13, 18)
    val price = androidx.compose.ui.text.TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = GemColor.Text
    )
    val priceLarge = androidx.compose.ui.text.TextStyle(
        fontFamily = PoppinsFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        color = GemColor.Lime
    )
}

object GemSize {
    val screenPad = 16.dp
    val cardRadius = 20.dp
    val innerRadius = 16.dp
    val chipHeight = 38.dp
    val buttonHeight = 56.dp
    val topBarHeight = 56.dp
    val navHeight = 66.dp
}

/**
 * Page ground plus the approved top bar and bottom bar. Screens pass their scrolling
 * content; the bars stay put the way they do in the owner's screens.
 */
@Composable
fun GemScreen(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Column(modifier.fillMaxSize().background(GemColor.Page)) {
        if (topBar != null) {
            Box(Modifier.statusBarsPadding()) { topBar() }
        } else {
            Spacer(Modifier.statusBarsPadding())
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            content(PaddingValues(0.dp))
        }
        if (bottomBar != null) {
            Box(Modifier.navigationBarsPadding()) { bottomBar() }
        }
    }
}

/**
 * The approved top bar: back chevron hard against the right edge, centred bold title,
 * and an optional small chip on the far left (الكابتن / مباشر).
 */
@Composable
fun GemTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    chip: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(GemSize.topBarHeight)
            .padding(horizontal = GemSize.screenPad),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            GemBackChevron(onBack)
        } else {
            Spacer(Modifier.width(32.dp))
        }
        Text(
            text = title,
            style = GemType.screenTitle,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(Modifier.width(32.dp)) { chip?.invoke() }
    }
}

/** Thin right-pointing chevron: the way back in this right-to-left app. */
@Composable
fun GemBackChevron(onBack: () -> Unit, tint: Color = GemColor.Text) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onBack),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = "رجوع",
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
    }
}

/** The card the owner's screens are built from: deep green, 20dp corners, hairline edge. */
@Composable
fun GemCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    color: Color = GemColor.Card,
    borderColor: Color = GemColor.BorderSoft,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(GemSize.cardRadius))
            .background(color)
            .border(1.dp, borderColor, RoundedCornerShape(GemSize.cardRadius))
            .padding(padding),
        content = content
    )
}

/** Lime pill: the one primary action on a screen. */
@Composable
fun GemLimeButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    /** A pill on most screens; designs that draw a rounded rectangle pass their radius. */
    cornerRadius: androidx.compose.ui.unit.Dp = GemSize.buttonHeight / 2,
    /** True when the design puts the icon after the label (the trailing end in this app). */
    iconAtEnd: Boolean = false,
    onClick: () -> Unit
) {
    val bg = if (enabled) GemColor.Lime else GemColor.Lime.copy(alpha = 0.35f)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(GemSize.buttonHeight)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null && !iconAtEnd) {
            Icon(icon, contentDescription = null, tint = GemColor.OnLime, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = GemType.button.copy(color = GemColor.OnLime))
        if (icon != null && iconAtEnd) {
            Spacer(Modifier.width(8.dp))
            Icon(icon, contentDescription = null, tint = GemColor.OnLime, modifier = Modifier.size(20.dp))
        }
    }
}

/** Outlined pill: the second action, lime or white outline per the owner's screens. */
@Composable
fun GemOutlineButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    contentColor: Color = GemColor.Text,
    borderColor: Color = GemColor.Border,
    height: androidx.compose.ui.unit.Dp = 50.dp,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = GemType.button.copy(color = contentColor))
    }
}

/** Selectable pill used for filters, sizes and payment methods. */
@Composable
fun GemSelectChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val bg = if (selected) GemColor.Lime else Color.Transparent
    val fg = if (selected) GemColor.OnLime else GemColor.Text
    Row(
        modifier = modifier
            .height(GemSize.chipHeight)
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(
                1.dp,
                if (selected) Color.Transparent else GemColor.Border,
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = text, style = GemType.chip.copy(color = fg), maxLines = 1)
        if (icon != null) {
            Spacer(Modifier.width(6.dp))
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        }
    }
}

/** Small status pill inside a card (في الطريق / تم التسليم). */
@Composable
fun GemStatusPill(
    text: String,
    lime: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (lime) GemColor.Lime else GemColor.Chip)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = GemType.chip.copy(
                color = if (lime) GemColor.OnLime else GemColor.Muted,
                fontSize = 12.sp
            )
        )
    }
}

/** The tiny outlined chip the top bar carries (الكابتن / مباشر). */
@Composable
fun GemTopChip(text: String, dot: Color? = null) {
    Row(
        modifier = Modifier
            .height(26.dp)
            .clip(RoundedCornerShape(50))
            .border(1.dp, GemColor.Border, RoundedCornerShape(50))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, style = GemType.smallStrong.copy(color = GemColor.Muted, fontSize = 11.sp))
    }
}

@Composable
fun GemDivider(modifier: Modifier = Modifier, color: Color = GemColor.Border) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

/** Label on the right, value on the left: the summary rows in cart, checkout and orders. */
@Composable
fun GemKeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = GemColor.Text,
    valueWeight: FontWeight = FontWeight.SemiBold,
    labelColor: Color = GemColor.Muted
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = GemType.body.copy(color = labelColor), modifier = Modifier.weight(1f))
        Text(value, style = GemType.price.copy(color = valueColor, fontWeight = valueWeight))
    }
}

/** Rounded square icon button: calls, camera, quick actions. */
@Composable
fun GemIconCircle(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 44.dp,
    background: Color = GemColor.Teal,
    tint: Color = Color.White,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(size * 0.45f))
    }
}

/** Quantity stepper: outlined pill with minus, count and plus. */
@Composable
fun GemStepper(
    quantity: Int,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .border(1.dp, GemColor.Border, RoundedCornerShape(50))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) {
            Text("−", style = GemType.body.copy(color = GemColor.Muted, fontSize = 18.sp))
        }
        Text(
            text = "$quantity",
            style = GemType.bodyStrong.copy(color = GemColor.Text),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(24.dp)
        )
        Box(
            Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) {
            Text("+", style = GemType.bodyStrong.copy(color = GemColor.Lime, fontSize = 18.sp))
        }
    }
}

/** Section heading with an optional lime "see all" action on the far side. */
@Composable
fun GemSectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = GemType.cardTitle.copy(fontSize = 18.sp), modifier = Modifier.weight(1f))
        if (action != null) {
            Text(
                text = "← $action",
                style = GemType.chip.copy(color = GemColor.Lime),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = onAction != null) { onAction?.invoke() }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

/** One tab of the approved bottom bar. */
data class GemNavItem(val label: String, val icon: ImageVector, val badge: Int = 0)

@Composable
fun GemBottomNav(
    items: List<GemNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(Modifier.fillMaxWidth().background(GemColor.Card)) {
        GemDivider(color = GemColor.BorderSoft)
        Row(
            modifier = Modifier.fillMaxWidth().height(GemSize.navHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val active = index == selectedIndex
                val tint = if (active) GemColor.Lime else GemColor.Muted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Icon(item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(24.dp))
                        if (item.badge > 0) {
                            Box(
                                Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(GemColor.Lime),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${item.badge}",
                                    style = GemType.smallStrong.copy(color = GemColor.OnLime, fontSize = 9.sp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        item.label,
                        style = GemType.small.copy(color = tint, fontSize = 11.sp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/** Empty, loading and error states keep the same card language as the filled screens. */
@Composable
fun GemStateCard(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    accent: Color = GemColor.Teal,
    action: (@Composable () -> Unit)? = null
) {
    GemCard(modifier = modifier, padding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GemIconCircle(icon, null, size = 56.dp, background = accent.copy(alpha = 0.18f), tint = accent)
            Spacer(Modifier.height(12.dp))
            Text(title, style = GemType.cardTitle, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(body, style = GemType.small, textAlign = TextAlign.Center)
            if (action != null) {
                Spacer(Modifier.height(16.dp))
                action()
            }
        }
    }
}

/** A row of the approved list cards: icon or thumb on the right, text, chevron on the left. */
@Composable
fun GemListRow(
    title: String,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = GemType.bodyStrong.copy(color = GemColor.Text))
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = GemType.small)
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}
