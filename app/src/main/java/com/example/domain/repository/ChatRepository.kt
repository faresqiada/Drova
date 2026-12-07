package com.example.domain.repository

import com.example.domain.model.OrderChatMessage
import kotlinx.coroutines.flow.Flow

/**
 * The restaurant-captain chat. One thread per order, so both sides always land on the
 * same document without either of them having to remember an id.
 */
interface ChatRepository {

    /** Stable thread id for an order. */
    fun chatIdFor(orderId: String): String

    /** Creates the thread if this order has none yet, and returns its id. */
    suspend fun ensureChat(orderId: String, restaurantId: String, captainId: String): Result<String>

    /** Live messages, oldest first. */
    fun observeMessages(chatId: String): Flow<List<OrderChatMessage>>

    /** Posts one message and moves the thread's last-message line. */
    suspend fun sendMessage(chatId: String, text: String): Result<Unit>
}
