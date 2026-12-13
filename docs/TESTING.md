# A-Peak - Testing guide

## Unit tests (`./gradlew test`)
Pure logic only (no Android UI): Money parsing; average cost and realized gains (Calc); category, month and year statistics (CashStats); month statistics logic; yearly statistics; category totals; net worth series; Overview calculation (OverviewCalc); budgets (effective limit, 80% and 100% levels, crossing); price history and splits; stock analytics (holdings, merge, best and worst, portfolio series); dividend statistics; reports (sales, yearly gains), CSV export and price alerts; backup (version compare, round trip, old backups, merge rules, lists, details); backup encryption (round trip, wrong password, modified header and data, key path); PIN rules, lockout and auto-lock timing.
Not covered by unit tests: Compose screens, Room migrations, Keystore and biometric calls. Test those by hand.

## Manual regression checklist (run on a phone before relying on a new version)
Before you start: share a password-protected backup.

**Install and data**
- [ ] Update over the previous version; the app opens and all data is still there.
- [ ] Overview numbers equal the numbers you saw before updating (it is blank for a moment at start by design).

**Expense**
- [ ] Add, edit, delete with Undo. The date starts in the month you are viewing.
- [ ] Year and month pages show the statistics; budgets show bars; crossing 80% and 100% shows an alert.
- [ ] Rename a category with "update past transactions" on.

**Banks**
- [ ] Add a current and a savings account, deposit, withdraw, interest; chart and balance are right; delete asks to confirm.

**Stocks**
- [ ] + Stock with account and stock picked from lists, and with "Add new" for both.
- [ ] Buy, sell more than held (must be refused), dividend by amount per share.
- [ ] Update prices screen; stale badge; price alert at target and stop.
- [ ] Add a 2-for-1 split: quantity doubles, value stays the same after updating the price.
- [ ] Realized gains and CSV export (share sheet opens).
- [ ] Lists: edit a sector name with the checkbox on, stocks follow.

**Backup**
- [ ] Export with password; open the file in a text viewer (nothing readable).
- [ ] Import with a wrong password (refused) and the right one (preview); Merge and Replace.
- [ ] Open the shared file from WhatsApp.
- [ ] Restore one of the automatic copies.

**Security**
- [ ] Set a PIN; leave the app for more than the chosen time; it asks for the PIN.
- [ ] Wrong PIN five times: a wait appears and counts down.
- [ ] Fingerprint or face unlock; "Use PIN" works.
- [ ] Privacy mode: every amount shows four dots; eye icon on the Overview toggles it.
- [ ] Recent apps shows no content; a screenshot is blocked (if the setting is on).
- [ ] Turn the lock off (asks for the PIN).

**Release build** (once)
- [ ] Encrypted backup shared; old app uninstalled; release APK installed; backup restored with Replace.

## When something fails
Note the screen, the exact steps and the error text, and send them with the version number. A fix becomes the next correction version (for example 2.0.01 becomes 2.0.02).
