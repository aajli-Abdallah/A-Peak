package com.aajli.apeak.security

import android.content.Context
import androidx.biometric.BiometricManager
import com.aajli.apeak.backup.KeystoreKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.SecureRandom
import java.util.Base64

enum class LockResult { OK, WRONG, WAIT }

fun biometricAvailable(ctx: Context): Boolean =
    BiometricManager.from(ctx).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS

/**
 * App lock state. The app starts locked when a PIN is set. Wrong PINs cause growing waits (see PinLogic).
 * A forgotten PIN cannot be recovered; clearing the app data is the only way back in.
 */
class LockStore private constructor(ctx: Context) {
    private val p = ctx.getSharedPreferences("apeak_lock", Context.MODE_PRIVATE)
    private val _enabled = MutableStateFlow(p.getBoolean("enabled", false) && p.contains("hash"))
    private val _locked = MutableStateFlow(_enabled.value)
    private val _biometric = MutableStateFlow(p.getBoolean("biometric", false))
    private val _timeout = MutableStateFlow(p.getInt("timeout", 1))
    val enabled: StateFlow<Boolean> = _enabled
    val locked: StateFlow<Boolean> = _locked
    val biometric: StateFlow<Boolean> = _biometric
    val timeout: StateFlow<Int> = _timeout
    val pinLength: Int get() = p.getInt("pinLength", 4)
    private var backgroundAt = 0L

    /** Sets (or changes) the PIN and turns the lock on. */
    fun enable(pin: String) {
        require(PinLogic.isValid(pin))
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = PinLogic.hash(pin, salt, KeystoreKey.hmacKey())
        p.edit().putBoolean("enabled", true).putString("salt", Base64.getEncoder().encodeToString(salt))
            .putString("hash", Base64.getEncoder().encodeToString(hash)).putInt("pinLength", pin.length)
            .putInt("failed", 0).putLong("lockedUntil", 0L).apply()
        _enabled.value = true
        _locked.value = false
    }

    fun disable() {
        p.edit().clear().apply()
        _enabled.value = false; _locked.value = false; _biometric.value = false; _timeout.value = 1
    }

    fun remainingWaitSeconds(): Int {
        val ms = p.getLong("lockedUntil", 0L) - System.currentTimeMillis()
        return if (ms <= 0) 0 else ((ms + 999) / 1000).toInt()
    }

    /** Checks a PIN. OK also unlocks the app. */
    fun verify(pin: String): LockResult {
        if (remainingWaitSeconds() > 0) return LockResult.WAIT
        val ok = try {
            PinLogic.matches(pin, Base64.getDecoder().decode(p.getString("salt", "") ?: ""), Base64.getDecoder().decode(p.getString("hash", "") ?: ""), KeystoreKey.hmacKey())
        } catch (e: Exception) { false }
        if (ok) {
            p.edit().putInt("failed", 0).putLong("lockedUntil", 0L).apply()
            _locked.value = false
            return LockResult.OK
        }
        val failed = p.getInt("failed", 0) + 1
        val wait = PinLogic.lockoutSeconds(failed)
        p.edit().putInt("failed", failed).putLong("lockedUntil", if (wait > 0) System.currentTimeMillis() + wait * 1000L else 0L).apply()
        return if (wait > 0) LockResult.WAIT else LockResult.WRONG
    }

    fun unlockWithBiometric() {
        p.edit().putInt("failed", 0).putLong("lockedUntil", 0L).apply()
        _locked.value = false
    }

    fun setBiometric(v: Boolean) { p.edit().putBoolean("biometric", v).apply(); _biometric.value = v }
    fun setTimeout(option: Int) { p.edit().putInt("timeout", option).apply(); _timeout.value = option }

    fun onBackground() { backgroundAt = System.currentTimeMillis() }
    fun onForeground() {
        if (PinLogic.shouldLock(_enabled.value, backgroundAt, System.currentTimeMillis(), PinLogic.timeoutMillis(_timeout.value))) _locked.value = true
    }

    companion object {
        @Volatile private var inst: LockStore? = null
        fun get(ctx: Context): LockStore = inst ?: synchronized(this) { inst ?: LockStore(ctx.applicationContext).also { inst = it } }
    }
}
