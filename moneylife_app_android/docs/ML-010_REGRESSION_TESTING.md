# ML-010 — Full Regression Testing v1.0.0

**Priority:** P0 · Phase 3 — Quality Assurance  
**Date:** 3 December 2026  
**Scope:** `moneylife_app_android`  
**Baseline:** `ab1577b0bcfd2350cf431cc7182a07695f1244af` (merged PR [#37](https://github.com/algokelvin-373/MoneyApp/pull/37)).  
**Feature scope:** [ML-009 Feature Freeze](FEATURE_FREEZE_v1.0.0.md).

## 1. Baseline evidence

The [baseline staging CI run 47029885473](https://github.com/algokelvin-373/MoneyApp/actions/runs/47029885473)
completed successfully: unit tests, ktlint, debug/release lint, instrumentation
APK, release and staging AAB, staging APK, emulator API 27 and 36.
Signed-release verification was skipped; ML-013 remains open. This evidence
does not substitute for the ML-010 feature-branch and PR runs.

## 2. Regression coverage matrix

Test classes below are in `app/src/test` or `app/src/androidTest`.
Coverage means mapped assertions, not a claim that all end-user scenarios
have been executed or that all individual test results are known.

| Freeze ID | Regression coverage | Remaining manual validation |
| --- | --- | --- |
| F01 | OnboardingFlowTest; SettingsOnboardingAboutTest | Fresh install and actual restore picker. |
| F02 | CalculateDailyBudgetUseCaseTest; HomeViewModelTest; AddExpenseFlowTest | Dashboard rendering, date navigation and real rollover. |
| F03 | HistoricalExpenseUseCaseTest; AddExpenseViewModelTest; AddExpenseFlowTest; SavingsAccumulationTest | Complete edit/delete UI and confirmations. |
| F04 | CategoryBudgetTest; CalculateDailyBudgetUseCaseTest; MonthlySummaryCsvExporterTest; AddExpenseFlowTest | Select each of the eight categories on device. |
| F05 | HomeViewModelTest; SettingsPolicyTest; SettingsOnboardingAboutTest; BackupRegressionTest | Custom/preset saves and historical budget lock on device. |
| F06 | ObserveSavingsBalanceUseCaseTest; RolloverDailySavingsUseCaseTest; SavingsAccumulationTest; BackupRegressionTest | Device rollover and end-of-month continuity. |
| F07 | TransactionHistoryFilterTest; TransactionHistoryScreenTest; BackupRegressionTest | Search/reset/date picker and edit/delete UI. |
| F08 | GetMonthlyExpenseSummaryUseCaseTest; MonthlySummaryCsvExporterTest; MonthlyChartSummaryTest; MonthlySummaryScreenTest; BackupRegressionTest | Save report through Android document picker. |
| F09 | CsvBackupRestoreTest; MoneyLifeDatabaseMigrationTest; BackupRegressionTest | Actual backup/export, uninstall/reinstall, restore, file metadata and empty snapshot overwrite protection. |
| F10 | ReminderSettingsTest; DailyExpenseNotificationContentTest; SettingsPolicyTest; SettingsOnboardingAboutTest | Actual alarm delivery, OS permission changes and restart. |
| F11 | SettingsPolicyTest; SettingsOnboardingAboutTest | Settings persistence and external links. |
| F12 | UiAccessibilityTest; SecurityPrivacyConfigurationTest | TalkBack, font 100%/200%, physical layout, public privacy policy and Data Safety (ML-014). |

## 3. Added regression cases

| ID | Test | Expected result |
| --- | --- | --- |
| REG-001 | Restore fixture with expense and savings, mixed budget snapshots and escaped multiline note; read history, Home balance and monthly report; edit manual savings and delete historical expense. | Exact restored data, day-by-day savings, correct spending totals, historical recalculation and isolation between months. |
| REG-002 | Unknown category, negative expense, duplicate expense/day/state, header-only CSV. | Reject each input with no writes to expenses, savings or state. |
| REG-003 | Initialized metadata versus non-default budget. | Default metadata is not user data; custom budget is user data. |

These cases use an in-memory Room database and a temporary app-cache CSV.
They do not overwrite the public Downloads backup or modify application code.
The fixture exercises restore, not an actual export/uninstall/reinstall round trip.

## 4. Source-review findings and open gates

- **REG-RISK-001 — P0 candidate, CSV savings integrity:** restore currently
  checks the saved daily savings amount is nonnegative but does not compare it
  to settled savings recalculated from spending, daily limit and manual
  savings. An edited positive savings value can therefore be accepted by the
  parser. Source-review finding, not a reproduced device failure. Validate
  with controlled fixtures and assess legacy snapshot compatibility before
  changing the format/validation in a dedicated bugfix (ML-012 or earlier
  if confirmed as a release blocker). Never test on a user's actual backup.
- The new test suite does not assert that a backup was written to shared
  storage. Perform a full export/reinstall/restore and compare the exact
  dataset on a dedicated physical test device at ML-011.
- The baseline ML-002 PR had a historical API 36 infrastructure failure
  (KSP resolution), while the current staging CI passes both emulator jobs.
- Physical UAT, TalkBack, device alarms, public Privacy Policy, Data Safety,
  release signing and Play Console remain separate gates.

## 5. Execution and exit criteria

- Local environment: GitHub DNS prevents checkout; Android SDK, Gradle,
  ktlint and adb/emulator unavailable. Local full Android checks not run.
- Pre-push review: new test-only changes plus regression and release
  documentation; no feature, workflow, app schema or ruleset changes.
- Run existing Android CI on the new branch push and on the PR to staging.
  Require all verify and emulator jobs on the latest head to be successful.
  Record any failures and fixes; do not infer results from earlier commits.
- Test evidence: CI run logs and uploaded build/instrumentation reports.
  ML-010 execution status is not complete until current-head CI is green
  and PR is merged. An unresolved release-blocker candidate must be tracked
  and investigated before release. ML-011 can execute UAT once ML-010
  regression gate is green; ML-012 handles confirmed defects.
- No release approval or final tag from this task.

## 6. Follow-up ML-012B — REG-RISK-001

The finding above is historical. The corrective implementation checks each
nonblank DAILY savings value against max(daily limit - actual spending, 0)
plus the sum of TABUNGAN transactions on the same date before the database
transaction. Invalid or overflowing totals are rejected. Blank savings stays
unsettled. See [ML-012B](ML-012_CSV_INTEGRITY.md) for regression and retest gates.
Final resolution requires latest CI and physical UAT-016; not yet accepted.
