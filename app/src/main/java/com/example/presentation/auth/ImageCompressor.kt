package com.example.presentation.auth

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Turns a picked photo into a small JPEG carried as Base64 text.
 *
 * Why not Firebase Storage: this project is on the free plan, which has no Storage. A captain's
 * documents are personal papers, so they must not go to a public anonymous image host either.
 * They travel inside the person's own profile document instead, where the existing rules allow
 * only the owner and an admin to read them. Firestore caps a document at 1 MiB, so the photo is
 * scaled down until it fits comfortably.
 */
object ImageCompressor {

    private const val MAX_DIMENSION = 900
    private const val START_QUALITY = 55
    private const val TARGET_BYTES = 220 * 1024

    fun compressToBase64(context: Context, uri: Uri): String? = try {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val sample = max(1, max(bounds.outWidth, bounds.outHeight) / (MAX_DIMENSION * 2))
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOptions)
        } ?: return null

        val scale = MAX_DIMENSION.toFloat() / max(decoded.width, decoded.height)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            decoded
        }

        var quality = START_QUALITY
        var bytes = encode(scaled, quality)
        while (bytes.size > TARGET_BYTES && quality > 20) {
            quality -= 10
            bytes = encode(scaled, quality)
        }
        Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }

    private fun encode(bitmap: Bitmap, quality: Int): ByteArray {
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
        return output.toByteArray()
    }
}
