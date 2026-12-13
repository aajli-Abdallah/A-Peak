package com.aajli.apeak

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.aajli.apeak.data.SettingsStore
import com.aajli.apeak.security.LockResult
import com.aajli.apeak.security.LockStore

/** App lock and privacy settings. */
class SecurityViewModel(app: Application) : AndroidViewModel(app) {
    val settings = SettingsStore.get(app)
    val lock = LockStore.get(app)

    fun enableLock(pin: String) = lock.enable(pin)
    fun disableLock() = lock.disable()
    fun verifyPin(pin: String): LockResult = lock.verify(pin)
    fun setBiometric(v: Boolean) = lock.setBiometric(v)
    fun setTimeout(option: Int) = lock.setTimeout(option)
}
