package com.example.presentation.chat

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.core.designsystem.DrovaFlowColor
import com.example.core.designsystem.DrovaFlowHeader
import com.example.core.designsystem.drovaDigits
import com.example.core.di.ServiceLocator
import com.example.domain.repository.ChatRepository
import com.example.ui.drova.DrovaColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One drawn line: text or a voice note, whose side it sits on, and its time. */
data class OrderChatLine(
    val id: String,
    val text: String,
    val mine: Boolean,
    val timeLabel: String,
    val isVoice: Boolean = false,
    val durationLabel: String = ""
)

/** Everything the chat screen draws. The dialog fills it from Firestore; the preview fills it by hand. */
data class OrderChatUiState(
    val orderCode: String = "",
    val counterpartName: String = "",
    val counterpartNote: String = "",
    val lines: List<OrderChatLine> = emptyList(),
    val draft: String = "",
    val sending: Boolean = false,
    val loading: Boolean = false,
    val recording: Boolean = false,
    val recordingSeconds: Int = 0,
    val errorAr: String? = null
) {
    val canSend: Boolean get() = draft.isNotBlank() && !sending && !recording && errorAr == null
    val canRecord: Boolean get() = !sending && !recording && errorAr == null
}

/** "14:32" in Arabic-Indic digits, or "الآن" while the server timestamp is still pending. */
fun drovaChatTime(millis: Long): String {
    if (millis <= 0L) return "الآن"
    val formatted = SimpleDateFormat("HH:mm", Locale.US).format(Date(millis))
    return drovaDigits(formatted)
}

/** 12 becomes "٠:١٢". */
fun drovaVoiceDuration(seconds: Int): String =
    drovaDigits(String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60))

@Composable
fun OrderChatContent(
    state: OrderChatUiState,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    playingId: String? = null,
    onPlayVoice: (String) -> Unit = {},
    onRecordStart: () -> Unit = {},
    onRecordStop: (Boolean) -> Unit = {}
) {
    val listState = rememberLazyListState()

    LaunchedEffect(state.lines.size) {
        if (state.lines.isNotEmpty()) {
            listState.animateScrollToItem(state.lines.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DrovaColors.Mint, DrovaColors.Cream)))
            .testTag("order_chat_screen")
    ) {
        DrovaFlowHeader(
            title = "الشات",
            subtitle = state.counterpartName.ifBlank { "طرف الأوردر" },
            onBack = onClose
        )

        if (state.orderCode.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = DrovaColors.PrimarySoft
                ) {
                    Text(
                        text = state.orderCode,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DrovaColors.PrimaryDark,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (state.counterpartNote.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = DrovaFlowColor.Card
                    ) {
                        Text(
                            text = state.counterpartNote,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = DrovaFlowColor.Muted,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.errorAr != null -> Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.errorAr,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DrovaFlowColor.Ink,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                state.loading && state.lines.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = DrovaColors.Primary) }

                state.lines.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DrovaFlowColor.Card,
                        shadowElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "لسه مفيش رسايل",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DrovaFlowColor.Ink
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "ابدأ بالسلام أو ابعت رسالة صوتية.",
                                style = MaterialTheme.typography.bodySmall.copy(color = DrovaFlowColor.Muted)
                            )
                        }
                    }
                }

                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().testTag("order_chat_messages"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.lines, key = { it.id }) { line ->
                        if (line.isVoice) {
                            OrderChatVoiceBubble(
                                line = line,
                                playing = playingId == line.id,
                                onPlay = { onPlayVoice(line.id) }
                            )
                        } else {
                            OrderChatBubble(line = line)
                        }
                    }
                }
            }
        }

        Surface(
            color = DrovaFlowColor.Card,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.recording) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(DrovaColors.PrimarySoft)
                            .padding(horizontal = 16.dp)
                            .testTag("order_chat_recording"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(DrovaColors.Danger)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = drovaVoiceDuration(state.recordingSeconds),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DrovaColors.PrimaryDark
                            )
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = "سيب عشان تبعت",
                            style = MaterialTheme.typography.bodySmall.copy(color = DrovaColors.PrimaryDark)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = state.draft,
                        onValueChange = onDraftChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("order_chat_input"),
                        placeholder = {
                            Text(
                                text = "اكتب رسالتك",
                                style = MaterialTheme.typography.bodyMedium.copy(color = DrovaFlowColor.Muted)
                            )
                        },
                        shape = RoundedCornerShape(22.dp),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSend() })
                    )
                    Spacer(Modifier.width(8.dp))
                    if (state.draft.isBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = if (state.canRecord) DrovaColors.PrimarySoft else DrovaColors.PrimarySoft.copy(alpha = 0.4f),
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("order_chat_mic")
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            if (state.canRecord) {
                                                onRecordStart()
                                                val released = tryAwaitRelease()
                                                onRecordStop(!released)
                                            }
                                        }
                                    )
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = DrovaColors.PrimaryDark,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = if (state.canSend) DrovaColors.Primary else DrovaColors.Primary.copy(alpha = 0.35f),
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("order_chat_send")
                                .clickable(enabled = state.canSend, onClick = onSend)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "إرسال",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderChatBubble(line: OrderChatLine) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (line.mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = bubbleShape(line.mine),
            color = if (line.mine) DrovaColors.Primary else DrovaFlowColor.Card,
            shadowElevation = if (line.mine) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = if (line.mine) Color.White else DrovaFlowColor.Ink
                    )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = line.timeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        color = if (line.mine) Color.White.copy(alpha = 0.8f) else DrovaFlowColor.Muted
                    )
                )
            }
        }
    }
}

@Composable
private fun OrderChatVoiceBubble(line: OrderChatLine, playing: Boolean, onPlay: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (line.mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = bubbleShape(line.mine),
            color = if (line.mine) DrovaColors.Primary else DrovaFlowColor.Card,
            shadowElevation = if (line.mine) 0.dp else 1.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (line.mine) Color.White.copy(alpha = 0.24f) else DrovaColors.PrimarySoft)
                        .clickable(onClick = onPlay)
                        .testTag("order_chat_play_${line.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (playing) {
                        Text(
                            text = "إيقاف",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (line.mine) Color.White else DrovaColors.PrimaryDark
                            )
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = if (line.mine) Color.White else DrovaColors.PrimaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf(8, 15, 21, 12, 18, 10, 16, 9).forEach { height ->
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(height.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (line.mine) Color.White.copy(alpha = 0.85f) else DrovaColors.Primary.copy(alpha = 0.7f)
                                )
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = line.durationLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (line.mine) Color.White else DrovaFlowColor.Ink
                        )
                    )
                    Text(
                        text = line.timeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            color = if (line.mine) Color.White.copy(alpha = 0.8f) else DrovaFlowColor.Muted
                        )
                    )
                }
            }
        }
    }
}

private fun bubbleShape(mine: Boolean) = RoundedCornerShape(
    topStart = 18.dp,
    topEnd = 18.dp,
    bottomStart = if (mine) 18.dp else 6.dp,
    bottomEnd = if (mine) 6.dp else 18.dp
)

/**
 * The live chat: one thread per order, opened by whichever side taps first.
 * [iAmRestaurant] only decides which side of the screen my own lines sit on.
 */
@Composable
fun OrderChatDialog(
    orderId: String,
    orderCode: String,
    restaurantId: String,
    captainUid: String,
    counterpartName: String,
    counterpartNote: String,
    iAmRestaurant: Boolean,
    onDismiss: () -> Unit,
    chatRepository: ChatRepository = ServiceLocator.chatRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selfUid = if (iAmRestaurant) restaurantId else captainUid
    var chatId by remember(orderId) { mutableStateOf<String?>(null) }
    var lines by remember(orderId) { mutableStateOf<List<OrderChatLine>>(emptyList()) }
    var draft by remember(orderId) { mutableStateOf("") }
    var sending by remember(orderId) { mutableStateOf(false) }
    var loading by remember(orderId) { mutableStateOf(true) }
    var error by remember(orderId) { mutableStateOf<String?>(null) }
    var wantRecord by remember(orderId) { mutableStateOf(false) }

    val voice = remember(orderId) {
        ChatVoiceController(
            context = context,
            repository = chatRepository,
            scope = scope,
            chatId = { chatId },
            onError = { error = it }
        )
    }
    DisposableEffect(orderId) {
        onDispose { voice.release() }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            wantRecord = true
        } else {
            error = "لازم تسمح بالميكروفون عشان تبعت رسالة صوتية."
        }
    }

    LaunchedEffect(wantRecord) {
        if (!wantRecord) return@LaunchedEffect
        wantRecord = false
        voice.start()
    }

    LaunchedEffect(orderId, restaurantId, captainUid) {
        if (restaurantId.isBlank() || captainUid.isBlank()) {
            loading = false
            error = "الشات بيفتح بعد ما كابتن ياخد الأوردر."
            return@LaunchedEffect
        }
        chatRepository.ensureChat(orderId = orderId, restaurantId = restaurantId, captainId = captainUid)
            .onSuccess { chatId = it }
            .onFailure {
                loading = false
                error = "تعذر فتح الشات. جرّب تاني."
            }
    }

    LaunchedEffect(chatId) {
        val id = chatId ?: return@LaunchedEffect
        chatRepository.observeMessages(id).collect { messages ->
            lines = messages.map { message ->
                OrderChatLine(
                    id = message.id,
                    text = message.text,
                    mine = message.senderUid == selfUid,
                    timeLabel = drovaChatTime(message.createdAtMillis),
                    isVoice = message.isVoice,
                    durationLabel = if (message.isVoice) {
                        drovaVoiceDuration((message.durationMs / 1000L).toInt())
                    } else {
                        ""
                    }
                )
            }
            loading = false
        }
    }

    fun sendText() {
        val id = chatId ?: return
        val body = draft.trim()
        if (body.isEmpty() || sending) return
        sending = true
        draft = ""
        scope.launch {
            chatRepository.sendMessage(id, body).onFailure {
                error = "الرسالة ما اتبعتتش. جرّب تاني."
                draft = body
            }
            sending = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(22.dp),
            color = DrovaColors.Cream
        ) {
            OrderChatContent(
                state = OrderChatUiState(
                    orderCode = orderCode,
                    counterpartName = counterpartName,
                    counterpartNote = counterpartNote,
                    lines = lines,
                    draft = draft,
                    sending = sending || voice.sending,
                    loading = loading,
                    recording = voice.recording,
                    recordingSeconds = voice.seconds,
                    errorAr = error
                ),
                onDraftChange = { draft = it },
                onSend = { sendText() },
                onClose = onDismiss,
                playingId = voice.playingId,
                onPlayVoice = { voice.togglePlayback(it) },
                onRecordStart = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        wantRecord = true
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onRecordStop = { cancelled -> voice.finish(cancelled) }
            )
        }
    }
}
