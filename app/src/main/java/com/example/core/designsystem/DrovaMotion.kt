package com.example.core.designsystem

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/**
 * DROVA motion: short, quiet and one-shot.
 *
 * Nothing loops, nothing overshoots and nothing eases with a bounce. A screen is completely still
 * once it has arrived, so the layout the owner approved never moves and a screenshot is always the
 * settled frame.
 */
object DrovaMotion {
    /** How long a single element takes to settle. */
    const val ENTRANCE_MILLIS = 240

    /** Gap between two neighbouring elements, so a row arrives as a row and not as a wave. */
    const val STAGGER_MILLIS = 40

    /** One light sweep across the offer card when the page opens. */
    const val SHIMMER_MILLIS = 1250

    /** Elements past this position share the last delay, so a long list never crawls in. */
    const val MAX_STAGGER_STEPS = 6
}

/**
 * Fade and rise into place once, on first composition.
 *
 * [index] staggers neighbours; the rise is in density independent pixels so it is the same gesture
 * on every screen.
 */
@Composable
fun Modifier.drovaEntrance(index: Int = 0, riseDp: Float = 8f): Modifier {
    var arrived by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val step = index.coerceIn(0, DrovaMotion.MAX_STAGGER_STEPS)
        if (step > 0) delay(step.toLong() * DrovaMotion.STAGGER_MILLIS)
        arrived = true
    }
    val progress by animateFloatAsState(
        targetValue = if (arrived) 1f else 0f,
        animationSpec = tween(durationMillis = DrovaMotion.ENTRANCE_MILLIS, easing = FastOutSlowInEasing),
        label = "drova-entrance"
    )
    return this.graphicsLayer {
        alpha = 0.55f + 0.45f * progress
        translationY = (1f - progress) * riseDp * density
    }
}

/**
 * One soft band of light crossing the surface, used on the offer card only. It runs once, adds no
 * colour of its own and draws nothing once it has passed.
 */
@Composable
fun Modifier.drovaShimmer(startDelayMillis: Int = 140): Modifier {
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (startDelayMillis > 0) delay(startDelayMillis.toLong())
        running = true
    }
    val sweep by animateFloatAsState(
        targetValue = if (running) 1f else 0f,
        animationSpec = tween(durationMillis = DrovaMotion.SHIMMER_MILLIS, easing = LinearEasing),
        label = "drova-shimmer"
    )
    return this.drawWithContent {
        drawContent()
        if (sweep > 0f && sweep < 1f) {
            val band = size.width * 0.6f
            val x = -band + (size.width + band) * sweep
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0f),
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0f)
                    ),
                    start = Offset(x, 0f),
                    end = Offset(x + band, size.height)
                )
            )
        }
    }
}
