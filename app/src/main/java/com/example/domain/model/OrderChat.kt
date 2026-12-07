package com.example.domain.model

/**
 * One message in the chat the restaurant and its delivery captain hold about a single order.
 * The field names match the published rules: senderUid, text, createdAt.
 */
data class OrderChatMessage(
    val id: String,
    val senderUid: String,
    val text: String,
    val createdAtMillis: Long = 0L
)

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
