# A-Peak

Personal finance and wealth tracker for Android. Offline first, no account, no ads, no internet permission.
By AAJLI Abdallah. ingenieur.aajli@gmail.com - github.com/aajli-Abdallah - aajli.com

Current version: **2.0.01** (versionCode 21). Package `com.aajli.apeak`. Android 8.0+ (minSdk 26).

## What it does
- **Overview**: net worth, allocation, gains, trends, passive income, performance, concentration, per-year view.
- **Banks**: current and savings accounts with deposits, withdrawals and yearly interest.
- **Stocks**: stock accounts, holdings, buys and sells, dividends, splits, realized gains, price history, alerts, CSV export.
- **Expense**: income and expenses by year, month and category, with budgets and statistics.
- **Security**: PIN and fingerprint lock, privacy mode that hides amounts, encrypted backups.

## Documentation
| File | For |
|---|---|
| `docs/USER_GUIDE.md` | how to use the app |
| `docs/BLUEPRINT.md` | design, architecture, data model, rules |
| `docs/SECURITY.md` | security model, cryptography, limits, recovery |
| `docs/TESTING.md` | unit tests and the manual regression checklist |
| `RELEASE.md` | signing key and release build |
| `CHANGELOG.md` | every version, newest first |
| `DEFERRED.md` | work tracker and lessons |

## Build
1. Open the folder in Android Studio (Koala or newer) and let Gradle sync (Gradle 8.9, AGP 8.5.2, Kotlin 2.0.20). The Gradle wrapper jar is not included; Android Studio provides it.
2. Run on a phone or emulator (debug build).
3. Unit tests: `./gradlew test`. Room exports its schema to `app/schemas/` on build; commit that folder.
4. Release build and signing: see `RELEASE.md`.
In Gradle Kotlin scripts write `import java.util.Properties` at the top; `java.util` inline fails.

## Rules of this project
- Every version bumps `versionName` and `versionCode`, the README title, `CHANGELOG.md` and the zip name `A-Peak-v<version>.zip`. A correction adds a digit (2.0.0 corrected is 2.0.01).
- Every database change has a Room migration. No destructive fallback.
- Backups carry `appVersion`; old backups must always stay importable.
- All user-facing text lives in `strings.xml`.
