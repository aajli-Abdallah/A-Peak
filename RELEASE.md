# Release build and signing (A-Peak 2.0.0)

applicationId stays `com.aajli.apeak` (already a real id). The release signing key is new, and Android refuses to install an app over a copy signed with a different key. So the first move from the debug-signed build to the release-signed build needs ONE reinstall. Do it once, with a backup:

1. In the current app: Settings > Backup > Export, choose a password, share the file to a safe place (Drive, email to yourself). Check the file name ends with `-encrypted.json`.
2. Create the release key (once). In a terminal:
   `keytool -genkeypair -v -keystore apeak-release.jks -alias apeak -keyalg RSA -keysize 4096 -validity 10000`
   Use a long password, write down the alias. Store `apeak-release.jks` and its passwords in at least two safe places (not in the project folder under version control). Losing this file means you can never update the app without another reinstall.
3. Next to the root `build.gradle.kts` create `keystore.properties` (it is in .gitignore):
   `storeFile=/full/path/apeak-release.jks`
   `storePassword=...`
   `keyAlias=apeak`
   `keyPassword=...`
4. Build: Android Studio > Build > Generate Signed App Bundle or APK, or `./gradlew assembleRelease`. The APK is in `app/build/outputs/apk/release/`. Without `keystore.properties` the release build is unsigned and will not install.
5. Uninstall the old (debug-signed) app, install the release APK, open the shared backup file with A-Peak (or Settings > Backup > Import) and choose Replace.
6. From now on, update by installing newer release-signed builds over it. Data stays.

Notes: minification (R8) is off on purpose; turn it on only after testing a release build. The Android Keystore keys (local backup copies, PIN check) do not survive an uninstall, which is why you restore from the shared password-protected backup.
