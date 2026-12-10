package com.example.data.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.googlecode.tesseract.android.TessBaseAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Reads the text off a photo of a call-centre order sheet, on the device.
 *
 * Tesseract runs entirely offline with the Arabic model in assets/tessdata/ara.traineddata, so a
 * restaurant with no internet can still read a sheet and nothing is sent to any service. The result
 * is raw text; the caller parses it and shows it in the form for a person to correct.
 */
object CallCenterOrderOcr {
    // Arabic for the sheet's labels and English for the Latin customer names, phone numbers and
    // amounts that sit on the same page.
    private const val LANGUAGE = "ara+eng"
    private const val ASSET_TESSDATA = "tessdata"
    private val MODELS = listOf("ara", "eng")

    /**
     * Tesseract reads the model from a real directory, so the Arabic file ships in assets and is
     * copied out once. The copy is skipped on later runs.
     */
    private fun prepareData(context: Context): File {
        val dataDirectory = File(context.filesDir, "tesseract").apply { mkdirs() }
        val modelDirectory = File(dataDirectory, ASSET_TESSDATA).apply { mkdirs() }
        MODELS.forEach { language ->
            val model = File(modelDirectory, "$language.traineddata")
            if (!model.exists() || model.length() == 0L) {
                context.assets.open("$ASSET_TESSDATA/$language.traineddata").use { input ->
                    model.outputStream().use { output -> input.copyTo(output) }
                }
            }
        }
        return dataDirectory
    }

    /** Returns the recognised text, or null when the image cannot be read at all. */
    suspend fun readText(context: Context, imageBytes: ByteArray): String? = withContext(Dispatchers.Default) {
        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            ?: return@withContext null
        val engine = TessBaseAPI()
        try {
            if (!engine.init(prepareData(context).absolutePath, LANGUAGE)) {
                return@withContext null
            }
            engine.pageSegMode = TessBaseAPI.PageSegMode.PSM_AUTO
            engine.setImage(bitmap)
            engine.utF8Text?.trim()?.takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { engine.end() }
            runCatching { bitmap.recycle() }
        }
    }
}
