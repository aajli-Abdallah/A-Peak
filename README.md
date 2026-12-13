# A-Peak

<p align="center">
  <strong>Offline-first personal finance, savings, bank, and stock investment tracker for Android. No account, no ads, no network.</strong>
</p>

<p align="center">
  <a href="https://github.com/aajli-Abdallah/A-Peak/releases/tag/v2.0.01"><img src="https://img.shields.io/badge/Release-v2.0.01-indigo.svg" alt="Version 2.0.01" /></a>
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%E2%80%9334)-blue.svg" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-blueviolet.svg" alt="Jetpack Compose & Material 3" />
  <img src="https://img.shields.io/badge/Internet-0%20Permissions%20(100%25%20Private)-success.svg" alt="No Internet Required" />
  <img src="https://img.shields.io/badge/License-Copyright%20%C2%A9%202026-amber.svg" alt="Copyright AAJLI Abdallah" />
</p>

---

**A-Peak** is an offline-first, private personal finance, savings, bank, and stock investment tracker designed for Android. Built with 100% Kotlin and Jetpack Compose (Material 3), it delivers complete financial visibility without requiring accounts, logins, network connectivity, or external servers.

Unlike cloud finance apps that harvest transaction history or require bank credentials, A-Peak keeps every ledger, portfolio position, and encrypted backup strictly on your device—backed by hardware-keyed PIN/biometric lock, privacy mode, and 64-bit integer minor-unit arithmetic.

---

## 📖 Table of Contents
- [Highlights & Principles](#-highlights--principles)
- [Key Features](#-key-features)
  - [Overview Dashboard](#-overview-dashboard)
  - [Bank Accounts & Interest](#-bank-accounts--interest)
  - [Stocks & Investment Portfolio](#-stocks--investment-portfolio)
  - [Expense & Budgeting](#-expense--budgeting)
  - [App Lock, Privacy Mode & Encrypted Backups](#-app-lock-privacy-mode--encrypted-backups)
- [Design & User Experience](#-design--user-experience)
- [Privacy & Offline First](#-privacy--offline-first)
- [Technical Architecture](#-technical-architecture)
- [Documentation & Blueprint](#-documentation--blueprint)
- [Changelog & Releases](#-changelog--releases)
- [Roadmap](#-roadmap)
- [Author](#-author)

---

## 💡 Highlights & Principles

- **100% Offline & Private:** Zero internet permissions requested in `AndroidManifest.xml`, zero network telemetry, no third-party analytic trackers, and no account required.
- **Mathematical Integrity:** All currency balances and transaction values are stored as 64-bit integer minor units (cents) to avoid floating-point rounding inaccuracies.
- **Hardware-Backed Security:** App lock with Keystore-keyed HMAC PIN verification, exponential lockout delays, optional biometric unlock, screenshot blocking, and privacy mode.
- **Single-Pass UI Computations:** Heavy metrics and timeline calculations run asynchronously on background threads (`OverviewCalc`) and emit immutable `StateFlow` snapshots.
- **Encrypted & Portable Backups:** Dual-mode data backups offering PBKDF2 + AES-256-GCM password-encrypted shareable JSON backups and automated daily Android Keystore snapshots.

---

## 🎯 Key Features

### 📊 Overview Dashboard
- **Net Worth Tracking:** Live aggregate net worth spanning bank balances and stock positions at their latest recorded prices.
- **Asset Allocation:** Dynamic breakdown of liquidity vs. stock investments with visual portfolio share curves.
- **Savings Runway & Growth:** Visual comparison of raw invested capital vs. net growth, projected savings runway, and combined passive income (bank interest + dividend cashflow).
- **Risk Metrics:** High-concentration warnings, best and worst performing assets, and year-over-year performance cards.

### 🏦 Bank Accounts & Interest
- **Account Types:** Support for multiple checking, savings, and term accounts.
- **Transaction Ledger:** Track deposits, withdrawals, and accrued interest history.
- **Interest Projections:** Annual interest yield calculations and year-by-year historical summaries with balance curves.

### 📈 Stocks & Investment Portfolio
- **Multi-Broker Management:** Support for accounts across different brokerages with dedicated metadata (broker website, notes, custom account labels).
- **Holdings & Aggregation:** Holdings view across multiple accounts with options to merge identical tickers into single line items with weighted allocations.
- **Cost-Basis & PnL:** Strict average-cost basis accounting; buy/sell fees automatically factor into cost and net realized gain calculations.
- **Stock Splits Engine:** Retroactively adjusts historical share quantities, average purchase prices, and price curves while keeping original trade records immutable.
- **Dividends & Price Alerts:** 12-month trailing total, forward dividend projections, yield on cost (YoC), daily price history, stale price indicators (>7 days), and target/stop-loss alerts.
- **Realized Gains & Tax Export:** Annual realized profit/loss reporting with fee breakdowns and filtered CSV export for trade logs.
- **Centralized Lookups:** Unified lists for brokers, account types, securities, and sectors with cascading rename synchronization.

### 💸 Expense & Budgeting
- **Temporal Hierarchy:** Drill-down from multi-year summaries &rarr; single-year overviews &rarr; monthly breakdowns &rarr; daily transaction ledgers.
- **Category Budgets:** Configurable monthly budget limits per category with progressive color alerts (amber at 80%, red at 100%).
- **Trend Charts:** Monthly stacked category spending charts (Top 5 + other categories) and one-click category management.

### 🔐 App Lock, Privacy Mode & Encrypted Backups
- **PIN & Biometric Lock:** 4–12 digit PIN stored only as a Keystore-keyed HMAC, growing lockout waits after failed attempts, optional fingerprint/face unlock (`BiometricPrompt`), and configurable auto-lock (immediately, 1 min, 5 min). Nothing of the app is composed while locked.
- **Privacy Mode:** Hides all monetary amounts across the entire UI via an eye toggle on Overview or in Settings.
- **Screen Protection:** Blocks screenshots and hides app content in recent apps (`FLAG_SECURE`, enabled by default).
- **Encrypted Sharing:** Exports backups encrypted via **AES-256-GCM** with keys derived using **PBKDF2-HMAC-SHA256** (600,000 iterations, random salt and IV). Setting "Always protect shared backups with a password" is enabled by default.
- **Automatic Daily Snapshots:** Rotating daily local backups (7-day retention) encrypted with hardware-backed **Android Keystore** keys, with Merge and Replace restore modes.

---

## 🎨 Design & User Experience

- **Material 3 Visual System:** Navy, Blue, and Slate brand palette with adaptive light/dark themes and dynamic color support.
- **Custom Vector Iconography:** Canvas-drawn vector outline icons (`ui/Icons.kt`) and custom numeric keypad for the lock screen.
- **Zero-Friction Navigation:** Clean bottom navigation across Overview, Banks, Stocks, Expense, and Settings.

---

## 🔒 Privacy & Offline First

A-Peak requests **zero internet permissions** (`INTERNET` is absent from `AndroidManifest.xml`). All Room databases, Keystore keys, and encrypted backups reside exclusively in device storage. No telemetry, crash reporters, or third-party analytics SDKs are included.

---

## 🏗️ Technical Architecture

- **Language:** Kotlin 2.0.20 (JVM 17)
- **UI Toolkit:** Jetpack Compose (BOM 2024.09.00) with Material 3
- **Architecture Pattern:** MVVM + Repository Pattern (`StocksRepository`, `ExpensesRepository`, `BanksRepository`) + Kotlin Coroutines & `StateFlow`
- **Local Persistence:** Room 2.6.x with KSP, Schema v7 (automated migrations 1 &rarr; 7, exported in `app/schemas/`)
- **Security & Biometrics:** Android Keystore, PBKDF2-HMAC-SHA256, AES-256-GCM, `androidx.biometric`, `FragmentActivity`
- **SDK Target:** Minimum SDK 26 (Android 8.0) &middot; Target SDK 34 (Android 14)
- **Application ID:** `com.aajli.apeak`

---

## 📚 Documentation & Blueprint

Comprehensive technical documentation is maintained in the [`docs/`](docs/) directory and project root:
- [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) &ndash; Complete user manual and feature walkthrough.
- [`docs/BLUEPRINT.md`](docs/BLUEPRINT.md) &ndash; Design, architecture, data model, and business rules.
- [`docs/SECURITY.md`](docs/SECURITY.md) &ndash; Security model, cryptography, threat limits, and recovery.
- [`docs/TESTING.md`](docs/TESTING.md) &ndash; Unit tests and manual regression checklist.
- [`RELEASE.md`](RELEASE.md) &ndash; Release signing configuration and build instructions.
- [`DEFERRED.md`](DEFERRED.md) &ndash; Work tracker and architectural lessons.

---

## 📦 Changelog & Releases

For detailed change notes across all versions, see [CHANGELOG.md](CHANGELOG.md).

All version source packages and releases are available under GitHub [Releases](https://github.com/aajli-Abdallah/A-Peak/releases):
- [A-Peak v2.0.01](https://github.com/aajli-Abdallah/A-Peak/releases/tag/v2.0.01) &ndash; Security release build fix (`import java.util.Properties` in Gradle Kotlin script).
- [A-Peak v2.0.0](https://github.com/aajli-Abdallah/A-Peak/releases/tag/v2.0.0) &ndash; PIN & biometric app lock, Privacy mode, `FLAG_SECURE`, password-enforced backups, release signing.
- [A-Peak v1.3.61](https://github.com/aajli-Abdallah/A-Peak/releases/tag/v1.3.61) &ndash; Stock/broker/sector lookup details, Room schema v7, cascading updates.

---

## 🗺️ Roadmap

- [x] **v1.0.x – v1.3.x:** Core finance ledgers, bank accounts, stock splits, dividends, budgets, Room migrations 1 &rarr; 7.
- [x] **v2.0.0 – v2.0.01:** Hardware-backed PIN & biometric app lock, Privacy mode, `FLAG_SECURE`, encrypted backup enforcement, release signing.
- [ ] **Future:** Additional portfolio analytics, tax-year summary refinements, and deferred UX polish tracked in `DEFERRED.md`.

---

## 👤 Author

**AAJLI Abdallah**  
- 📧 Email: [ingenieur.aajli@gmail.com](mailto:ingenieur.aajli@gmail.com)  
- 🐙 GitHub: [@aajli-Abdallah](https://github.com/aajli-Abdallah)  
- 🌐 Website: [aajli.com](https://aajli.com)  

© 2026 AAJLI Abdallah. All rights reserved.
