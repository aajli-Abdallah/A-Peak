package com.aajli.apeak.security

import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.SecretKey

/** PIN rules. The PIN is never stored: only HMAC-SHA256(salt + PIN) with a key that lives in the Android Keystore. */
object PinLogic {
    const val MIN = 4
    const val MAX = 12

    fun isValid(pin: String) = pin.length in MIN..MAX && pin.all { it.isDigit() }

    fun hash(pin: String, salt: ByteArray, key: SecretKey): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(key)
        mac.update(salt)
        return mac.doFinal(pin.toByteArray(Charsets.UTF_8))
    }

    fun matches(pin: String, salt: ByteArray, expected: ByteArray, key: SecretKey): Boolean =
        MessageDigest.isEqual(hash(pin, salt, key), expected)

    /** Seconds to wait after [failed] wrong PINs in a row. */
    fun lockoutSeconds(failed: Int): Int = when {
        failed < 5 -> 0
        failed == 5 -> 30
        failed == 6 -> 60
        failed == 7 -> 300
        failed == 8 -> 900
        else -> 3600
    }

    /** Auto-lock option: 0 = immediately, 1 = 1 minute, 2 = 5 minutes. */
    fun timeoutMillis(option: Int): Long = when (option) { 0 -> 0L; 1 -> 60_000L; else -> 300_000L }

    fun shouldLock(enabled: Boolean, backgroundAt: Long, now: Long, timeoutMs: Long): Boolean =
        enabled && backgroundAt > 0 && now - backgroundAt >= timeoutMs
}
