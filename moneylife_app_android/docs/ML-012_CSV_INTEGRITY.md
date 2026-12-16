# ML-012B — CSV Savings Integrity (REG-RISK-001)

- Baseline: staging `e36b695bdc550a4d0e251c2a6b00e58981561087`; ML-012A merged (PR #40).
- Finding: [ML-010 regression audit](ML-010_REGRESSION_TESTING.md), UAT-016.
- Status: corrective implementation; CI and physical retest pending.
- No change to CSV columns, Room schema, app version, UI, savings business
  rule, export path, permissions or CI workflow.

## Root cause and correction

Previously a DAILY savings value was checked only for a nonnegative
integer. A positive inconsistent amount could enter daily_savings even
when the day's total spending and remaining budget were correct.
The restore parser now validates the amount before database.withTransaction:

    expected settled savings = max(daily limit - actual spending, 0)
                             + manual TABUNGAN transactions for that date

Spending excludes TABUNGAN. The date's CSV daily limit is used, not the
current default budget. Nonblank savings must match exactly; valid zero is
allowed. Blank values still mean there is no settled savings record, and
are not filled in by restore. Checked addition rejects overflow rather
than allowing wrapped totals. Any mismatch rejects the whole file before
inserting expenses, savings, or app state. Existing confirmation and error
handling remain unchanged. No silent rewriting of financial data.

Example: limit 100,000, spending 60,000, manual savings 20,000 implies
settled savings 60,000. A CSV value of 999,999, 40,000 or 0 is invalid.
For overspending with no manual savings, settled zero is valid.

## Regression evidence

| Test | Expected |
| --- | --- |
| 6 unit tests in BackupDailyTotalsTest | Correct, mismatched, zero, over-limit, blank, overflow and representable boundary values. |
| 2 new Room instrumentation tests in BackupRegressionTest | Reject three mismatches with unchanged existing metadata and empty expenses/savings; preserve valid zero and blank unsettled rows. |
| Existing regression tests | Valid cross-month fixture, historical edit/delete, malformed CSV and state checks continue to pass. |

Standalone Kotlin validator smoke test: 13 assertions passed in local JVM.
This is not Gradle/JUnit or Android instrumentation evidence.
Full local checkout unavailable (GitHub DNS); Android SDK, Gradle, adb
and ktlint not installed. Verify the current head via push and PR CI.

## Compatibility and retest

CSV format unchanged; valid legacy blank savings and valid numeric savings
accepted. A legacy file with inconsistent nonblank savings is intentionally
rejected rather than silently repaired. A full historical-device backup
round trip has not been verified locally. CSV validation is consistency
checking, not authentication: coherent edits to all fields are not detected.

UAT-013–016: validate actual export, preserve dummy backup, restore valid
data, compare balance/history/budget and monthly summary, corrupt only
the savings field on a copy, verify rejection and no partial changes.
Repeat UI/accessibility retest on ML-012A+ML-012B APK. Do not touch user
backups, or claim release readiness before physical evidence and other gates.
