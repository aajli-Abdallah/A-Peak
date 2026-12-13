# A-Peak - Blueprint (version 2.0.01)

## 1. Purpose
One private place for a person's money: day-to-day income and expenses, bank and savings accounts, and stock investments, with statistics over time. Offline first, one currency, no account, data stays on the phone and leaves only through backups the owner shares.

## 2. Technology
Kotlin 2.0.20, Jetpack Compose with Material 3 (BOM 2024.09.00), Room 2.6.1 with KSP, Kotlin coroutines and StateFlow, androidx.biometric 1.1.0, androidx.fragment 1.8.3. Canvas for all charts and icons (no chart or icon library). minSdk 26, target and compile SDK 34, Gradle 8.9, AGP 8.5.2. Tests: JUnit 4.13.2 and org.json.

## 3. Product map
- **Overview**: net worth hero with allocation bar; gains; details; net worth over time; own money vs growth; savings runway; passive income; stock performance; concentration warning (above 30% in one stock); per-year cards with comparison to the previous year; backup reminder (14 days); eye icon for privacy mode.
- **Banks**: current and savings accounts (yearly rate for savings); entries deposit, withdrawal, interest; balance chart; history; interest by year; expected yearly interest.
- **Stocks**: one scrolling page: hero (value, return, trend line, tiles Prices with stale badge, Dividends, Gains, Lists) and the + Stock button; Accounts view and Holdings view (sort, hide closed, merge same ticker, portfolio value vs money invested, stats, sector chart, weights); price alert card. Stock page: position, price chart, splits, buy, sell, dividend, history. Account page: summary, allocation, chart, stocks, history. Screens: Update prices, Dividends, Realized gains with CSV export, Lists (brokers, accounts, stocks, sectors).
- **Expense**: years page (all-years totals, budgets summary, year by year bars, categories by year table), year page (bars, comparison, balance curve, averages, forecast, biggest expenses, categories vs last year, weekday pattern, by account, category trend, category totals, month list), month page (budgets, comparison, end-of-month forecast, day by day, categories, transactions with undo), Budgets screen, Manage accounts and categories.
- **Settings**: currency (14), theme (system, light, dark), dynamic colors (off by default), manage, Security, Backup and restore, About with copyright and links.

## 4. Architecture
- Layers: Compose screens -> one view model per area -> repositories -> Room DAOs. Single activity with its own back stack (`Screen` sealed interface).
- View models: `ExpensesViewModel`, `BanksViewModel`, `StocksViewModel`, `BackupViewModel`, `OverviewViewModel`, `SecurityViewModel`.
- Repositories (one instance per process, hot StateFlows on an IO scope): `ExpensesRepository`, `BanksRepository`, `StocksRepository`. `SettingsStore`, `BackupManager` and `LockStore` are shared singletons.
- `OverviewViewModel` computes the whole Overview (`OverviewCalc`, pure) once per data change on a background thread, only while the page is shown.
- Pure, unit-tested logic lives in `util/` and `security/`: Calc (average cost), Splits, Reports and CsvExport, PriceAlerts, OverviewCalc, OverviewStats, Budgets, CashStats, DividendStats, StockAnalytics, PriceHistory, Money, PinLogic.
- Decision: totals are computed in memory from the Room flows; no SQL aggregates (grouping by local year and month in SQLite is timezone-fragile and not needed at current sizes).

## 5. Data model (Room schema 7, 14 tables)
- v1: `accounts`, `categories`, `transactions` (snapshot of account and category name and icon).
- v2: `bank_accounts`, `bank_entries`, `broker_accounts`, `stocks`, `stock_trades`, `dividends`.
- v3: `budgets` (categoryId, startMonth, limitMinor).
- v4: `price_points` (id = stockId:dayStart).
- v5: `stock_splits` (numerator for denominator); stocks gained sector, note, targetPriceMinor, stopPriceMinor.
- v6: `lookup_items` (kind BROKER, ACCOUNT), `securities`.
- v7: lookup_items gained website, note and kind SECTOR; securities gained sector, note.
Migrations 1 to 7 exist; schemas are exported to `app/schemas/`.

## 6. Business rules
- Amounts and prices are Long in minor units (2 decimals). Quantities are Double. Ids are UUID strings.
- Transactions keep their own account and category name and icon; past totals never use current names. Renaming a category can optionally update past transactions.
- Stocks use the average-cost method. Fees raise the cost of buys and reduce the proceeds of sells. Market value uses the last price entered by hand.
- Splits are applied when reading (quantity x ratio, price / ratio, rounding folded into fees); entered trades are never rewritten. A sell is checked against the shares held on the sale date.
- Budgets are versioned by month: a change applies from the month shown; earlier months keep the old limit; 0 removes the budget from that month. Alerts at 80% and 100%, shown inside the app.
- Price history: one point per stock per day, written when a price is entered and when a trade is logged; used for net worth over time and charts.
- Pick lists: brokers, account names, stocks and sectors are entries with their own details, entered once; renaming can update everything that uses them.
- Dividends are not part of balances; they count in passive income and stock performance.
- Net worth = bank balances + stock market value. Own money = opening balances + deposits - withdrawals + net stock purchases; growth = net worth - own money.

## 7. Backup format and import
- JSON: app, formatVersion, appVersion (missing means 1.0.0), author, exportedAt, settings, one array per table. Ordered upgrades hook. A backup from a newer app version is refused. Older backups always import.
- Import preview per table: new, updated, unchanged. Merge matches by id, then by name or natural key (accounts, categories, banks, brokers, stocks by account and symbol, budgets by category and month, prices and splits by stock and date, lists by name or symbol); same id with different content means the backup wins. Replace saves an encrypted safety copy, wipes all tables and restores everything including settings.
- Sharing is password protected (AES-256-GCM). Local daily copies (last 7) are encrypted with a Keystore key. Backups open from WhatsApp or a file manager. Details in `SECURITY.md`.

## 8. Security
PIN lock with fingerprint or face, auto-lock, wait after wrong PINs, privacy mode, hidden recents and blocked screenshots, mandatory backup passwords by default. See `SECURITY.md`.

## 9. Build and release
See `README.md` and `RELEASE.md`. applicationId `com.aajli.apeak`. Release signing through `keystore.properties` (never committed). R8 minification is off on purpose.

## 10. Source map (app/src/main/java/com/aajli/apeak)
- root: MainActivity, the six view models.
- `data/`: Data.kt (entities, DAOs, database, migrations, SettingsStore), three repositories.
- `backup/`: BackupLogic (BackupData, Versions, merge), BackupCodec (JSON, upgrades), BackupCrypto, KeystoreKey, BackupManager.
- `security/`: PinLogic, LockStore.
- `util/`: calculation and statistics objects listed above, Privacy, Money, Stats.
- `ui/`: theme, icons, shared widgets, and one file per screen group.

## 11. Quality
Unit tests for every calculation (about 19 test files) and a manual regression checklist: see `TESTING.md`. The code was written without compiling by its author (the assistant); the owner builds and tests every version on a phone.

## 12. Version history
1.0.0 expense tracker - 1.0.1 banks, savings, stocks, Overview - 1.0.11 navy design, custom icons - 1.0.12 years, year, month - 1.0.13 and 1.0.14 statistics - 1.1.10 backup and restore, Expense rename - 1.1.11 category totals, default dates - 1.2.0 budgets - 1.3.0 price history - 1.3.50 to 1.3.52 prices, holdings, portfolio analytics, dividends - 1.3.55 realized gains, CSV, splits, targets (includes the planned 1.3.53 and 1.3.54) - 1.3.56 Stocks redesign, pick lists - 1.3.58 encrypted backups - 1.3.59 and 1.3.60 architecture - 1.3.61 list details - 2.0.0 security release - 2.0.01 build fix.

## 13. Known limits and future
- Prices are entered by hand; one currency; alerts only inside the app; no notifications.
- The database file is protected by the Android app sandbox and device encryption, not by its own encryption.
- Not built: recurring transactions, transfers between accounts, search and tags for expenses, savings goals, receipt photos, home screen widget, other-currency stocks, Expense year and month pages computed in a view model (only if data becomes very large).

## 14. How the project was run
Small versions, each a full zip. Every change bumps the version. Reuse before building (check what exists). Smallest possible patches for corrections. Mechanical checks before delivery (missing strings, brace balance, view model member checks). Data safety from day one (versioned backups, migrations, import preview).
