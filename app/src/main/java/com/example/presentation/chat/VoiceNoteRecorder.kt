package com.example.presentation.chat

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

/**
 * Records a voice note straight into the app cache: AAC mono, 24 kbit/s.
 * At that rate a full 60 second note is about 180 KB, which keeps the Base64 copy
 * far below the 1 MiB Firestore document limit.
 */
class VoiceNoteRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var target: File? = null

    val isRecording: Boolean get() = recorder != null

    fun start(): File? {
        releaseQuietly()
        val directory = File(context.cacheDir, "chat_voice").apply { mkdirs() }
        val file = runCatching { File.createTempFile("voice_", ".m4a", directory) }.getOrNull() ?: return null
        val media = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        val started = runCatching {
            media.setAudioSource(MediaRecorder.AudioSource.MIC)
            media.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            media.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            media.setAudioSamplingRate(SAMPLE_RATE)
            media.setAudioChannels(1)
            media.setAudioEncodingBitRate(BIT_RATE)
            media.setMaxDuration(MAX_MILLIS)
            media.setOutputFile(file.absolutePath)
            media.prepare()
            media.start()
        }.isSuccess
        if (!started) {
            runCatching { media.release() }
            file.delete()
            return null
        }
        recorder = media
        target = file
        return file
    }

    /** Stops and returns the finished file, or null when nothing usable was recorded. */
    fun stop(): File? {
        val media = recorder ?: return null
        recorder = null
        val file = target
        target = null
        val stopped = runCatching { media.stop() }.isSuccess
        runCatching { media.reset() }
        runCatching { media.release() }
        if (!stopped || file == null || !file.exists() || file.length() <= 0L) {
            file?.delete()
            return null
        }
        return file
    }

    fun cancel() {
        val file = stop()
        file?.delete()
    }

    fun releaseQuietly() {
        val media = recorder ?: return
        recorder = null
        target = null
        runCatching { media.reset() }
        runCatching { media.release() }
    }

    companion object {
        const val MAX_MILLIS = 60_000
        private const val SAMPLE_RATE = 22_050
        private const val BIT_RATE = 24_000
    }
}
