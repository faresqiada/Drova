package com.example.presentation.walkie

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.di.ServiceLocator
import com.example.data.walkie.WalkieState
import com.example.ui.drova.DrovaColors

/** The walkie-talkie button: hold it and the captain hears you live, without opening anything. */
@Composable
fun WalkieTalkButton(orderId: String, modifier: Modifier = Modifier) {
    val walkie = ServiceLocator.walkieTalkie
    val state by walkie.state.collectAsState()
    val live = state is WalkieState.Live
    val connecting = state is WalkieState.Connecting

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = when {
                    live -> DrovaColors.Primary
                    connecting -> DrovaColors.PrimarySoft
                    else -> DrovaColors.PrimarySoft
                },
                modifier = Modifier
                    .size(64.dp)
                    .testTag("walkie_talk_button")
                    .pointerInput(orderId) {
                        detectTapGestures(
                            onPress = {
                                walkie.startTalking(orderId)
                                tryAwaitRelease()
                                walkie.stopTalking()
                            }
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = if (live) Color.White else DrovaColors.PrimaryDark,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "اللاسلكي",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DrovaColors.Ink
                    )
                )
                Text(
                    text = when (val current = state) {
                        is WalkieState.Idle -> "اضغط واتكلم — الكابتن يسمعك على طول"
                        is WalkieState.Connecting -> "بيتم الاتصال بالكابتن"
                        is WalkieState.Live -> "الكابتن سامعك دلوقتي"
                        is WalkieState.Failed -> current.messageAr
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (state is WalkieState.Failed) DrovaColors.Danger else DrovaColors.TextMuted
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = DrovaColors.PrimarySoft
            ) {
                Text(
                    text = "بث مباشر — مش رسالة مسجلة",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = DrovaColors.PrimaryDark
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/** Small status line the captain's screen shows while it listens for an incoming broadcast. */
@Composable
fun WalkieListenStatus(modifier: Modifier = Modifier) {
    val state by ServiceLocator.walkieTalkie.state.collectAsState()
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(
                    when (state) {
                        is WalkieState.Live -> DrovaColors.Success
                        is WalkieState.Connecting -> DrovaColors.Warning
                        is WalkieState.Failed -> DrovaColors.Danger
                        else -> DrovaColors.TextMuted
                    }
                )
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = when (val current = state) {
                is WalkieState.Live -> "المطعم بيتكلم دلوقتي"
                is WalkieState.Connecting -> "بيتم الاتصال"
                is WalkieState.Failed -> current.messageAr
                else -> "اللاسلكي جاهز — هتسمع المطعم على طول"
            },
            style = MaterialTheme.typography.bodySmall.copy(color = DrovaColors.TextMuted)
        )
    }
}

/**
 * Admin controls: on any order the admin can take either end of the walkie — listen as the
 * captain, or hold to speak as the restaurant. The channel is one-to-one, so the admin stands
 * in for the side they open.
 */
@Composable
fun AdminWalkieControls(orderId: String, modifier: Modifier = Modifier) {
    val walkie = ServiceLocator.walkieTalkie
    val state by walkie.state.collectAsState()
    var listening by remember(orderId) { mutableStateOf(false) }
    var talking by remember(orderId) { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = "اللاسلكي (كأدمن)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = DrovaColors.Ink)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "بتاخد مكان الطرف التاني: اسمع المطعم، أو اتكلم مع الكابتن. متشغّلش الاتنين مع بعض.",
            style = MaterialTheme.typography.bodySmall.copy(color = DrovaColors.TextMuted)
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = if (listening) DrovaColors.Primary else DrovaColors.PrimarySoft,
                modifier = Modifier
                    .testTag("admin_walkie_listen")
                    .clickable {
                        if (listening) {
                            walkie.stopListening()
                            listening = false
                        } else {
                            walkie.listenForIncoming(orderId)
                            listening = true
                        }
                    }
            ) {
                Text(
                    text = if (listening) "اقفل السماع" else "اسمع المطعم",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (listening) Color.White else DrovaColors.PrimaryDark
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = if (talking) DrovaColors.Danger else DrovaColors.PrimarySoft,
                modifier = Modifier
                    .testTag("admin_walkie_talk")
                    .pointerInput(orderId) {
                        detectTapGestures(
                            onPress = {
                                talking = true
                                walkie.startTalking(orderId)
                                tryAwaitRelease()
                                walkie.stopTalking()
                                talking = false
                            }
                        )
                    }
            ) {
                Text(
                    text = "اضغط واتكلم كالمطعم",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (talking) Color.White else DrovaColors.PrimaryDark
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = when (val current = state) {
                is WalkieState.Live -> "متصل — الصوت شغال"
                is WalkieState.Connecting -> "بيتم الاتصال"
                is WalkieState.Failed -> current.messageAr
                is WalkieState.Idle -> "جاهز"
            },
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (state is WalkieState.Failed) DrovaColors.Danger else DrovaColors.TextMuted
            )
        )
    }
}
