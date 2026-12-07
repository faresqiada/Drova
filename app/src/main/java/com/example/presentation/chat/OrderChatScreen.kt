package com.example.presentation.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

/** One drawn line: the text, whose side it sits on, and its time. */
data class OrderChatLine(
    val id: String,
    val text: String,
    val mine: Boolean,
    val timeLabel: String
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
    val errorAr: String? = null
) {
    val canSend: Boolean get() = draft.isNotBlank() && !sending && errorAr == null
}

/** "14:32" in Arabic-Indic digits, or "الآن" while the server timestamp is still pending. */
fun drovaChatTime(millis: Long): String {
    if (millis <= 0L) return "الآن"
    val formatted = SimpleDateFormat("HH:mm", Locale.US).format(Date(millis))
    return drovaDigits(formatted)
}

@Composable
fun OrderChatContent(
    state: OrderChatUiState,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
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
                                text = "ابدأ بالسلام أو اسأل عن الأوردر.",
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
                        OrderChatBubble(line = line)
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

@Composable
private fun OrderChatBubble(line: OrderChatLine) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (line.mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (line.mine) 18.dp else 6.dp,
                bottomEnd = if (line.mine) 6.dp else 18.dp
            ),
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
    val selfUid = if (iAmRestaurant) restaurantId else captainUid
    var chatId by remember(orderId) { mutableStateOf<String?>(null) }
    var lines by remember(orderId) { mutableStateOf<List<OrderChatLine>>(emptyList()) }
    var draft by remember(orderId) { mutableStateOf("") }
    var sending by remember(orderId) { mutableStateOf(false) }
    var loading by remember(orderId) { mutableStateOf(true) }
    var error by remember(orderId) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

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
                    timeLabel = drovaChatTime(message.createdAtMillis)
                )
            }
            loading = false
        }
    }

    fun send() {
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
                    sending = sending,
                    loading = loading,
                    errorAr = error
                ),
                onDraftChange = { draft = it },
                onSend = { send() },
                onClose = onDismiss
            )
        }
    }
}
