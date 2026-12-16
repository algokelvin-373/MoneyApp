# Release Checklist — MoneyLife v1.0.0 (RC)

Status: **belum siap rilis final; signed RC lama bukan build terbaru.**
Tag final dan submission Play Console belum terverifikasi.

Audit Feature Freeze: 3 Desember 2026 · Branch: `staging` · Baseline: `77a009e`
(Merge PR #36). Tanggal persiapan RC historis: 21 November 2026.

Scope v1.0.0 dan change control: [ML-009](FEATURE_FREEZE_v1.0.0.md).
Berlaku setelah PR ML-009 merged dengan seluruh CI wajib sukses. Jangan
menggunakan checksum, jumlah test, atau hasil smoke RC lama untuk menyatakan
build terbaru siap rilis.

## Metadata build

| Item | Nilai |
| --- | --- |
| `applicationId` release | `com.kelvinht.moneylife` |
| `applicationId` staging | `com.kelvinht.moneylife.staging` |
| `versionName` | `1.0.0` |
| `versionName` staging | `1.0.0-staging` |
| `versionCode` | `10000` |
| JDK / Gradle / AGP | 17 / 8.11.1 / 8.9.1 |
| `minSdk` / `targetSdk` / `compileSdk` | 27 / 36 / 36 |

Kode RC historis: commit `e46cc7a`. Setelah itu ada penambahan fitur dan
perbaikan aplikasi; AAB historis tidak mewakili baseline saat ini.

## Perintah build dan verifikasi

```bash
cd moneylife_app_android
MONEYLIFE_SIGNING_PROPERTIES="/path/ke/signing.properties" \
  ./gradlew :app:testDebugUnitTest :app:ktlintCheck \
  :app:lintDebug :app:lintRelease :app:assembleDebugAndroidTest \
  :app:bundleRelease :app:bundleStaging :app:assembleStaging

./gradlew :app:connectedDebugAndroidTest

jarsigner -verify app/build/outputs/bundle/release/app-release.aab
jarsigner -verify app/build/outputs/bundle/staging/app-staging.aab
sha256sum app/build/outputs/bundle/release/app-release.aab
sha256sum app/build/outputs/bundle/staging/app-staging.aab
```

Ganti `/path/ke/signing.properties` dengan lokasi file signing yang aman.
Keystore dan `signing.properties` disimpan di `.vault/moneylife-release/` dan
tidak masuk Git. Jangan pernah menyalin isi password ke dokumen ini.

## Artefak RC historis — 21 November 2026

| Artefak | Ukuran | SHA-256 |
| --- | ---: | --- |
| `app-release.aab` | 2.752.195 byte | `770aabeee3ce4546bbdaab5dd773546a2a56bd417222454dc18bea8b220be3b3` |
| `app-staging.aab` | 2.752.225 byte | `3ee6279df9cf112f7893134bca57e81c52bfd3c518f3eaf2f9440a79c3056243` |

`jarsigner` menyatakan **`jar verified`** untuk kedua AAB. Peringatan
*self-signed certificate* dan *no timestamp* adalah konsekuensi upload key
lokal; Play App Signing tetap wajib diaktifkan saat upload ke Play Console.

## Bukti pengujian historis — bukan hasil build terbaru

- Unit test: **60 test lulus** (`app/build/test-results/testDebugUnitTest`).
- `ktlintCheck`: lulus.
- `lintDebug` dan `lintRelease`: lulus (`abortOnError = true`).
- `assembleDebugAndroidTest`: lulus.
- `bundleRelease` dan `bundleStaging`: lulus.
- CI Android acuan RC historis:
  [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192)
  pada `a13bba4` — `verify`, `Instrumentation API 27`, dan
  `Instrumentation API 36` hijau. Workflow juga membangun `bundleStaging`.
- Verifikasi ulang lokal RC: 21 November 2026.

## Bukti baseline dan gate yang masih terbuka

- ML-001–ML-008 sudah merged pada baseline `77a009e`, termasuk PR
  [#36](https://github.com/algokelvin-373/MoneyApp/pull/36) untuk akumulasi tabungan.
- CI staging [46867565291](https://github.com/algokelvin-373/MoneyApp/actions/runs/46867565291)
  lulus build, lint, unit test dan instrumentation API 27/36.
  Verifikasi signed release bundle dilewati; ulangi seluruh gate pada build final.

| Gate | Status | Tindakan |
| --- | --- | --- |
| ML-001 | Merged; CI sukses | UAT akumulasi sejak awal bulan hingga tanggal terpilih, rollover, edit/hapus, dan total bulan final. |
| ML-009 | Merged; CI sukses | [Feature Freeze](FEATURE_FREEZE_v1.0.0.md), PR [#37](https://github.com/algokelvin-373/MoneyApp/pull/37). Scope terkunci; bugfix tetap diizinkan. |
| ML-010 / R1, R3, R4, R6 | Regression gate; CI/merge diperlukan | [ML-010 regression matrix](ML-010_REGRESSION_TESTING.md); CI push dan PR terbaru wajib hijau. Temuan integritas savings CSV perlu ditindaklanjuti; UAT fisik tetap terbuka. |
| ML-011 / R7 | Bukti historis | Ulangi smoke/UAT perangkat fisik; TECNO KJ5n/API 33 lulus 23 Nov 2026 untuk build lama. Uji juga release APK API 36. |
| ML-011 / R9 | Implementasi tersedia | Validasi backup dan restore CSV setelah reinstall, file rusak, ekspor laporan, dan disclosure. |
| ML-011 / R10 | Implementasi tersedia | Uji manual TalkBack, font 100%/200%, layout, contrast dan touch target. |
| ML-012 | Perbaikan; CI dan retest terbuka | [UI Refinement](ML-012_UI_REFINEMENT.md), [CSV Integrity / REG-RISK-001](ML-012_CSV_INTEGRITY.md). UAT terbaru wajib sebelum release. |
| ML-013 / R2 | Bukti historis | Build signed APK/AAB final, verifikasi signature dan checksum baru; verifikasi backup upload key. |
| ML-014 / R5, R8 | Terbuka | Verifikasi URL privacy terbaru tanpa login, submit Data Safety, App content, store listing, testers, dan konfigurasi track. |
| ML-015 / R11 | Terbuka | Review readiness, persetujuan rilis, tag final setelah seluruh gate terpenuhi. |
| Keputusan staging | Terbuka | Konfirmasi penggunaan app ID terpisah untuk QA dan app ID production untuk Play Console. |

## Checklist Play Console (belum dieksekusi)

- [ ] Privacy policy URL: `https://algokelvin-373.github.io/MoneyApp/`
- [ ] Data Safety: jawab memakai `docs/DATA_SAFETY.md`; tidak ada data
      dikumpulkan/dibagikan, tidak ada akun, iklan, analytics, atau server.
- [ ] Content rating.
- [ ] Target audience dan Families Policy.
- [ ] Ads declaration: tidak ada iklan.
- [ ] App access: tidak ada login.
- [ ] Store listing: ikon, feature graphic, screenshot, short/full description.
- [ ] Release notes versi `1.0.0`.
- [ ] Testers dan internal testing track.
- [ ] Rollout internal testing.

## Prosedur tag final

1. Selesaikan gate ML-009–ML-014, termasuk pengujian
   fisik build terbaru, smoke release API 36, backup/restore, accessibility,
   dan persiapan Play Console. Bukti R7 lama tidak menggantikan UAT terbaru.
2. Freeze commit release dan pastikan working tree bersih.
3. Jalankan ulang seluruh gate dari checkout bersih.
4. Build AAB final, verifikasi `jarsigner`, hitung SHA-256 final, dan perbarui
   tabel artefak di dokumen ini serta `CHANGELOG.md`.
5. Upload AAB final ke Play Console dan simpan checksum.
6. Tag commit yang sama sebagai `v1.0.0`, lalu push tag.
