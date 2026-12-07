package com.example.domain.model

/**
 * One message in the chat the restaurant and its delivery captain hold about a single order.
 * A message is either text or a voice note; a voice note keeps its audio in a document of its own
 * so the message list stays light. Field names match the published rules.
 */
data class OrderChatMessage(
    val id: String,
    val senderUid: String,
    val text: String,
    val createdAtMillis: Long = 0L,
    val kind: String = KIND_TEXT,
    val durationMs: Long = 0L
) {
    val isVoice: Boolean get() = kind == KIND_VOICE

    companion object {
        const val KIND_TEXT = "text"
        const val KIND_VOICE = "voice"
    }
}

/**
 * The thread itself: one document per order, shared by the restaurant owner and the captain.
 */
data class OrderChat(
    val id: String,
    val orderId: String,
    val restaurantId: String,
    val captainId: String,
    val participants: List<String> = emptyList(),
    val lastMessage: String = ""
)
