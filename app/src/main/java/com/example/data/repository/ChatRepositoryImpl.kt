package com.example.data.repository

import com.example.domain.model.OrderChatMessage
import com.example.domain.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

/**
 * Firestore-backed restaurant/captain chat.
 *
 * chats/{chatId} holds the thread (participants, orderId, restaurantId, captainId, lastMessage),
 * chats/{chatId}/messages/{messageId} holds the lines (senderUid, text, createdAt).
 * Those are exactly the fields the published rules accept.
 */
class ChatRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val currentUid: () -> String? = { FirebaseAuth.getInstance().currentUser?.uid }
) : ChatRepository {

    override fun chatIdFor(orderId: String): String = CHAT_PREFIX + orderId

    override suspend fun ensureChat(
        orderId: String,
        restaurantId: String,
        captainId: String
    ): Result<String> = runCatching {
        require(orderId.isNotBlank()) { "orderId is required" }
        require(restaurantId.isNotBlank() && captainId.isNotBlank()) { "both sides are required" }
        val chatId = chatIdFor(orderId)
        val reference = firestore.collection(COLLECTION).document(chatId)
        val existing = reference.get().await()
        if (!existing.exists()) {
            reference.set(
                mapOf<String, Any>(
                    "participants" to listOf(restaurantId, captainId).distinct(),
                    "orderId" to orderId,
                    "restaurantId" to restaurantId,
                    "captainId" to captainId,
                    "lastMessage" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        chatId
    }

    override fun observeMessages(chatId: String): Flow<List<OrderChatMessage>> = callbackFlow {
        val registration = firestore.collection(COLLECTION).document(chatId)
            .collection(MESSAGES)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(
                    snapshot?.documents.orEmpty().mapNotNull { document ->
                        val sender = document.getString("senderUid").orEmpty()
                        val text = document.getString("text").orEmpty()
                        if (sender.isBlank() || text.isBlank()) {
                            null
                        } else {
                            OrderChatMessage(
                                id = document.id,
                                senderUid = sender,
                                text = text,
                                createdAtMillis = document.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                            )
                        }
                    }
                )
            }
        awaitClose { registration.remove() }
    }.distinctUntilChanged()

    override suspend fun sendMessage(chatId: String, text: String): Result<Unit> = runCatching {
        val body = text.trim()
        require(body.isNotEmpty()) { "empty message" }
        val uid = currentUid()?.takeIf { it.isNotBlank() } ?: error("not signed in")
        val thread = firestore.collection(COLLECTION).document(chatId)
        thread.collection(MESSAGES).add(
            mapOf(
                "senderUid" to uid,
                "text" to body,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        thread.update(
            mapOf<String, Any>(
                "lastMessage" to body,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Unit
    }

    companion object {
        const val COLLECTION = "chats"
        const val MESSAGES = "messages"
        const val CHAT_PREFIX = "order_"
    }
}
