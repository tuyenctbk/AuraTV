package com.example.util

import java.security.MessageDigest

object VaultSecurity {
    private const val SALT = "auratv_vault_v1:"

    fun hashPin(pin: String): String {
        val normalized = pin.trim()
        if (normalized.isEmpty()) return ""
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((SALT + normalized).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun matchesCustomPin(entered: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return false
        return hashPin(entered) == storedHash
    }

    fun formatSequenceArrows(sequence: String): String {
        if (sequence.isBlank()) return ""
        return sequence.split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .joinToString("  ") { key ->
                when (key) {
                    "UP" -> "↑"
                    "DOWN" -> "↓"
                    "LEFT" -> "←"
                    "RIGHT" -> "→"
                    else -> key
                }
            }
    }
}
