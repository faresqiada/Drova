package com.example.data.repository

import android.util.Base64
import com.example.core.notifications.DrovaEvent
import com.example.core.notifications.DrovaNotifier
import com.example.domain.model.OrderChatMessage
import com.example.domain.repository.ChatRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

/**
 * Firestore-backed restaurant/captain chat, text and voice, with no Storage bucket.
 *
 * chats/{chatId}                            the thread (participants, orderId, lastMessage)
 * chats/{chatId}/messages/{messageId}       one line (senderUid, text, kind, durationMs, createdAt)
 * chats/{chatId}/messages/{id}/audio/main   a voice note's audio, Base64 AAC, read on demand only
 *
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
        var lastSeenMessageId: String? = null
        val registration = firestore.collection(COLLECTION).document(chatId)
            .collection(MESSAGES)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents.orEmpty().mapNotNull { document ->
                    val sender = document.getString("senderUid").orEmpty()
                    val kind = document.getString("kind") ?: OrderChatMessage.KIND_TEXT
                    val text = document.getString("text").orEmpty()
                    val isVoice = kind == OrderChatMessage.KIND_VOICE
                    if (sender.isBlank() || (!isVoice && text.isBlank())) {
                        null
                    } else {
                        OrderChatMessage(
                            id = document.id,
                            senderUid = sender,
                            text = text,
                            createdAtMillis = document.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
                            kind = kind,
                            durationMs = document.getLong("durationMs") ?: 0L
                        )
                    }
                }
                // A new line from the other side rings on the chat channel, text or voice alike.
                val newest = messages.lastOrNull()
                val seen = lastSeenMessageId
                lastSeenMessageId = newest?.id
                if (seen != null && newest != null && newest.id != seen && newest.senderUid != currentUid()) {
                    DrovaNotifier.notifyEvent(
                        event = DrovaEvent.MESSAGE,
                        titleAr = if (newest.isVoice) "وصل فويس جديد" else "وصلت رسالة جديدة",
                        bodyAr = if (newest.isVoice) {
                            "فويس جديد على الطلب — افتح المحادثة تسمعه"
                        } else {
                            newest.text.take(120)
                        },
                        titleEn = if (newest.isVoice) "New voice note" else "New message",
                        bodyEn = if (newest.isVoice) {
                            "A voice note arrived on the order"
                        } else {
                            newest.text.take(120)
                        },
                        dedupeKey = chatId + DrovaEvent.MESSAGE.channelId
                    )
                }
                trySend(messages)
            }
        awaitClose { registration.remove() }
    }.distinctUntilChanged()

    override suspend fun sendMessage(chatId: String, text: String): Result<Unit> = runCatching {
        val body = text.trim()
        require(body.isNotEmpty()) { "empty message" }
        val uid = requireUid()
        val thread = firestore.collection(COLLECTION).document(chatId)
        thread.collection(MESSAGES).add(
            mapOf<String, Any>(
                "senderUid" to uid,
                "text" to body,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        touchThread(thread, body)
        Unit
    }

    override suspend fun sendVoiceMessage(
        chatId: String,
        audioBase64: String,
        durationMs: Long
    ): Result<Unit> = runCatching {
        try {
            writeVoice(chatId, audioBase64, durationMs)
        } catch (error: FirebaseFirestoreException) {
            if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                throw IllegalStateException(RULES_NOT_UPDATED)
            }
            throw error
        }
    }

    private suspend fun writeVoice(chatId: String, audioBase64: String, durationMs: Long) {
        require(audioBase64.isNotBlank()) { "empty audio" }
        require(audioBase64.length <= MAX_AUDIO_CHARS) { "audio too large" }
        val uid = requireUid()
        val thread = firestore.collection(COLLECTION).document(chatId)
        val message = thread.collection(MESSAGES).document()
        val audio = message.collection(AUDIO).document(AUDIO_DOC)
        firestore.batch()
            .set(
                message,
                mapOf<String, Any>(
                    "senderUid" to uid,
                    "text" to "",
                    "kind" to OrderChatMessage.KIND_VOICE,
                    "durationMs" to durationMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            .set(
                audio,
                mapOf<String, Any>(
                    "senderUid" to uid,
                    "audioBase64" to audioBase64,
                    "mimeType" to MIME_AAC,
                    "durationMs" to durationMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            .commit()
            .await()
        touchThread(thread, VOICE_LAST_MESSAGE)
    }

    override suspend fun loadVoice(chatId: String, messageId: String): Result<ByteArray> = runCatching {
        val snapshot = firestore.collection(COLLECTION).document(chatId)
            .collection(MESSAGES).document(messageId)
            .collection(AUDIO).document(AUDIO_DOC)
            .get()
            .await()
        val encoded = snapshot.getString("audioBase64").orEmpty()
        require(encoded.isNotBlank()) { "no audio" }
        Base64.decode(encoded, Base64.NO_WRAP)
    }

    private suspend fun touchThread(thread: com.google.firebase.firestore.DocumentReference, lastMessage: String) {
        thread.update(
            mapOf<String, Any>(
                "lastMessage" to lastMessage,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun requireUid(): String =
        currentUid()?.takeIf { it.isNotBlank() } ?: error("not signed in")

    companion object {
        const val COLLECTION = "chats"
        const val MESSAGES = "messages"
        const val AUDIO = "audio"
        const val AUDIO_DOC = "main"
        const val CHAT_PREFIX = "order_"
        const val MIME_AAC = "audio/mp4"
        const val VOICE_LAST_MESSAGE = "رسالة صوتية"

        /** Raised when the published rules still predate voice notes. */
        const val RULES_NOT_UPDATED = "rules_not_updated"

        /** Keeps one voice note well inside the 1 MiB document limit: ~700 KB of audio. */
        const val MAX_AUDIO_CHARS = 940_000
    }
}
