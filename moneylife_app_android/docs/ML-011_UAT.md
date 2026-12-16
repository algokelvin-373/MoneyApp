# ML-011 — User Acceptance Testing v1.0.0

**Priority:** P0 · Phase 3 — Quality Assurance
**Status:** Preparation complete; physical execution pending. No UAT result claimed.
**Scope:** moneylife_app_android · F01–F12 from [Feature Freeze](FEATURE_FREEZE_v1.0.0.md)
**Test build:** staging commit `9327b17030fbd5d60280401c2b477898b3e8e9f5`, version 1.0.0-staging / 10000,
package com.kelvinht.moneylife.staging.
**Evidence:** [CI staging 47054863263](https://github.com/algokelvin-373/MoneyApp/actions/runs/47054863263)
completed successfully (verify, API 27, API 36).
Artifact: moneylife-staging-apk (ID 15694217540), moneylife-staging.apk.
ML-010 PR #38 merged; [regression findings](ML-010_REGRESSION_TESTING.md).

## 1. Safety and environment

- Use a dedicated physical QA device and dummy financial records only.
  The browser chat cannot access the user's local USB/ADB. Execute locally.
- Record adb devices -l, selected device model, Android release/API, device
  time/time zone, package, installed version, APK SHA-256 and actual source SHA.
  Do not publish a device serial or personal financial records.
- Verify a single authorized device or explicitly choose its serial with adb -s.
  Download the artifact from the exact run above (or revalidate a newer staging
  build). Do not substitute an old APK with the same versionName.
- Before opening or installing the staging app, inspect existing app data and
  shared Downloads/MoneyLife/MoneyLife_Backup.csv. Staging and production may
  share that backup path. Preserve existing files outside it and use an isolated
  QA device. Do not overwrite user backups or clear/uninstall any app containing
  real data. Only uninstall/clear the staging package after explicit approval,
  and after verifying a separate copy of the dummy test backup.
- Do not change the device clock, revoke permissions, reboot, enable TalkBack,
  or alter system settings without the operator's approval. Restore the original
  settings after tests. If genuine rollover cannot be exercised, mark BLOCKED;
  do not substitute emulator results for physical UAT.

## 2. Test cases — all initially NOT RUN

Use deterministic dummy notes prefixed ML011. For financial scenarios assume a
clean staging dataset, budget Rp100,000 and initial settled savings S for the
selected month; S=0 for a clean first day. Record actual before/after amounts
rather than assuming a device has no existing data.

| ID | Scope | Scenario / action | Expected result | Result |
| --- | --- | --- | --- | --- |
| UAT-001 | F01 | Fresh staging install; start onboarding, back, rotate, reject zero budget, complete or skip | Three steps, validation, completion persisted; no crash | NOT RUN |
| UAT-002 | F02 | Open Home, navigate today and past dates; attempt future date | Correct date, daily totals and category display; future rejected | NOT RUN |
| UAT-003 | F03 | Add Makan Rp60,000 with note ML011-Makan; edit to Rp70,000; confirm delete | Totals 60,000 -> 70,000 -> 0; confirmation; persistence | NOT RUN |
| UAT-004 | F04 | Add dummy record for each of eight frozen categories; inspect category sums | Seven spending categories included in spending; Tabungan excluded from spending | NOT RUN |
| UAT-005 | F05 | Select each preset, save custom Rp125,000, reject invalid value; restore Rp100,000 | Valid budgets persist; past day snapshot unchanged | NOT RUN |
| UAT-006 | F02/F05 | With Rp100,000 limit, test Rp80,000, Rp100,000 and Rp110,000 spending | 80%, 100%, over-limit Rp10,000; remaining never negative | NOT RUN |
| UAT-007 | F06 | Clean test day: spend Rp60,000, add Tabungan Rp20,000, edit to Rp25,000 then delete and re-add Rp20,000 | Spending Rp60,000, remaining Rp40,000; balance S+20,000 -> S+25,000 -> S -> S+20,000 | NOT RUN |
| UAT-008 | F06 | Allow test day from UAT-007 to roll over; refresh/relaunch; navigate dates | Settled day Rp60,000 (40,000+20,000); no double count; current-month cumulative until selected day | NOT RUN |
| UAT-009 | F06 | Month-end rollover and reopen prior month; repeat refresh | New month starts at zero before manual savings; previous month final preserved; no duplicate settlement | NOT RUN |
| UAT-010 | F07 | Search dummy note case-insensitively, filter category and date range, reset, edit/delete result | Inclusive bounds, combined filters, newest first, updated results | NOT RUN |
| UAT-011 | F08 | Select month/current month, compare totals/category/chart and export report with document picker | Totals reconcile with dummy data; CSV report opens and is not a backup | NOT RUN |
| UAT-012 | F09 | Auto snapshot and manual backup, check confirmation and backup metadata | CSV exists, time/size correct, cancel does not intentionally overwrite | NOT RUN |
| UAT-013 | F01/F09 | Copy dummy backup separately; approved uninstall/reinstall staging, clean launch, restore via picker | Transactions, notes, limits, saved balances and last-active state reconcile; original file not lost | NOT RUN |
| UAT-014 | F09 | Attempt restore of corrupted header, invalid category, duplicate rows and header-only CSV on clean QA data | Rejected, no partial writes; valid backup still available | NOT RUN |
| UAT-015 | F09 | With existing dummy data try restore; inspect empty-launch overwrite protection | Restore blocked on nonempty data; empty snapshot does not overwrite preserved backup | NOT RUN |
| UAT-016 | F09/F06 | REG-RISK-001: on a copy of a valid dummy CSV with a settled daily row, change only positive savings amount (e.g. 60,000 to 999,999); restore on clean staging | Desired integrity: reject inconsistent savings; if accepted, record reproducible FAIL and exact observed balance; do not call expected rejection a current implemented feature | NOT RUN |
| UAT-017 | F10 | Configure reminder time, enable/disable, exercise permission denied/granted where supported | Status accurately reflects permission/switch; actual local notification delivered within OS scheduling limits | NOT RUN |
| UAT-018 | F11 | Settings persistence, About version, privacy/project/feedback actions; launch offline | Settings persist; links route externally; core features work without network | NOT RUN |
| UAT-019 | F12 | Font scale 100% and 200%, TalkBack, touch targets, rotate | Controls reachable, no clipped critical content; correct labels and selected state | NOT RUN |
| UAT-020 | F02/F03/F06/F12 | Force-stop/relaunch staging and smoke on physical API 36 if available | Data and balance persist, no crash; record actual OS and separate release-variant smoke gate | NOT RUN |

For UAT-009, UAT-017 and API 36/release variant smoke, record BLOCKED when
the device/time/build does not support the test. A staging APK is not proof
of final signed release APK testing; retain the separate release gate.
A permission-dialog appearance varies by Android version. Do not mark a
not-applicable platform-specific branch PASS without evidence.

## 3. Execution record

| Metadata | Value |
| --- | --- |
| Tester / date | Pending |
| Device model / OS / API | Pending |
| Build SHA / APK SHA-256 | Pending |
| Installed version / package | Pending |
| Evidence location | Pending |
| PASS / FAIL / BLOCKED / NOT RUN | 0 / 0 / 0 / 20 |

For each executed case, record actual result, status, timestamp, evidence
(screenshot/logcat/CSV comparison; redact sensitive data), and finding ID.
For REG-RISK-001 record the original and changed savings values, actual
restore behavior and resulting balance from synthetic data. Do not fix
production code in this UAT PR. Track verified defects for ML-012.

## 4. Exit criteria

- All applicable F01–F12 physical scenarios executed on the approved device;
  remaining device/version/timing gaps explicitly recorded.
- Backup round trip and financial balances reconciled; failures recorded.
- REG-RISK-001 validated or explicitly blocked with follow-up.
- Owner reviews UAT evidence and prioritizes findings for ML-012.
- Update this document with actual results before closing ML-011. PR CI
  remains required; green CI alone does not establish physical acceptance.
- No final release approval or tag at this stage.

## 5. Retest follow-up — ML-012B

After merging the corrective implementation in
[ML-012B](ML-012_CSV_INTEGRITY.md), execute UAT-013 through UAT-016 again
using the new staging APK and isolated synthetic data. UAT-016 must reject
the inconsistent nonnegative settled savings field and preserve all original
local state. Verify a correct settled value, a valid zero and an unsettled
blank value. Reconcile Home and Monthly Summary after valid restore.
Preserve earlier evidence; do not claim the retest passed without actual
device evidence. Revalidate the remaining UI cases in
[ML-012A](ML-012_UI_REFINEMENT.md).
