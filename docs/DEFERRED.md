# Work tracker (closed at 2.0.01)

Status: the planned work is finished. All version items below are done. What remains is the optional list under "Next". Documentation set is in README.md and docs/.

Agreed: no separate 1.3.57. Cleanup and the project document are done once, after 1.3.60.

## To do at the end (after 1.3.60)
1. DONE in 1.3.61 - Clean weak unit tests:
   - Phase55Test.csvEscapesAndFiltersYear: convoluted last assertion, replace with a plain line-count check.
   - StockAnalyticsTest.sortModes: redundant reversed assertion.
2. Update the Claude Doc blueprint: it stops at 1.3.52. Add 1.3.53/54 (shipped inside 1.3.55), 1.3.55, 1.3.56, 1.3.58, 1.3.59, 1.3.60 and the final blueprint.
3. Re-check README feature list and the schema notes (schema is v6, commit app/schemas/6.json).

## Lessons kept for next time
- In Gradle Kotlin scripts always `import java.util.Properties` (never write `java.util...` inline).
- Room DAO parameter names must not be Java reserved words; Material 3 parameter names change between versions; BiometricPrompt needs a FragmentActivity.

## Done
- 1.3.58 encrypted backups, 1.3.59 and 1.3.60 architecture, 1.3.61 lists with details, 2.0.0 security release.

## Next (not started)
- Recurring transactions, transfers between accounts, search and tags, savings goals, receipt photos, widget.

## Ideas parked
- Emoji category icons vs custom icons (design consistency).
- Stock prices are manual (no feed). Single currency for the whole app.
- Optional setting to forbid unencrypted sharing.
