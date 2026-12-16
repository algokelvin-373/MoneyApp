# ML-012A — UI Refinement

Status: implementation submitted; final visual comparison, CI and ML-011
retest required. This is not completion of ML-012 or acceptance of ML-011.

Baseline: `f4f4275552630bf07abfca4a057d8b9a460c3ff4` (staging).
References: [History](../ui/history_transaction_page.png) and
[Settings](../ui/setting_page.png); [Feature Freeze](FEATURE_FREEZE_v1.0.0.md).

## Scope and decisions

- History: top app bar, search with explicit text/hint contrast, deliberately
  horizontally scrollable filter strip (category, From and To retained),
  count and Reset Filter, dedicated card/adapter, category vector icons,
  savings amount green and 48dp edit/delete. Existing Home adapter unchanged.
- Settings: three section cards, four direct preset choices that update
  the draft only, selected state exposed, custom positive integer input with
  Rp prefix (raw digits preserved for existing validation), notification rows,
  privacy information and status card, existing backup/restore and link actions.
- No new bottom navigation, overflow actions, pages, domain/data/schema,
  permissions, signing, version, workflows or business-rule changes.
- REG-RISK-001 remains a separate bugfix; do not claim CSV integrity fixed.

## Retest

| Cases | Verify on the new APK |
| --- | --- |
| UAT-003/004/007/010 | History icon and amount mapping, search and combined filters including both dates, reset/count, edit/delete, notes and ordering. |
| UAT-005/006 | All four presets, custom amount, selection state, save, invalid input, historical snapshots and spending totals. |
| UAT-012–016 | Confirmation and status, backup/restore/data integrity on dummy data; REG-RISK-001 remains open. |
| UAT-017/018 | Switch, permission status, time picker, links, settings persistence. |
| UAT-019/020 | Physical device font 100%/200%, TalkBack, layout/scrolling, rotation and smoke. |

Automated coverage: updated preset test and history row color/contrast/action
target test; existing regression suite stays in CI. Check current-head CI
push and PR. No local Android execution: checkout DNS failure and missing SDK,
Gradle, ktlint, adb/emulator. No screenshots of the actual new APK have been
captured here; do not use design PNGs as after-build evidence. Capture actual
before/after screen screenshots using the pre-change and new APK on isolated
QA data (ARTEMIS direct tools), record device/commit, compare against both
references, and attach redacted evidence before accepting the UI.
