package com.example.presentation.chat

import android.content.Context
import android.media.MediaPlayer
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.domain.repository.ChatRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/**
 * Holds everything a voice note needs while the chat is open: the recorder, the send,
 * and playback of the other side's notes. Kept out of the composable so the screen
 * itself stays a pure function of its state.
 */
class ChatVoiceController(
    private val context: Context,
    private val repository: ChatRepository,
    private val scope: CoroutineScope,
    private val chatId: () -> String?,
    private val onError: (String) -> Unit
) {
    var recording by mutableStateOf(false)
        private set
    var seconds by mutableStateOf(0)
        private set
    var playingId by mutableStateOf<String?>(null)
        private set
    var sending by mutableStateOf(false)
        private set

    private val recorder = VoiceNoteRecorder(context)
    private var ticker: Job? = null
    private var player: MediaPlayer? = null

    fun start() {
        if (recording || sending) return
        if (recorder.start() == null) {
            onError("تعذر تشغيل الميكروفون. جرّب تاني.")
            return
        }
        recording = true
        seconds = 0
        ticker?.cancel()
        ticker = scope.launch {
            while (recording) {
                delay(1_000)
                if (recording) {
                    seconds += 1
                    if (seconds >= MAX_SECONDS) {
                        finish(cancelled = false)
                        return@launch
                    }
                }
            }
        }
    }

    fun finish(cancelled: Boolean) {
        if (!recording) return
        recording = false
        ticker?.cancel()
        ticker = null
        val recordedSeconds = seconds
        if (cancelled) {
            recorder.cancel()
            return
        }
        val file = recorder.stop()
        if (file == null || recordedSeconds < 1) {
            file?.delete()
            onError("الرسالة الصوتية قصيرة جداً.")
            return
        }
        val threadId = chatId()
        if (threadId == null) {
            file.delete()
            onError("تعذر إرسال الرسالة الصوتية.")
            return
        }
        sending = true
        scope.launch {
            val encoded = runCatching {
                Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
            }.getOrNull()
            file.delete()
            val result = if (encoded == null) {
                Result.failure(IllegalStateException("encode failed"))
            } else {
                repository.sendVoiceMessage(threadId, encoded, recordedSeconds * 1_000L)
            }
            sending = false
            result.onFailure { failure ->
                onError(
                    if (failure.message == com.example.data.repository.ChatRepositoryImpl.RULES_NOT_UPDATED) {
                        "إرسال الصوت محتاج تحديث قواعد الداتابيز الأول."
                    } else {
                        "الرسالة الصوتية ما اتبعتتش. جرّب تاني."
                    }
                )
            }
        }
    }

    fun togglePlayback(messageId: String) {
        if (playingId == messageId) {
            stopPlayback()
            return
        }
        stopPlayback()
        val threadId = chatId()
        if (threadId == null) {
            onError("تعذر تشغيل الرسالة الصوتية.")
            return
        }
        scope.launch {
            val bytes = repository.loadVoice(threadId, messageId).getOrElse {
                onError("تعذر تحميل الرسالة الصوتية.")
                return@launch
            }
            val file = runCatching {
                val directory = File(context.cacheDir, "chat_voice").apply { mkdirs() }
                File(directory, "play_$messageId.m4a").apply { writeBytes(bytes) }
            }.getOrNull()
            if (file == null) {
                onError("تعذر تشغيل الرسالة الصوتية.")
                return@launch
            }
            val media = MediaPlayer()
            val ok = runCatching {
                media.setDataSource(file.absolutePath)
                media.setOnCompletionListener {
                    playingId = null
                    runCatching { media.release() }
                }
                media.prepare()
                media.start()
            }.isSuccess
            if (ok) {
                player = media
                playingId = messageId
            } else {
                runCatching { media.release() }
                onError("تعذر تشغيل الرسالة الصوتية.")
            }
        }
    }

    fun stopPlayback() {
        val media = player
        player = null
        playingId = null
        if (media != null) {
            runCatching { media.stop() }
            runCatching { media.release() }
        }
    }

    fun release() {
        stopPlayback()
        ticker?.cancel()
        ticker = null
        recording = false
        recorder.releaseQuietly()
    }

    companion object {
        const val MAX_SECONDS = 60
    }
}
