package com.example

import com.example.util.VaultSecurity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultSecurityTest {

    @Test
    fun `hashPin produces deterministic 64-char sha256 hex and trims whitespace`() {
        val hash1 = VaultSecurity.hashPin("4289")
        val hash2 = VaultSecurity.hashPin("  4289  ")
        val hashOther = VaultSecurity.hashPin("9999")

        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
        assertNotEquals(hash1, hashOther)
    }

    @Test
    fun `hashPin returns empty string for blank input`() {
        assertEquals("", VaultSecurity.hashPin(""))
        assertEquals("", VaultSecurity.hashPin("   \t\n "))
    }

    @Test
    fun `matchesCustomPin validates hashed pin and rejects blank stored hash`() {
        val stored = VaultSecurity.hashPin("1357")

        assertTrue(VaultSecurity.matchesCustomPin("1357", stored))
        assertTrue(VaultSecurity.matchesCustomPin(" 1357 ", stored))
        assertFalse(VaultSecurity.matchesCustomPin("2468", stored))
        assertFalse(VaultSecurity.matchesCustomPin("", stored))
        assertFalse(VaultSecurity.matchesCustomPin("1357", ""))
        assertFalse(VaultSecurity.matchesCustomPin("1357", "   "))
    }

    @Test
    fun `formatSequenceArrows converts direction names and ignores empty segments`() {
        assertEquals(
            "↑  ↑  ↓  ←  →",
            VaultSecurity.formatSequenceArrows("up, UP , down,left, right")
        )
        assertEquals(
            "↑  CENTER  ↓",
            VaultSecurity.formatSequenceArrows("UP, , center, DOWN")
        )
        assertEquals("", VaultSecurity.formatSequenceArrows("   "))
    }
}
