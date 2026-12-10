package com.example.core.ocr

import android.content.Context
import android.net.Uri
import com.example.domain.model.CallCenterOrderText
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.ar.ArabicTextRecognizerOptions
import com.google.mlkit.vision.text.ar.TextRecognition
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Reads the text off a photo of an order sheet, on the device, with no upload. */
object OrderImageReader {

    suspend fun read(context: Context, uri: Uri): CallCenterOrderText {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(ArabicTextRecognizerOptions.Builder().build())
        return try {
            val text = suspendCancellableCoroutine { continuation ->
                recognizer.process(image)
                    .addOnSuccessListener { visionText -> continuation.resume(visionText.text) }
                    .addOnFailureListener { error -> continuation.resumeWithException(error) }
            }
            CallCenterOrderText.parse(text)
        } finally {
            recognizer.close()
        }
    }
}
