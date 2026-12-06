package com.example.ui.drova

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------- buttons

@Composable
fun DrovaPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(DrovaSize.button),
        shape = RoundedCornerShape(DrovaRadius.pill),
        color = if (enabled) DrovaColors.Lemon else DrovaColors.LemonSoft,
        onClick = onClick,
        enabled = enabled
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = DrovaColors.TextOnLemon, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(DrovaSpace.sm))
            }
            Text(text, style = DrovaText.button, color = DrovaColors.TextOnLemon)
        }
    }
}

@Composable
fun DrovaSecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(DrovaSize.button),
        shape = RoundedCornerShape(DrovaRadius.pill),
        color = Color.Transparent,
        border = BorderStroke(1.dp, DrovaColors.Purple),
        onClick = onClick
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text, style = DrovaText.button, color = DrovaColors.TextOnLemon)
        }
    }
}

// ---------------------------------------------------------------- inputs

@Composable
fun DrovaTextField(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onValueChange: (String) -> Unit = {}
) {
    Column(modifier) {
        Text(label, style = DrovaText.small, color = DrovaColors.TextMuted)
        Spacer(Modifier.height(DrovaSpace.xs))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = DrovaSize.field),
            shape = RoundedCornerShape(DrovaRadius.md),
            placeholder = { Text(placeholder, style = DrovaText.small) },
            leadingIcon = leadingIcon?.let {
                { Icon(it, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(DrovaSize.icon)) }
            },
            trailingIcon = trailing,
            singleLine = true,
            keyboardOptions = keyboardOptions,
            textStyle = DrovaText.body,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DrovaColors.White,
                unfocusedContainerColor = DrovaColors.White,
                focusedBorderColor = DrovaColors.Purple,
                unfocusedBorderColor = DrovaColors.Divider,
                cursorColor = DrovaColors.Purple
            )
        )
    }
}

@Composable
fun DrovaSearchField(
    value: String,
    modifier: Modifier = Modifier,
    placeholder: String = "دور على مطعم أو أكلة",
    onValueChange: (String) -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(DrovaRadius.pill),
        color = DrovaColors.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(DrovaSize.field)
                .padding(horizontal = DrovaSpace.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = DrovaColors.TextMuted, modifier = Modifier.size(DrovaSize.icon))
            Spacer(Modifier.width(DrovaSpace.sm))
            Text(
                if (value.isEmpty()) placeholder else value,
                style = DrovaText.body,
                color = if (value.isEmpty()) DrovaColors.TextMuted else DrovaColors.Ink
            )
        }
    }
}

// ---------------------------------------------------------------- surfaces

@Composable
fun DrovaCard(
    modifier: Modifier = Modifier,
    color: Color = DrovaColors.White,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val base = modifier.clip(RoundedCornerShape(DrovaRadius.lg))
    Surface(
        modifier = if (onClick != null) base.clickable { onClick() } else base,
        shape = RoundedCornerShape(DrovaRadius.lg),
        color = color,
        content = content
    )
}

/** Real bundled photograph. Photos are local CC0 files under res/drawable-nodpi. */
@Composable
fun DrovaPhoto(
    modifier: Modifier = Modifier,
    photoRes: Int = 0,
    shape: Shape = RoundedCornerShape(DrovaRadius.lg),
    contentDescription: String? = null,
    scale: ContentScale = ContentScale.Crop
) {
    if (photoRes != 0) {
        Image(
            painter = painterResource(id = photoRes),
            contentDescription = contentDescription,
            contentScale = scale,
            modifier = modifier.clip(shape)
        )
    } else {
        Box(
            modifier = modifier
                .clip(shape)
                .background(DrovaColors.SurfaceAlt)
        )
    }
}

@Composable
fun DrovaChip(
    text: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(DrovaRadius.pill),
        color = if (selected) DrovaColors.Purple else DrovaColors.White,
        border = if (selected) null else BorderStroke(1.dp, DrovaColors.Divider),
        onClick = onClick
    ) {
        Text(
            text,
            style = DrovaText.small.copy(color = if (selected) DrovaColors.White else DrovaColors.Ink),
            modifier = Modifier.padding(horizontal = DrovaSpace.lg, vertical = DrovaSpace.sm)
        )
    }
}

@Composable
fun DrovaBadge(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = DrovaColors.Lemon,
    textColor: Color = DrovaColors.Purple
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(DrovaRadius.pill), color = background) {
        Text(
            text,
            style = DrovaText.caption.copy(color = textColor),
            modifier = Modifier.padding(horizontal = DrovaSpace.sm, vertical = DrovaSpace.xxs)
        )
    }
}

// ---------------------------------------------------------------- chrome

@Composable
fun DrovaTopBar(
    title: String = "",
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(DrovaSize.appBar),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(shape = CircleShape, color = DrovaColors.White, modifier = Modifier.size(38.dp), onClick = onBack) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = DrovaColors.Ink, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(DrovaSpace.md))
        }
        Text(title, style = DrovaText.h6, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        action?.invoke()
    }
}

@Composable
fun DrovaBottomBar(
    items: List<Pair<ImageVector, String>>,
    modifier: Modifier = Modifier,
    selectedIndex: Int = 0,
    onSelect: (Int) -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DrovaColors.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(DrovaSize.navBar)
                .padding(horizontal = DrovaSpace.sm),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val active = index == selectedIndex
                val tint = if (active) DrovaColors.Primary else DrovaColors.TextMuted
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(DrovaRadius.lg))
                        .clickable { onSelect(index) }
                        .padding(horizontal = DrovaSpace.md, vertical = DrovaSpace.xs)
                ) {
                    Icon(item.first, contentDescription = item.second, tint = tint, modifier = Modifier.size(DrovaSize.icon))
                    Spacer(Modifier.height(2.dp))
                    Text(item.second, style = DrovaText.caption.copy(fontSize = 10.sp, color = tint))
                }
            }
        }
    }
}

// ---------------------------------------------------------------- small parts

@Composable
fun DrovaSectionHeader(title: String, action: String? = null, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = DrovaText.h6, modifier = Modifier.weight(1f))
        if (action != null) {
            Text(action, style = DrovaText.small.copy(color = DrovaColors.Purple))
        }
    }
}

@Composable
fun DrovaRating(value: String = "4.8", modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = DrovaColors.Star, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(DrovaSpace.xxs))
        Text(value, style = DrovaText.caption.copy(color = DrovaColors.Ink))
    }
}

@Composable
fun DrovaQtyStepper(
    quantity: Int = 1,
    modifier: Modifier = Modifier,
    onDecrease: () -> Unit = {},
    onIncrease: () -> Unit = {}
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(DrovaRadius.pill), color = DrovaColors.LemonSoft) {
        Row(
            modifier = Modifier.padding(horizontal = DrovaSpace.xs, vertical = DrovaSpace.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(DrovaColors.White)
                    .clickable { onDecrease() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Remove, contentDescription = "أقل", tint = DrovaColors.Purple, modifier = Modifier.size(14.dp)) }
            Text(
                quantity.toString(),
                style = DrovaText.bodyStrong.copy(fontFamily = PoppinsFamily),
                modifier = Modifier.widthIn(min = 30.dp),
                textAlign = TextAlign.Center
            )
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(DrovaColors.Purple)
                    .clickable { onIncrease() },
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Add, contentDescription = "أكتر", tint = DrovaColors.White, modifier = Modifier.size(14.dp)) }
        }
    }
}

@Composable
fun DrovaPrice(text: String, modifier: Modifier = Modifier, large: Boolean = false) {
    Text(text, style = if (large) DrovaText.priceLarge else DrovaText.price, modifier = modifier)
}

@Composable
fun DrovaDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DrovaColors.Divider.copy(alpha = 0.6f))
    )
}

@Composable
fun DrovaDot(color: Color = DrovaColors.Success, dotSize: Int = 8) {
    Box(
        Modifier
            .size(dotSize.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun DrovaPill(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(DrovaRadius.pill), color = DrovaColors.White) {
        Row(
            Modifier.padding(horizontal = DrovaSpace.md, vertical = DrovaSpace.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = DrovaColors.Purple, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(DrovaSpace.xs))
            Text(label, style = DrovaText.caption.copy(color = DrovaColors.Ink))
        }
    }
}
