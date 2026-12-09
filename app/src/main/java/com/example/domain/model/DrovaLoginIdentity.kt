package com.example.domain.model

/**
 * The one rule that turns a login identifier into the account address.
 *
 * A phone is a valid login: the digits are normalised to the local 11-digit form and mapped to the
 * single fixed address for that phone, so the same phone always reaches the same account and the
 * account's email never has to be typed or remembered. An identifier that already has an `@` is an
 * email and is used as it is.
 */
object DrovaLoginIdentity {
    /** The domain every phone login is mapped onto. */
    const val LOGIN_DOMAIN = "drova.app"

    /** The local form of an Egyptian mobile number: 11 digits starting with 0. */
    fun localPhone(raw: String): String? {
        val digits = raw.filter { it.isDigit() }
        val local = when {
            digits.length == 11 && digits.startsWith("0") -> digits
            digits.length == 12 && digits.startsWith("20") -> "0" + digits.drop(2)
            digits.length == 13 && digits.startsWith("200") -> "0" + digits.drop(3)
            else -> return null
        }
        return local
    }

    /** The address a login identifier authenticates with, or null when it is neither phone nor email. */
    fun emailFor(identifier: String): String? {
        val trimmed = identifier.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.contains("@")) return trimmed
        val local = localPhone(trimmed) ?: return null
        return "$local@$LOGIN_DOMAIN"
    }

    /** True when this text can be typed into the login field as it is. */
    fun isValidIdentifier(identifier: String): Boolean =
        identifier.contains("@") || localPhone(identifier) != null
}
