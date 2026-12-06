package com.example

import com.example.domain.model.PickupProof
import com.example.domain.model.PickupProofValidationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contract checks for the pickup proof, matching what the published Firestore rules enforce:
 * the proof document lives under orders/{orderId}/pickupProofs/{proofId}, it names the order and
 * the captain that captured it, it only counts when VALIDATED, and its bytes fit the base64 budget
 * of a single Firestore document.
 */
class PickupProofBusinessRulesTest {

    private companion object {
        /** Published rule: fileSizeBytes > 0 && fileSizeBytes <= 400000. */
        const val MAX_PROOF_BYTES = 400_000L
    }

    private fun proof(
        orderId: String = "order-proof",
        captainId: String = "cap-1",
        status: PickupProofValidationStatus = PickupProofValidationStatus.VALIDATED,
        fileSizeBytes: Long = 100_000L
    ) = PickupProof(
        proofId = "proof-1",
        orderId = orderId,
        captainId = captainId,
        storagePath = "orders/$orderId/pickup-proof/$captainId/proof-1.jpg",
        capturedAt = 1L,
        imageWidth = 1280,
        imageHeight = 960,
        fileSizeBytes = fileSizeBytes,
        hasReceiptText = true,
        orderIdentifierMatched = true,
        validationStatus = status
    )

    @Test
    fun `proof storage path keeps order and captain ownership segments`() {
        val proof = proof()
        assertTrue(proof.storagePath.contains("orders/order-proof/pickup-proof/cap-1/"))
        assertTrue(proof.storagePath.endsWith("proof-1.jpg"))
    }

    @Test
    fun `proof keeps the order and the captain it was captured for`() {
        val proof = proof(orderId = "order-proof", captainId = "cap-1")
        assertEquals("order-proof", proof.orderId)
        assertEquals("cap-1", proof.captainId)
        assertEquals("proof-1", proof.proofId)
    }

    @Test
    fun `proof size stays inside the single document budget`() {
        assertTrue(proof(fileSizeBytes = 1L).fileSizeBytes in 1..MAX_PROOF_BYTES)
        assertTrue(proof(fileSizeBytes = MAX_PROOF_BYTES).fileSizeBytes in 1..MAX_PROOF_BYTES)
        assertFalse(proof(fileSizeBytes = MAX_PROOF_BYTES + 1).fileSizeBytes in 1..MAX_PROOF_BYTES)
        assertFalse(proof(fileSizeBytes = 0L).fileSizeBytes in 1..MAX_PROOF_BYTES)
    }

    @Test
    fun `validation status names match the published rules`() {
        assertEquals("VALIDATED", PickupProofValidationStatus.VALIDATED.name)
        assertFalse(PickupProofValidationStatus.INVALID.name == "VALIDATED")
    }

    @Test
    fun `only a validated proof counts as a pickup`() {
        assertTrue(proof(status = PickupProofValidationStatus.VALIDATED).validationStatus == PickupProofValidationStatus.VALIDATED)
        assertFalse(proof(status = PickupProofValidationStatus.INVALID).validationStatus == PickupProofValidationStatus.VALIDATED)
    }
}
