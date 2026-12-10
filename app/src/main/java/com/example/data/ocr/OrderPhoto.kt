package com.example.data.ocr

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Turns a picked order photo into something worth sending: a JPEG small enough to travel over a
 * phone connection and still readable when the captain opens it.
 */
object OrderPhoto {
    private const val MAX_DIMENSION = 1600
    /** The rules cap the stored base64 string at 420k characters, which is 300 KB of JPEG. */
    private const val MAX_BYTES = 300 * 1024

    fun prepareForUpload(bytes: ByteArray): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val sample = max(1, max(bounds.outWidth, bounds.outHeight) / MAX_DIMENSION)
        val decoded = BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null

        val longest = max(decoded.width, decoded.height)
        val scaled = if (longest > MAX_DIMENSION) {
            val ratio = MAX_DIMENSION.toFloat() / longest
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * ratio).roundToInt().coerceAtLeast(1),
                (decoded.height * ratio).roundToInt().coerceAtLeast(1),
                true
            )
        } else {
            decoded
        }

        // Step the quality down until the photo fits; if even that fails, shrink the pixels too.
        var current = scaled
        var quality = 85
        var result: ByteArray? = null
        while (quality >= 30) {
            val output = ByteArrayOutputStream()
            current.compress(Bitmap.CompressFormat.JPEG, quality, output)
            val candidate = output.toByteArray()
            if (candidate.size <= MAX_BYTES) {
                result = candidate
                break
            }
            quality -= 15
        }
        var guard = 0
        while (result == null && guard < 3) {
            val half = Bitmap.createScaledBitmap(
                current,
                (current.width * 0.7f).roundToInt().coerceAtLeast(1),
                (current.height * 0.7f).roundToInt().coerceAtLeast(1),
                true
            )
            if (half !== current && current !== scaled) current.recycle()
            current = half
            val output = ByteArrayOutputStream()
            current.compress(Bitmap.CompressFormat.JPEG, 60, output)
            val candidate = output.toByteArray()
            if (candidate.size <= MAX_BYTES) result = candidate
            guard++
        }
        if (current !== scaled) current.recycle()
        if (scaled !== decoded) scaled.recycle()
        decoded.recycle()
        return result
    }
}
