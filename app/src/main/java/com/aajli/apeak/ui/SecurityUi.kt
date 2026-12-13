package com.aajli.apeak.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.aajli.apeak.R
import com.aajli.apeak.SecurityViewModel
import com.aajli.apeak.security.LockResult
import com.aajli.apeak.security.PinLogic
import com.aajli.apeak.security.biometricAvailable
import kotlinx.coroutines.delay

@Composable
private fun PinField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value, { onChange(it.filter { c -> c.isDigit() }.take(PinLogic.MAX)) }, label = { Text(label) }, singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SwitchRow(label: String, hint: String? = null, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label)
            if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun SetPinDialog(onDone: (String) -> Unit, onCancel: () -> Unit) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    val valid = PinLogic.isValid(a) && a == b
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.set_pin_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.set_pin_hint), style = MaterialTheme.typography.bodySmall)
                PinField(stringResource(R.string.pin_label), a) { a = it }
                PinField(stringResource(R.string.pin_repeat), b) { b = it }
                if (a.isNotEmpty() && !PinLogic.isValid(a)) Text(stringResource(R.string.pin_invalid), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                else if (b.isNotEmpty() && a != b) Text(stringResource(R.string.pin_mismatch), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.pin_forget_warning), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(enabled = valid, onClick = { onDone(a) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
private fun VerifyPinDialog(vm: SecurityViewModel, onOk: () -> Unit, onCancel: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf<Int?>(null) }
    var wait by remember { mutableIntStateOf(0) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.verify_pin_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PinField(stringResource(R.string.pin_label), pin) { pin = it; msg = null }
                msg?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                if (wait > 0) Text(stringResource(R.string.pin_wait, wait), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(enabled = pin.length >= PinLogic.MIN, onClick = {
                when (vm.verifyPin(pin)) {
                    LockResult.OK -> onOk()
                    LockResult.WRONG -> { msg = R.string.pin_wrong; pin = "" }
                    LockResult.WAIT -> { wait = vm.lock.remainingWaitSeconds(); pin = "" }
                }
            }) { Text(stringResource(R.string.ok)) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) } }
    )
}

/** Settings card: app lock, auto-lock, fingerprint, privacy mode, screenshot block, backup protection. */
@Composable
fun SecuritySection(vm: SecurityViewModel) {
    val ctx = LocalContext.current
    val enabled by vm.lock.enabled.collectAsState()
    val bio by vm.lock.biometric.collectAsState()
    val timeout by vm.lock.timeout.collectAsState()
    val privacy by vm.settings.privacy.collectAsState()
    val secure by vm.settings.secureScreen.collectAsState()
    val requireEnc by vm.settings.requireEncrypted.collectAsState()
    val bioAvailable = remember { biometricAvailable(ctx) }
    var dialog by remember { mutableStateOf<String?>(null) }
    val timeouts = listOf(stringResource(R.string.lock_immediately), stringResource(R.string.lock_1min), stringResource(R.string.lock_5min))
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.security_title), style = MaterialTheme.typography.titleMedium)
            SwitchRow(stringResource(R.string.app_lock), checked = enabled) { on -> dialog = if (on) "set" else "disable" }
            if (enabled) {
                OutlinedButton(onClick = { dialog = "changeVerify" }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.change_pin)) }
                PickerField(stringResource(R.string.auto_lock), timeouts[timeout.coerceIn(0, 2)], timeouts) { vm.setTimeout(it) }
                SwitchRow(stringResource(R.string.use_biometric), if (bioAvailable) null else stringResource(R.string.biometric_unavailable), checked = bio && bioAvailable, enabled = bioAvailable) { vm.setBiometric(it) }
            }
            SwitchRow(stringResource(R.string.privacy_mode), stringResource(R.string.privacy_hint), checked = privacy) { vm.settings.setPrivacy(it) }
            SwitchRow(stringResource(R.string.secure_screen), checked = secure) { vm.settings.setSecureScreen(it) }
            SwitchRow(stringResource(R.string.require_encrypted), checked = requireEnc) { vm.settings.setRequireEncrypted(it) }
            Text(stringResource(R.string.pin_forget_warning), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    when (dialog) {
        "set" -> SetPinDialog({ pin -> vm.enableLock(pin); dialog = null }, { dialog = null })
        "disable" -> VerifyPinDialog(vm, { vm.disableLock(); dialog = null }, { dialog = null })
        "changeVerify" -> VerifyPinDialog(vm, { dialog = "changeSet" }, { dialog = null })
        "changeSet" -> SetPinDialog({ pin -> vm.enableLock(pin); dialog = null }, { dialog = null })
    }
}

@Composable
private fun PinKey(label: String, onClick: () -> Unit) {
    Box(Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, style = MaterialTheme.typography.headlineMedium)
    }
}

/** Full-screen lock. Own number pad (no keyboard), dots, waits after too many wrong PINs, optional fingerprint or face. */
@Composable
fun LockScreen(vm: SecurityViewModel, onBiometric: () -> Unit) {
    val ctx = LocalContext.current
    val lock = vm.lock
    val bioOn by lock.biometric.collectAsState()
    val bioOk = bioOn && remember { biometricAvailable(ctx) }
    val len = lock.pinLength
    var entered by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var wait by remember { mutableIntStateOf(lock.remainingWaitSeconds()) }
    var forgot by remember { mutableStateOf(false) }
    LaunchedEffect(wait) { if (wait > 0) { delay(1000); wait = lock.remainingWaitSeconds() } }
    LaunchedEffect(Unit) { if (bioOk) onBiometric() }
    fun press(d: String) {
        if (wait > 0 || entered.length >= len) return
        entered += d
        wrong = false
        if (entered.length == len) {
            val r = lock.verify(entered)
            if (r != LockResult.OK) { entered = ""; wrong = r == LockResult.WRONG; wait = lock.remainingWaitSeconds() }
        }
    }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        ApeakMark(Modifier.size(56.dp))
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.lock_enter_pin), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(len) { i ->
                Box(Modifier.size(14.dp).background(if (i < entered.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), CircleShape))
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.height(24.dp)) {
            if (wait > 0) Text(stringResource(R.string.pin_wait, wait), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            else if (wrong) Text(stringResource(R.string.pin_wrong), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(12.dp))
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) { row.forEach { d -> PinKey(d) { press(d) } } }
            Spacer(Modifier.height(16.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Spacer(Modifier.size(72.dp))
            PinKey("0") { press("0") }
            Box(Modifier.size(72.dp).clip(CircleShape).clickable { if (entered.isNotEmpty()) entered = entered.dropLast(1) }, contentAlignment = Alignment.Center) {
                AppIcon(Ico.Back, Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        if (bioOk) TextButton(onClick = onBiometric) { Text(stringResource(R.string.lock_use_biometric)) }
        TextButton(onClick = { forgot = true }) { Text(stringResource(R.string.lock_forgot)) }
    }
    if (forgot) AlertDialog(
        onDismissRequest = { forgot = false },
        title = { Text(stringResource(R.string.lock_forgot)) },
        text = { Text(stringResource(R.string.lock_forgot_text)) },
        confirmButton = { TextButton(onClick = { forgot = false }) { Text(stringResource(R.string.ok)) } }
    )
}
