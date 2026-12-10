package com.example.data.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.googlecode.tesseract.android.TessBaseAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads the text off a photo of a call-centre order sheet, on the device.
 *
 * Tesseract runs entirely offline with the Arabic model in assets/tessdata/ara.traineddata, so a
 * restaurant with no internet can still read a sheet and nothing is sent to any service. The result
 * is raw text; the caller parses it and shows it in the form for a person to correct.
 */
object CallCenterOrderOcr {
    private const val LANGUAGE = "ara"
    private const val ASSET_TESSDATA = "tessdata"

    /** Returns the recognised text, or null when the image cannot be read at all. */
    suspend fun readText(context: Context, imageBytes: ByteArray): String? = withContext(Dispatchers.Default) {
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            ?: return@withContext null
        val engine = TessBaseAPI()
        try {
            if (!engine.init(context.assets, ASSET_TESSDATA, LANGUAGE)) {
                return@withContext null
            }
            engine.pageSegMode = TessBaseAPI.PageSegMode.PSM_AUTO
            engine.setImage(bitmap)
            engine.utF8Text?.trim()?.takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { engine.recycle() }
            runCatching { bitmap.recycle() }
        }
    }
}
