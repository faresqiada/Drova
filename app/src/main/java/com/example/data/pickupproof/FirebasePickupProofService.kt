package com.example.data.pickupproof

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PickupProof
import com.example.domain.model.PickupProofConfirmation
import com.example.domain.model.PickupProofFailure
import com.example.domain.model.PickupProofValidationStatus
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

/**
 * Camera proof flow: local image validation/OCR -> compressed base64 image stored inside the
 * Firestore proof document -> Firestore transaction that flips the order to PICKED_UP.
 *
 * Firebase Storage needs the Blaze plan, so the proof image is embedded in the proof document
 * itself (Firestore allows up to 1 MiB per document; the image is capped well below that).
 * The Firestore transaction remains the authoritative gate for PICKED_UP.
 */
class FirebasePickupProofService(
    context: Context,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val validator: PickupProofValidator = PickupProofValidator(context.applicationContext)
) : PickupProofService {

    override suspend fun confirmPickup(
        order: Order,
        captainId: String,
        imageFile: File
    ): PickupProofConfirmation {
        if (order.status != OrderStatus.CAPTAIN_ASSIGNED) {
            return failure(PickupProofFailure.ORDER_NOT_IN_ASSIGNED_STATE, "الطلب لم يعد في مرحلة التعيين.", "The order is no longer assigned for pickup.")
        }
        if (order.captainId != captainId) {
            return failure(PickupProofFailure.CAPTAIN_NOT_ASSIGNED, "هذا الطلب غير مسند إلى الكابتن الحالي.", "This order is not assigned to the current captain.")
        }

        val proofId = UUID.randomUUID().toString()

        val validation = try {
            validator.validate(imageFile, order.id, order.orderNumber)
        } catch (_: Exception) {
            return failure(PickupProofFailure.IMAGE_NOT_READABLE, "تعذر فحص الصورة.", "The image could not be validated.")
        }
        if (validation is LocalValidationResult.Invalid) {
            return PickupProofConfirmation.Failure(validation.reason, validation.messageAr, validation.messageEn)
        }
        validation as LocalValidationResult.Valid

        val encoded = try {
            encodeCompressedImage(imageFile)
        } catch (_: Exception) {
            null
        } ?: return failure(
            PickupProofFailure.IMAGE_TOO_LARGE,
            "تعذر ضغط صورة الإثبات بالحجم المسموح.",
            "The proof image could not be compressed to the allowed size."
        )

        val proof = PickupProof(
            proofId = proofId,
            orderId = order.id,
            captainId = captainId,
            storagePath = "",
            capturedAt = System.currentTimeMillis(),
            imageWidth = encoded.width,
            imageHeight = encoded.height,
            fileSizeBytes = encoded.byteSize,
            contentType = "image/jpeg",
            hasReceiptText = validation.hasReceiptText,
            orderIdentifierMatched = validation.orderIdentifierMatched,
            validationStatus = PickupProofValidationStatus.VALIDATED,
            validationMessage = "Local OCR validation passed."
        )

        return try {
            firestore.runTransaction { transaction ->
                val orderReference = firestore.collection("orders").document(order.id)
                val proofReference = orderReference.collection("pickupProofs").document(proofId)
                val currentOrder = transaction.get(orderReference)
                val currentStatus = currentOrder.getString("status")
                val assignedCaptainId = currentOrder.getString("captainId")
                val existingProofId = currentOrder.getString("pickupProofId")

                if (currentStatus == OrderStatus.PICKED_UP.name || !existingProofId.isNullOrBlank()) {
                    throw PickupProofTransactionException(PickupProofFailure.DUPLICATE_CONFIRMATION)
                }
                if (currentStatus != OrderStatus.CAPTAIN_ASSIGNED.name) {
                    throw PickupProofTransactionException(PickupProofFailure.ORDER_NOT_IN_ASSIGNED_STATE)
                }
                if (assignedCaptainId != captainId) {
                    throw PickupProofTransactionException(PickupProofFailure.CAPTAIN_NOT_ASSIGNED)
                }

                // The image itself lives only in the proof document, so order documents stay small
                // (the admin dashboard streams whole order documents).
                transaction.set(proofReference, proof.toFirestoreMap(encoded.base64))
                transaction.update(
                    orderReference,
                    mapOf(
                        "status" to OrderStatus.PICKED_UP.name,
                        "pickupProofId" to proofId,
                        "pickupProof" to proof.toFirestoreMap(imageBase64 = null),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                null
            }.await()
            PickupProofConfirmation.Success(proof)
        } catch (error: PickupProofTransactionException) {
            failure(error.reason, error.messageAr, error.messageEn)
        } catch (error: FirebaseFirestoreException) {
            failure(PickupProofFailure.SECURITY_RULES_REJECTED, "رفض Firebase العملية أو تعذر الاتصال به.", "Firebase rejected the operation or could not be reached.")
        } catch (error: Exception) {
            failure(PickupProofFailure.NETWORK_ERROR, "فشل تأكيد الاستلام. لم يتم تغيير حالة الطلب.", "Pickup confirmation failed. The order state was not changed.")
        }
    }

    private fun failure(reason: PickupProofFailure, messageAr: String, messageEn: String) =
        PickupProofConfirmation.Failure(reason, messageAr, messageEn)

    private data class EncodedImage(
        val base64: String,
        val width: Int,
        val height: Int,
        val byteSize: Long
    )

    /** Downscales to [MAX_DIMENSION] px and re-compresses until the JPEG fits [MAX_PROOF_BYTES]. */
    private fun encodeCompressedImage(file: File): EncodedImage? {
        val original = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        val longestSide = maxOf(original.width, original.height, 1)
        val scale = minOf(1.0, MAX_DIMENSION.toDouble() / longestSide)
        val scaled = if (scale < 1.0) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        var quality = 70
        var bytes: ByteArray
        while (true) {
            val buffer = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, buffer)
            bytes = buffer.toByteArray()
            if (bytes.size <= MAX_PROOF_BYTES || quality <= 30) break
            quality -= 10
        }
        if (bytes.size > MAX_PROOF_BYTES) return null

        return EncodedImage(
            base64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
            width = scaled.width,
            height = scaled.height,
            byteSize = bytes.size.toLong()
        )
    }

    private fun PickupProof.toFirestoreMap(imageBase64: String?): Map<String, Any> = buildMap {
        put("proofId", proofId)
        put("orderId", orderId)
        put("captainId", captainId)
        put("storagePath", storagePath)
        if (imageBase64 != null) put("imageBase64", imageBase64)
        put("capturedAt", capturedAt)
        put("imageWidth", imageWidth)
        put("imageHeight", imageHeight)
        put("fileSizeBytes", fileSizeBytes)
        put("contentType", contentType)
        put("hasReceiptText", hasReceiptText)
        put("orderIdentifierMatched", orderIdentifierMatched)
        put("validationStatus", validationStatus.name)
        put("validationMessage", validationMessage)
    }

    private class PickupProofTransactionException(
        val reason: PickupProofFailure
    ) : IllegalStateException() {
        val messageAr: String = when (reason) {
            PickupProofFailure.DUPLICATE_CONFIRMATION -> "تم تأكيد استلام الطلب مسبقاً."
            PickupProofFailure.CAPTAIN_NOT_ASSIGNED -> "هذا الطلب غير مسند إلى الكابتن الحالي."
            else -> "لم يعد الطلب في الحالة المناسبة لتأكيد الاستلام."
        }
        val messageEn: String = when (reason) {
            PickupProofFailure.DUPLICATE_CONFIRMATION -> "Pickup was already confirmed."
            PickupProofFailure.CAPTAIN_NOT_ASSIGNED -> "The order is not assigned to the current captain."
            else -> "The order is no longer in the correct state for pickup confirmation."
        }
    }

    private companion object {
        const val MAX_DIMENSION = 1280
        const val MAX_PROOF_BYTES = 350_000
    }
}
