# A-Peak - Security notes (version 2.0.01)

## What is protected, and how
| Risk | Protection |
|---|---|
| Someone reads a shared backup file | AES-256-GCM encryption with a password you choose. Plain sharing is blocked by default (setting). |
| Someone uses your unlocked phone | App lock: PIN, optional fingerprint or face, auto-lock, waits after wrong PINs. While locked nothing of the app is on screen. |
| Someone looks at your screen or the app switcher | Privacy mode hides amounts; FLAG_SECURE hides the app in recents and blocks screenshots (on by default). |
| Someone copies the app's preferences to guess the PIN | The PIN is never stored. Only HMAC-SHA256(salt + PIN) is stored, with a key inside the Android Keystore, so it cannot be tested off the phone. |
| Local backup copies read from storage | Daily copies and the safety copy before Replace are encrypted with a Keystore key. |
| Leftover shared files | The share folder is emptied at each start and before each share. |

## Cryptography
- Password backups: key = xxx, 600,000 iterations, random 16-byte salt, 256 bits. Cipher AES/GCM/NoPadding, random 12-byte IV, 128-bit tag.
- Envelope (JSON): app, format "encrypted", formatVersion, appVersion, kdf, iter, salt, iv, data (Base64). The header fields app version and kdf are authenticated as GCM additional data, so a changed header fails to decrypt. A wrong password and a damaged file give the same message.
- Local copies: AES-256-GCM key `apeak_backup_key` in the Android Keystore (the cipher creates the IV). Lost on uninstall or when the phone is reset.
- PIN check key: HMAC-SHA256 key `apeak_pin_key` in the Android Keystore.
- Only standard Java and Android crypto classes are used; nothing home-made.

## PIN lock details
PIN 4 to 12 digits. After 5 wrong PINs in a row: wait 30 s, then 60 s, 5 min, 15 min, 1 h. A correct PIN resets the counter. Auto-lock: immediately, after 1 minute (default) or 5 minutes in the background. Fingerprint or face uses strong biometrics; the PIN always remains the fallback.

## Recovery
- Forgotten PIN: cannot be recovered. Clear the app data (Android Settings > Apps > A-Peak > Storage) which removes the lock and all data, then install and restore a password-protected backup.
- Lost backup password: the backup cannot be recovered.
- Lost signing key: you can never update the installed app; you must reinstall (restore from backup). Keep `apeak-release.jks` and its passwords in two safe places.

## Limits 
- The database file itself is not encrypted; it relies on the Android sandbox and the phone's own storage encryption (set a phone screen lock). A rooted or compromised phone is out of scope.
- CSV exports are not encrypted. Plain backup sharing can be re-enabled in Settings.
- A weak password weakens an encrypted backup. Use a phrase of 12 or more characters.
- Privacy mode hides money amounts, not percentages or share quantities.
- The app has no internet permission and sends nothing anywhere.
- This code was written without being compiled or audited by a third party. It uses standard APIs, has unit tests for the pure parts (encryption round trip, wrong password, tampering, PIN rules), and has been tested on a phone by the owner.

## Release checklist
1. Encrypted backup shared outside the phone. 2. Keystore file and passwords stored in two places. 3. Release build installed over a release build (the first switch from debug needs one reinstall). 4. Test: lock, wrong PIN, fingerprint, backup export and import.
