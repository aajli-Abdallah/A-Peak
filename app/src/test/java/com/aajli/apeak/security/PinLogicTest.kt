package com.aajli.apeak.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.crypto.spec.SecretKeySpec

class PinLogicTest {
    private val key = SecretKeySpec(ByteArray(32) { it.toByte() }, "HmacSHA256")

    @Test fun validity() {
        assertTrue(PinLogic.isValid("1234")); assertTrue(PinLogic.isValid("123456789012"))
        assertFalse(PinLogic.isValid("123")); assertFalse(PinLogic.isValid("12a4")); assertFalse(PinLogic.isValid("1234567890123"))
    }

    @Test fun hashMatchesOnlyTheRightPinAndSalt() {
        val salt = ByteArray(16) { 1 }
        val h = PinLogic.hash("1234", salt, key)
        assertTrue(PinLogic.matches("1234", salt, h, key))
        assertFalse(PinLogic.matches("1235", salt, h, key))
        assertNotEquals(h.toList(), PinLogic.hash("1234", ByteArray(16) { 2 }, key).toList())
    }

    @Test fun lockoutGrowsAfterFiveFailures() {
        assertEquals(listOf(0, 0, 0, 0, 0), (0..4).map { PinLogic.lockoutSeconds(it) })
        assertEquals(listOf(30, 60, 300, 900, 3600), (5..9).map { PinLogic.lockoutSeconds(it) })
    }

    @Test fun autoLockTiming() {
        assertEquals(listOf(0L, 60_000L, 300_000L), (0..2).map { PinLogic.timeoutMillis(it) })
        assertFalse(PinLogic.shouldLock(true, 1000, 1000 + 59_999, 60_000))
        assertTrue(PinLogic.shouldLock(true, 1000, 1000 + 60_000, 60_000))
        assertTrue(PinLogic.shouldLock(true, 1000, 1000, 0))
        assertFalse(PinLogic.shouldLock(false, 1000, 999_999, 0))
        assertFalse(PinLogic.shouldLock(true, 0, 999_999, 0))
    }
}
