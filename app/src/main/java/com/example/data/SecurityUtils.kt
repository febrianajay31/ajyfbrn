package com.example.data

import java.security.MessageDigest

object SecurityUtils {

    /**
     * Hash string input using SHA-256 to handle security constraints.
     */
    fun hashPassword(password: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hashBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
            hashBytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            password // Fallback
        }
    }

    /**
     * Verifies plain text password matches computed hash.
     */
    fun verifyPassword(password: String, hash: String): Boolean {
        return hashPassword(password) == hash
    }

    /**
     * Prevent simple XSS attacks by sanitizing string inputs
     */
    fun sanitizeInput(input: String): String {
        return input.replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
            .trim()
    }

    /**
     * Checks if a phone number matches standard Indonesian format.
     */
    fun isValidPhone(phone: String): Boolean {
        return phone.matches(Regex("^[0-9+]{10,15}$"))
    }
}
