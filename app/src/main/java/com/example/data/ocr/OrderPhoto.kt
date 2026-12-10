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
    private const val QUALITY = 85
    /** The storage rules reject anything at or below 8 KB, so a tiny file is re-encoded bigger. */
    private const val MIN_BYTES = 8 * 1024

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

        val output = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, QUALITY, output)
        var result = output.toByteArray()
        if (result.size < MIN_BYTES) {
            val retry = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 100, retry)
            result = retry.toByteArray()
        }
        if (scaled !== decoded) scaled.recycle()
        decoded.recycle()
        return result.takeIf { it.size > MIN_BYTES }
    }
}
