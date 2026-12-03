# Catatan Perbaikan — `moneylife_app_android`

> **Bukti historis:** branch `r7-physical-smoke`, audit 23 Nov 2026. Status terkini ada pada bagian audit 2 Desember 2026 di bawah.
> **Scope:** hanya `moneylife_app_android/` (app native baru). Temuan untuk `money_app_android` dikeluarkan dari dokumen ini.
> **Baseline historis (24 Okt 2026):** `:app:testDebugUnitTest` **BUILD SUCCESSFUL** (54 test) · `:app:assembleDebug` **BUILD SUCCESSFUL** · `:app:assembleRelease` **BUILD SUCCESSFUL** (R8 + shrinkResources) · `:app:lintDebug` **BUILD SUCCESSFUL** (abortOnError) · `:app:ktlintCheck` **BUILD SUCCESSFUL** · `:app:assembleDebugAndroidTest` **BUILD SUCCESSFUL** (test instrumentasi belum dieksekusi — environment tanpa device/emulator) · JDK 17 / AGP 8.6.1.
> **Verifikasi RC (21 Nov 2026):** AGP 8.9.1 / Gradle 8.11.1 / JDK 17 · **60 unit test** lulus · `ktlintCheck`, `lintDebug`, `lintRelease`, `assembleDebugAndroidTest`, `bundleRelease`, dan `bundleStaging` **BUILD SUCCESSFUL** · signed AAB release/staging **`jar verified`** · SHA-256 release `770aabee…`, staging `3ee6279d…`. Detail di `docs/RELEASE_CHECKLIST_v1.0.0.md`.
> **Status eksekusi P0 (16 Nov 2026):** R1 (`5bb8f43`), R2 (`9c26788`), R4 (`e024186`), dan R5 (`7e12dfd`, publikasi `f9e714e`) sudah di-commit dan di-push. Privacy policy tersedia di `https://algokelvin-373.github.io/MoneyApp/` (HTTP 200 tanpa login, terverifikasi 16 Nov 2026). R3 terverifikasi lewat CI emulator (lihat R6). Yang tersisa untuk R5 hanya input URL dan submit form Data Safety di Play Console oleh pemilik akun. Dokumen privacy/Data Safety kini **version-neutral**; halaman publik sumbernya sudah diperbarui, tetapi deploy dari `staging` masih diblokir environment protection GitHub Pages.
> **Status R6 (21 Nov 2026):** CI run [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192) **hijau** untuk `verify`, `Instrumentation API 27`, dan `Instrumentation API 36`. `bundleRelease`, `bundleStaging` (R8 + `shrinkResources`), dan 5 instrumentation test menjadi release gate di setiap push/PR.
> **Status R7 (23 Nov 2026):** APK release signed `1.0.0` lulus physical smoke test pada TECNO KJ5n / Android 13 (API 33): clean install, tambah/hapus transaksi, tanggal lampau, rotasi dan process recreation, restart, rollover nyata 30 Nov→1 Des, batas Rp100.000 dan >Rp100.000, migrasi Room v1→v2, serta uninstall/reinstall. Detail: `docs/R7_PHYSICAL_SMOKE_TEST.md`.

## Status terkini — audit Feature Freeze 3 Desember 2026

Baseline `77a009e` pada staging (PR #36). Semua ML-001–ML-008 sudah
merged. [CI staging 46867565291](https://github.com/algokelvin-373/MoneyApp/actions/runs/46867565291)
sukses pada build/lint/test dan instrumentation API 27/36; signing final
belum diverifikasi. ML-001 sudah mengikuti saldo akumulatif sampai tanggal
terpilih. CI PR ML-002 historis gagal resolusi KSP di API 36; staging
terbaru hijau, tetapi UAT backup/restore tetap wajib.

Keputusan: GO untuk ML-009 dengan scope di
[Feature Freeze](docs/FEATURE_FREEZE_v1.0.0.md). Status ML-009 selesai hanya
setelah CI push dan PR commit terbaru sukses serta PR merged. Validasi
ML-010/ML-011, bug fix dan persiapan rilis tetap terbuka.

## Audit historis — dokumentasi 2 Desember 2026

Baseline source `7fc79ac` pada `staging` mencakup merge PR #34.
CI push dan PR ML-007 pada `dc4f8e1` berhasil
([push](https://github.com/algokelvin-373/MoneyApp/actions/runs/46827972850),
[PR](https://github.com/algokelvin-373/MoneyApp/actions/runs/46827981657)).
CI baseline staging [46846223479](https://github.com/algokelvin-373/MoneyApp/actions/runs/46846223479)
belum selesai saat audit. Bukti ini bukan pengujian final untuk ML-008.

| Task | Status audit baseline | Bukti / tindak lanjut |
| --- | --- | --- |
| ML-001 | Perbaikan terarah; verifikasi CI diperlukan | Business rule: akumulasi saldo sampai tanggal terpilih, bukan saldo yang sama sepanjang bulan. Query dibatasi tanggal; uji unit/Room ditambahkan. |
| ML-002 | Merged | PR [#28](https://github.com/algokelvin-373/MoneyApp/pull/28): validasi backup dan status file; regression restore tetap diperlukan. |
| ML-003 | Merged | PR [#29](https://github.com/algokelvin-373/MoneyApp/pull/29) dan [#30](https://github.com/algokelvin-373/MoneyApp/pull/30): resource cleanup, privasi, credential audit; verifikasi halaman publik terbaru belum dibuktikan. |
| ML-004 | Merged | PR [#31](https://github.com/algokelvin-373/MoneyApp/pull/31): onboarding tiga langkah. |
| ML-005 | Merged | PR [#32](https://github.com/algokelvin-373/MoneyApp/pull/32): pengaturan budget, notifikasi dan backup. |
| ML-006 | Merged | PR [#33](https://github.com/algokelvin-373/MoneyApp/pull/33): pencarian/filter riwayat. |
| ML-007 | Merged | PR [#34](https://github.com/algokelvin-373/MoneyApp/pull/34): UI/UX dan accessibility; uji perangkat masih terbuka. |
| ML-008 | Dalam perubahan dokumentasi ini | Selesai setelah verifikasi CI dan merge PR dokumentasi. |
| ML-009–ML-015 | Gate berikutnya | Feature freeze, regression, UAT, bug fix, RC, Play Store preparation, release readiness review. |

### Catatan validasi sebelum feature freeze

- `DailyBudget` menghitung tabungan harian sebagai sisa budget nonnegatif
  ditambah transaksi Tabungan. `GetMonthlyExpenseSummaryUseCase` memasukkan
  tabungan manual hari ini ke total bulan berjalan.
- Business rule ML-001 dikonfirmasi: saldo Home bertambah dari hari ke hari,
  sampai tanggal terpilih. `ObserveSavingsBalanceUseCase` membatasi tabungan
  settled pada tanggal tersebut dan paling lambat kemarin; tabungan manual
  hari ini hanya ditambahkan untuk hari ini. Total bulan final tetap ada di
  Monthly Summary. Unit test dan instrumentation Room mencakup cutoff tanggal,
  rollover, edit/hapus, dan pergantian bulan. Merge hanya setelah CI terbaru
  sukses; UAT perangkat fisik tetap diperlukan pada ML-011.
- CSV backup sudah tersedia, tetapi bukan backup terenkripsi. Restore pada
  data pengguna kosong, pemulihan setelah reinstall, validasi file rusak,
  dan pencegahan overwrite snapshot kosong perlu diuji pada build terbaru.
- Bukti R1–R11 dan gelombang 1–6 di bawah merupakan riwayat audit sebelumnya,
  bukan status lulus untuk build saat ini. Bukti final wajib diulang setelah
  feature freeze; lihat [release checklist](docs/RELEASE_CHECKLIST_v1.0.0.md).

## Riwayat audit sebelumnya (Oktober–November 2026)

### Perubahan pasca-audit (19–21 Nov 2026)

- Batas harian dapat dipilih **Rp 50.000** atau **Rp 100.000**; snapshot batas
  disimpan per tanggal dan tanggal lampau terkunci pada nilai hari itu.
- Daftar pengeluaran dapat discroll dan jarak tombol **Catat Pengeluaran**
  diperbaiki.
- Build variant `staging` ditambahkan (`com.kelvinht.moneylife.staging`,
  `MoneyLife Staging`, `versionNameSuffix "-staging"`).
- CI membangun `bundleStaging` selain `bundleRelease`.
- Dokumen privasi/Data Safety dibuat version-neutral; `CHANGELOG.md` dan
  `docs/RELEASE_CHECKLIST_v1.0.0.md` ditambahkan.
- Commit penting: `0578f71` (merge PR #5), `29a4dc5` (staging variant),
  `a13bba4` (docs privacy/Data Safety/CHANGELOG), `e46cc7a` (revert percobaan
  trigger Pages dari staging).

## Status pengerjaan

| Gelombang | Isi                                                              | Status         | Branch / Commit                                           |
| --------- | ---------------------------------------------------------------- | -------------- | --------------------------------------------------------- |
| 1         | #1, #2, #3 (kerusakan data)                                      | ✅ **Selesai** | `fix/gelombang-1` → merge `035d663` di `dev/improvements` |
| 2         | #4, #5, #6, #7, #8, #9, #10 (logika & konsistensi)               | ✅ **Selesai** | `fix/gelombang-2` → merge di `dev/improvements`           |
| 3         | #20, #21, #22, #23, #24 (test ViewModel + androidTest + migrasi) | ✅ **Selesai** | `fix/gelombang-3` → merge di `dev/improvements`           |
| 4         | #11, #12, #13 (string + state)                                   | ✅ **Selesai** | `fix/gelombang-4` → merge di `dev/improvements`           |
| 5         | #25, #26, #27, #28, #29 (R8, dependency, CI, lint, JDK)          | ✅ **Selesai** | `fix/gelombang-5` → merge di `dev/improvements`           |
| 6         | #14–#19, #30–#38 (P2 detail, P4–P6 hygiene)                      | ✅ **Selesai** | `fix/gelombang-6` → merge di `dev/improvements`           |

### Gelombang 1 — detail (selesai)

| #   | Fix yang dikerjakan                                                                                                                                                  | Commit    | Test penjaga                                                                                           |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------- | ------------------------------------------------------------------------------------------------------ |
| 1   | Rollover men-settle **setiap** hari dari `lastActiveDate` s/d `today - 1` (hari ini belum final) dalam **satu transaksi**; hari tanpa data = tabung penuh Rp 100.000 | `c259660` | 10 test `RolloverDailySavingsUseCaseTest` (gap 3 hari, gap panjang, hari berjalan, single transaction) |
| 2   | `AddExpenseUiState` default `amountInput = ""`, `note = ""` — form tidak lagi terisi transaksi fiktif                                                                | `db4c2db` | `AddExpenseUiStateTest`                                                                                |
| 3   | `AddExpenseUseCase` & `DeleteExpenseUseCase` menulis expense + `daily_savings` dalam satu `RoomDatabase.withTransaction` lewat port `TransactionRunner`              | `136c75b` | `HistoricalExpenseUseCaseTest` (write dalam 1 transaksi + jalur gagal)                                 |

### Gelombang 2 — detail (selesai)

| #   | Fix yang dikerjakan                                                                                                                                           | Commit    | Test penjaga                              |
| --- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------- | ----------------------------------------- |
| 4   | Batas harian bersumber dari satu konstanta; label memakai placeholder `%1$s`; `limit_placeholder` dihapus dan "Limit: 100k" dihitung dari `DailyBudget.limit` | `d928929` | `CalculateDailyBudgetUseCaseTest`         |
| 5   | Pagu kategori pindah ke domain (`CategoryBudget`), UI "Atur Limit" yang mati dihapus                                                                          | `bb6efc6` | `CategoryBudgetTest`                      |
| 6   | Header kartu utama punya id dan menampilkan "HARI INI" atau tanggal terpilih                                                                                  | `469ba24` | `DateUtilsTest`                           |
| 7   | Blok "SUMBER DANA / DOMPET" dan teks sinkronisasi dompet dihapus karena fitur dompet belum ada                                                                | `372e1e8` | `:app:assembleDebug`                      |
| 8   | Label saldo tabungan eksplisit menyebut bulannya ("Saldo Tabungan · Okt 2026")                                                                                | `76e6bb8` | `DateUtilsTest` (`monthLabel`)            |
| 9   | `refresh()` hanya dipanggil dari `onResume`; `init` dan callback result dihapus                                                                               | `37a896b` | `:app:assembleDebug`                      |
| 10  | Perbandingan tanggal memakai `LocalDate` lewat `DateUtils.isTodayOrPast` / `isPast`                                                                           | `2e465e3` | `DateUtilsTest` (hari ini, lampau, besok) |

### Gelombang 3 — detail (selesai)

| #   | Fix yang dikerjakan                                                                                                                                                                                                                                                                                                                     | Commit    | Test penjaga                                                                                        |
| --- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------- | --------------------------------------------------------------------------------------------------- |
| 20  | `HomeViewModelTest` (11 test: navigasi tanggal, guard masa depan, status budget, rollover lewat `refresh()`, hapus expense) dan `AddExpenseViewModelTest` (11 test: validasi nominal, quick amount + batas maksimum, reset, `selectDate`, jalur error). Test memakai `kotlinx-coroutines-test` + fake repository in-memory yang reaktif | `38eff73` | 22 test ViewModel (total unit test 21 → 50); diuji balik dengan mutasi guard tanggal → 2 test gagal |
| 21  | Sudah selesai bersama #1 di gelombang 1 (tidak ada pekerjaan baru di gelombang 3)                                                                                                                                                                                                                                                       | `c259660` | `RolloverDailySavingsUseCaseTest` (gap 3 hari, gap panjang, hari berjalan)                          |
| 22  | `AddExpenseFlowTest` (androidTest): `fabAdd` membuka form, simpan → total & daftar di Home ikut diperbarui lewat database, `EXTRA_DATE_KEY` dipakai form dan expense tersimpan pada tanggal itu; DB dibersihkan per test                                                                                                                | `4436b4a` | 3 test instrumentasi (`:app:assembleDebugAndroidTest` BUILD SUCCESSFUL)                             |
| 23  | `MoneyLifeDatabaseMigrationTest` (androidTest): `createDatabase(v1)` + data expense → `runMigrationsAndValidate(v2)`; data lama utuh, `daily_savings`/`app_state` terbentuk dan bisa diisi. `1.json` diekspor jujur dari definisi Room v1 (bukan tulis tangan) + `room-testing` + `schemas` sebagai assets androidTest                  | `f427e16` | 2 test instrumentasi; skema 1.json/2.json ikut ter-package di APK test                              |
| 24  | `exportSchema = true` + `ksp` arg `room.schemaLocation` → `app/schemas/.../MoneyLifeDatabase/2.json` tersimpan di repo                                                                                                                                                                                                                  | `0f7f20f` | `:app:kspDebugKotlin` menghasilkan `2.json`                                                         |

> Catatan #22/#23: saat gelombang 3 belum ada device/emulator lokal, jadi test hanya terkompilasi. Sejak R6, kelima test dieksekusi di CI pada emulator API 27 dan API 36 dan semuanya hijau; APK test tetap memuat `assets/com.kelvinht.moneylife.data.local.MoneyLifeDatabase/{1,2}.json`.

### Gelombang 4 — detail (selesai)

| #   | Fix yang dikerjakan                                                                                                                                                                                                                                                                                                                                                        | Commit               | Test penjaga                                                                              |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------- | ----------------------------------------------------------------------------------------- |
| 11  | Semua string tampilan yang sebelumnya hardcoded di Kotlin pindah ke `strings.xml`: format "Sisa", "% Terpakai", "Lebih … dari batas harian", kondisi budget, dan format kategori. Error form menjadi `@StringRes` di state, lalu di-resolve `getString()` di Activity; pesan mentah exception tidak lagi ditampilkan                                                       | `b669983`            | `:app:testDebugUnitTest`; `AddExpenseViewModelTest` (jalur error), `RupiahFormatterTest`  |
| 12  | Seluruh literal `android:text` di layout dipindah ke `strings.xml` (termasuk label kategori, badge, quick amount, empty state, tombol FAB). String mati dihapus; hints nominal/catatan sekarang memakai resource. Tidak ada string resource yang tersisa tanpa pemakai                                                                                                     | `1616c11`            | `:app:assembleDebug`; verifikasi 0 literal `android:text` dan 0 string tak terpakai       |
| 13  | `HomeUiState` berhenti menyimpan teks siap-tampil. State kini memegang `spent`, `limit`, `remaining`, `overSpent`, `savingsBalance`, `spentByCategory`, `budgetStatus`, dan item expense mentah (`amount`, `createdAt`); seluruh formatting dilakukan di `MainActivity`/`ExpenseAdapter`. `dateLabel` juga dihitung di UI. Format compact kategori dikeluarkan dari domain | `89d88eb`, `c506b14` | `HomeViewModelTest` (nilai mentah, `spentByCategory`, `overSpent`), `RupiahFormatterTest` |

### Gelombang 5 — detail (selesai)

| #   | Fix yang dikerjakan                                                                                                | Commit    | Test penjaga                                                                                       |
| --- | ------------------------------------------------------------------------------------------------------------------ | --------- | -------------------------------------------------------------------------------------------------- |
| 25  | `minifyEnabled true` + `shrinkResources true` di `release`, aturan keep Room di `proguard-rules.pro`               | `74062b4` | `:app:assembleRelease` BUILD SUCCESSFUL                                                            |
| 26  | Hapus `androidx.fragment.ktx` & `androidx.lifecycle.livedata.ktx` dari `app/build.gradle` dan `libs.versions.toml` | `3673c26` | `:app:testDebugUnitTest` · `:app:assembleDebug` BUILD SUCCESSFUL                                   |
| 27  | Tambah `.github/workflows/android.yml` minimal: `testDebugUnitTest` + `ktlintCheck` + `lintDebug` per push/PR      | `3f98498` | Konfigurasi CI (JDK 17, `working-directory: moneylife_app_android`)                                |
| 28  | Tambah ktlint (`org.jlleitschuh.gradle.ktlint`) + blok `lint { abortOnError = true }`; format kode ke gaya ktlint  | `910668e` | `:app:ktlintCheck` · `:app:lintDebug` BUILD SUCCESSFUL                                             |
| 29  | Naikkan `sourceCompatibility`/`targetCompatibility` dan `kotlinOptions.jvmTarget` ke Java 17                       | `5a9a0a1` | `:app:testDebugUnitTest` · `:app:assembleDebug` · `:app:assembleDebugAndroidTest` BUILD SUCCESSFUL |

### Gelombang 6 — detail (selesai)

| #   | Fix yang dikerjakan                                                                                                                       | Commit    | Test penjaga                                                                 |
| --- | ----------------------------------------------------------------------------------------------------------------------------------------- | --------- | ---------------------------------------------------------------------------- |
| 14  | `refresh()` diserialisasi dengan `Mutex`; pembacaan/penulisan `lastTodayKey` dan rollover berada dalam satu critical section              | `91b2e32` | `HomeViewModelTest` (refresh & navigasi tanggal)                             |
| 15  | Tidak ada pekerjaan baru — pesan error generik sudah dikerjakan di gelombang 4                                                            | `b669983` | `AddExpenseViewModelTest` (jalur error)                                      |
| 16  | Rename id layout `textAverage` → `textSavings` dan binding di `MainActivity`                                                              | `aee4b07` | `:app:assembleDebug`                                                         |
| 17  | Format tanggal panjang memakai bulan singkat (`EEEE, d MMM yyyy`) sesuai mockup                                                           | `b6e9dda` | `DateUtilsTest` (`Jumat, 9 Okt 2026`)                                        |
| 18  | `reset()` hanya mengosongkan nominal/catatan/error; kategori dan tanggal tetap                                                            | `3e76d60` | `AddExpenseViewModelTest` (kategori tetap `JAJAN`)                           |
| 19  | State form disimpan di `SavedStateHandle` lewat factory `CreationExtras`; tanggal/isi form pulih setelah proses mati                      | `f15f202` | `AddExpenseViewModelTest` (state dipulihkan dari handle yang sama)           |
| 30  | `versionName "1.0.0"` + skema `versionCode = major*10000 + minor*100 + patch` → `10000`                                                   | `d3e5766` | `:app:assembleDebug`                                                         |
| 31  | AGP dinaikkan ke 8.6.1; baris `android.suppressUnsupportedCompileSdk=35` dihapus                                                          | `5508510` | `:app:testDebugUnitTest` · `assembleDebug` · `assembleRelease` · `lintDebug` |
| 32  | PNG duplikat `moneylife_app_android/ui/*.png` dihapus; aset tetap di root `ui/moneylife`                                                  | `5adcd0f` | `git status` bersih                                                          |
| 33  | Folder `%GRADLE_USER_HOME%/` dihapus dan ditambahkan ke `.gitignore`                                                                      | `6a7a7e0` | `git status` bersih                                                          |
| 34  | Root `README.md` menyebut `moneylife_app_android` + perintah build/test/lint                                                              | `aac8e23` | Review dokumentasi                                                           |
| 35  | `android:allowBackup="false"` — data keuangan tidak lagi ikut backup otomatis                                                             | `e6774b3` | `:app:lintDebug`                                                             |
| 36  | `contentDescription` tombol kembali/reset pindah ke `@string/navigate_back` & `@string/reset_form`                                        | `1f29b71` | `:app:lintDebug`                                                             |
| 37  | Elemen dekoratif (`brand_mark`, `info_mark`, avatar, inisial kategori, emoji, empty-state symbol) diberi `importantForAccessibility="no"` | `bd8505d` | `:app:lintDebug`                                                             |
| 38  | Warna tagline `#B8D5D0` pindah ke `@color/headerTagline` di `colors.xml`                                                                  | `bd46bf0` | `:app:lintDebug`                                                             |

## Snapshot cepat

| Metrik            | Nilai                                                                                       | Catatan                                                                           |
| ----------------- | ------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| Branch rilis      | `staging`                                                                                    | Kode RC `e46cc7a`; commit dokumentasi RC terpisah                                 |
| Kotlin main       | 44 file / 1.812 LOC                                                                         | Clean Architecture: `presentation → domain ← data` (+ `TransactionRunner`)        |
| Unit test         | 14 file test / **60 test** / 1.350 LOC                                                      | 22 test ViewModel, 38 test `domain`/state/formatter; `kotlinx-coroutines-test`    |
| androidTest       | 2 file / 5 test / 282 LOC                                                                   | alur antar-activity + migrasi Room v1→v2; **5/5 lulus di API 27 & 36 via CI**      |
| Layout / drawable | 4 / 21                                                                                      | `activity_main`, `activity_add_expense`, `activity_privacy_policy`, `item_expense` |
| String resource   | 88 didefinisikan                                                                            | 0 `android:text` literal di layout                                                |
| Build             | Kotlin 1.9.0 · KSP · Room 2.6.1 · compileSdk 36 · minSdk 27                                 | **JDK 17 / `jvmTarget 17`** · **AGP 8.9.1** · Gradle 8.11.1 · skema Room diekspor (`app/schemas`) |
| Release           | `minifyEnabled true` · `shrinkResources true` · `versionName "1.0.0"` / `versionCode 10000` | RC signed AAB release `770aabee…`, staging `3ee6279d…`; checksum final setelah freeze |
| CI / lint         | `.github/workflows/android.yml` · `lintDebug` + `lintRelease` · ktlint · R8/AAB · `bundleStaging` · emulator API 27/36 | CI [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192) hijau; 5 instrumentation test + checksum AAB |
| Privasi           | `allowBackup="false"` · privacy policy publik di GitHub Pages                               | <https://algokelvin-373.github.io/MoneyApp/> · dokumen version-neutral (`docs/DATA_SAFETY.md`); deploy halaman terbaru masih tertunda |

---

## Kesiapan release v1.0.0 — snapshot historis 23 Nov 2026

**Keputusan: BELUM siap untuk Google Play Production.** Fitur inti dan arsitektur sudah cukup baik untuk kandidat v1.0.0, tetapi release belum memenuhi gate teknis, pengujian perangkat, dan persyaratan publikasi. Build debug/internal QA boleh dilanjutkan; tag final `v1.0.0` baru dibuat setelah seluruh item P0 di bawah lulus.

| ID  | Prioritas | Release gate / temuan                                              | Kondisi saat audit                                                                                                                                                                     | Syarat selesai                                                                                                                                                                                                                                                                                                                                                                         |
| --- | --------- | ------------------------------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| R1  | P0        | ✅ **Target API Google Play sudah memenuhi kebijakan saat ini.**   | `compileSdk`/`targetSdk` 36, AGP 8.9.1, Gradle 8.11.1. Unit test (60), ktlint, lint debug/release, androidTest build, `bundleRelease`, dan `bundleStaging` lulus pada 21 Nov 2026. Commit `5bb8f43` sudah di-push. | **Selesai.** Runtime API 36 telah diverifikasi melalui instrumentation R3; smoke APK release pada emulator API 36 tetap tercatat di Definition of Done. Referensi: [Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878). |
| R2  | P0        | ✅ **Signed release AAB tersedia dan terverifikasi.**               | Signing membaca file eksternal melalui `MONEYLIFE_SIGNING_PROPERTIES`; upload key RSA 4096-bit dan kredensial acak disimpan di `.vault/moneylife-release` yang di-ignore Git. `jarsigner` menyatakan `jar verified` untuk RC release dan staging; SHA-256 RC release `770aabee…`, staging `3ee6279d…` (21 Nov 2026). Commit signing `9c26788` sudah di-push. | **Selesai untuk repository/build lokal.** Backup terenkripsi upload key wajib dibuat oleh pemilik; aktifkan Play App Signing saat upload ke Play Console. Referensi: [Sign your app](https://developer.android.com/studio/publish/app-signing). |
| R3  | P0        | ✅ **5 instrumentation test lulus di API 27 dan API 36.**         | Job `instrumentation` menjalankan `connectedDebugAndroidTest` pada emulator API 27 dan API 36; kelima test (`AddExpenseFlowTest` 3 + `MoneyLifeDatabaseMigrationTest` 2) **hijau** pada CI run [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192). Kelima test juga lulus pada perangkat fisik TECNO KJ5n saat R7. | **Selesai.** Bukti CI tersimpan sebagai artifact `moneylife-instrumentation-api-27/36`; bukti perangkat fisik tercatat di `docs/R7_PHYSICAL_SMOKE_TEST.md`. |
| R4  | P0        | ✅ **Release verification terbaru tersedia.**                      | Pada 21 Nov 2026 seluruh gate dijalankan dari working tree: 60 unit test, ktlint, lint debug/release, androidTest APK, R8, signing, `bundleRelease`, dan `bundleStaging` lulus. Commit kode RC `e46cc7a`. | **Selesai.** Perintah tervalidasi: `testDebugUnitTest`, `ktlintCheck`, `lintDebug`, `lintRelease`, `assembleDebugAndroidTest`, `bundleRelease`, dan `bundleStaging`. |
| R5  | P0        | ✅ **Privacy policy publik; dokumen sudah version-neutral.**       | Halaman statis `moneylife_app_android/docs/privacy-policy/index.html` dideploy GitHub Pages; artifact hanya memuat folder tersebut. URL `https://algokelvin-373.github.io/MoneyApp/` terverifikasi **HTTP 200 tanpa login** pada 16 Nov 2026. Commit `a13bba4` menyinkronkan `PRIVACY_POLICY.md`, halaman publik, string in-app, dan `docs/DATA_SAFETY.md`; `docs/DATA_SAFETY_V1.0.0.md` kini stub. Halaman sumber terbaru belum terdeploy dari `staging` karena environment protection. | **Publikasi URL selesai.** Sisa aksi pemilik akun: tempel URL di Play Console → **App content → Privacy policy**, lalu submit **Data safety** memakai `docs/DATA_SAFETY.md`. Deploy halaman terbaru: izinkan `staging` di environment GitHub Pages atau merge ke `master`. Referensi: [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469). |
| R6  | P1        | ✅ **CI memverifikasi release build dan instrumentation test.**     | Workflow `.github/workflows/android.yml` menjalankan unit test, ktlint, `lintDebug`, `lintRelease`, `assembleDebugAndroidTest`, `bundleRelease`, dan `bundleStaging` (R8 + `shrinkResources`), lalu mengunggah AAB + SHA-256 serta laporan. Job `instrumentation` menjalankan `connectedDebugAndroidTest` pada emulator **API 27** dan **API 36**. CI run [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192) hijau pada 21 Nov 2026. | **Selesai.** Workflow gagal jika unit test, ktlint, lint release, R8/AAB, `bundleStaging`, atau salah satu dari 5 instrumentation test gagal. Tanpa secrets, AAB tetap dibangun unsigned untuk memverifikasi R8; dengan secrets, AAB ditandatangani dan diverifikasi. |
| R7  | P1        | ✅ **Physical smoke test release lulus.**                           | APK release signed `1.0.0` diuji pada TECNO KJ5n / Android 13 (API 33) pada 23 Nov 2026. Seluruh skenario lulus: clean install, tambah/hapus transaksi, tanggal lampau, rotasi/process recreation, restart, rollover nyata lintas hari/bulan, tepat Rp100.000 dan >Rp100.000, migrasi Room v1→v2, serta uninstall/reinstall. Lima instrumentation test juga lulus di perangkat fisik (`5/5`, 0 gagal). | **Selesai.** Bukti dan langkah uji tercatat di `docs/R7_PHYSICAL_SMOKE_TEST.md`; report instrumentation lokal berada di `app/build/reports/androidTests/connected/debug/`. |
| R8  | P1        | 🟡 **Checklist draft tersedia; eksekusi Play Console belum.**      | Draft checklist ada di `docs/RELEASE_CHECKLIST_v1.0.0.md`. Privacy URL, Data Safety, content rating, target audience, ads, app access, store listing, testers, dan rollout belum disubmit. | Lengkapi seluruh bagian App content dan store listing sebelum closed/production release. Referensi: [Prepare your app for review](https://support.google.com/googleplay/android-developer/answer/9859455). |
| R9  | P1        | ⏳ **Belum diputuskan: disclosure atau ekspor/impor.**             | `allowBackup=false` melindungi data dari backup otomatis, tetapi user belum punya jalur pemulihan data keuangan. | Untuk v1.0.0 minimal tampilkan disclosure yang jelas; idealnya sediakan ekspor CSV/JSON dan impor/restore yang tervalidasi sebelum publikasi luas. |
| R10 | P1        | ⏳ **Uji aksesibilitas perangkat belum dilakukan.**                 | Beberapa dekorasi sudah diperbaiki lewat lint, tetapi belum ada uji TalkBack, font besar, contrast, dan touch target di perangkat. | Jalankan smoke test accessibility pada font scale 1.0× dan 2.0×, TalkBack, serta mode gelap bila didukung; perbaiki clipping, fokus, label, contrast, dan target sentuh. |
| R11 | P1        | 🟡 **RC 1.0.0 disiapkan; tag final belum.**                        | 21 Nov 2026: signed AAB release/staging, checksum, changelog, dan checklist `docs/RELEASE_CHECKLIST_v1.0.0.md` tersedia; 60 unit test dan CI [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192) hijau. R7 physical smoke test lulus 23 Nov 2026. Tag `v1.0.0` belum dibuat. | Selesaikan smoke APK release emulator API 36, R8/R10, dan keputusan R9; freeze commit, rebuild AAB final, perbarui checksum/changelog, lalu tag `v1.0.0` setelah seluruh release gate hijau. |

### Definition of Done — snapshot historis 23 Nov 2026 (bukan checklist final)

- [x] R1, R2, R3, dan R4 selesai serta sudah di-push.
- [x] R3: 5 instrumentation test lulus pada API 27 dan API 36 (CI [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192)).
- [x] R5: privacy policy tersedia melalui URL HTTPS publik (GitHub Pages) dan URL aplikasi sudah diperbarui.
- [ ] R5: privacy URL dan form Data Safety sudah disubmit di Play Console oleh pemilik akun.
- [x] Unit test (60), ktlint, `lintDebug`, `lintRelease`, instrumentation test API 27/API 36, `bundleRelease`, dan `bundleStaging` hijau (CI [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192)).
- [x] Signed AAB RC release/staging dapat diverifikasi (`jarsigner`) dan checksum dicatat di `docs/RELEASE_CHECKLIST_v1.0.0.md`.
- [ ] Upload key terenkripsi tersimpan aman di luar Git oleh pemilik.
- [x] R7: smoke test build release lulus pada perangkat fisik TECNO KJ5n / Android 13 (API 33).
- [ ] Smoke test build release pada emulator API 36 (instrumentation debug API 36 sudah lulus di R3).
- [x] Privacy policy, Data Safety source, dan draft checklist store listing disiapkan.
- [ ] App content, content rating, Data Safety, dan store listing disubmit di Play Console.
- [ ] Tidak ada bug P0/P1 terbuka; known issues P2 terdokumentasi.
- [x] Changelog dan checksum RC dicatat (`CHANGELOG.md`, `docs/RELEASE_CHECKLIST_v1.0.0.md`).
- [ ] Commit release dibekukan dan tag `v1.0.0` dibuat setelah smoke APK release API 36, R8/R10, dan keputusan R9.

### R11 — Detail release candidate (21 Nov 2026)

- **Release AAB**: `app-release.aab`, 2.752.195 byte, SHA-256
  `770aabeee3ce4546bbdaab5dd773546a2a56bd417222454dc18bea8b220be3b3`.
- **Staging AAB**: `app-staging.aab`, 2.752.225 byte, SHA-256
  `3ee6279df9cf112f7893134bca57e81c52bfd3c518f3eaf2f9440a79c3056243`.
- **Verifikasi**: `jarsigner` menyatakan `jar verified` untuk kedua AAB;
  peringatan self-signed/tanpa timestamp berasal dari upload key lokal.
- **Build**: `testDebugUnitTest` (60 test), `ktlintCheck`, `lintDebug`,
  `lintRelease`, `assembleDebugAndroidTest`, `bundleRelease`, dan
  `bundleStaging` lulus pada 21 Nov 2026.
- **CI acuan**: [`44505218192`](https://github.com/algokelvin-373/MoneyApp/actions/runs/44505218192)
  hijau untuk `verify`, `Instrumentation API 27`, dan `Instrumentation API 36`.
- **Dokumen**: `CHANGELOG.md` dan `docs/RELEASE_CHECKLIST_v1.0.0.md`.
- **Belum**: tag `v1.0.0`, karena smoke APK release API 36, R8/R10, dan keputusan R9 masih terbuka. Checksum final wajib
  dihitung ulang dari commit yang di-freeze dan AAB final.

---

## P0 — Kerusakan data (blocker rilis)

| #   | Temuan                                                                                                                    | Dampak                                                                                                                                           | Lokasi                                                         | Fix                                                                                                                                                                                                                                              | Status       |
| --- | ------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------ |
| 1   | **Rollover tabungan kehilangan hari yang terlewat.** Hanya 1 baris `daily_savings` ditulis, untuk `lastActiveDate` saja.  | App tidak dibuka 3 hari (lastActive=20, today=23) → tanggal 21 & 22 hilang, saldo kurang Rp 200.000 (2 × Rp 100.000/hari). Kerugian tanpa error. | `RolloverDailySavingsUseCase.kt:18-23`                         | Loop **`lastActiveDate` s/d `today - 1 hari`** (hanya hari yang sudah lewat; `today` belum final): hitung `limit - spent` per hari, tulis semua dalam satu transaksi. Tetapkan aturan eksplisit untuk hari tanpa data (tabung penuh Rp 100.000). | ✅ `c259660` |
| 2   | **Form "Catat Pengeluaran" terbuka dengan data dummy.** `amountInput = "45000"`, `note = "Makan siang Rendang & Es Teh"`. | Install baru → form terisi transaksi fiktif; user bisa saja menekan Simpan tanpa sadar dan menyimpan transaksi palsu.                            | `AddExpenseUiState.kt:8-9`                                     | Defaultkan `amountInput = ""`, `note = ""`.                                                                                                                                                                                                      | ✅ `db4c2db` |
| 3   | **Simpan expense + update tabungan tidak atomik.** Dua DAO berbeda ditulis berurutan (expense → `daily_savings`).         | Crash/kill di antara keduanya → expense tersimpan, saldo tabungan basi (tidak sama dengan `limit - spent`).                                      | `AddExpenseUseCase.kt:36-39` · `DeleteExpenseUseCase.kt:17-20` | Bungkus dalam satu `RoomDatabase.withTransaction { }` (`room-ktx` sudah jadi dependency) atau buat method DAO `@Transaction`.                                                                                                                    | ✅ `136c75b` |

---

## P1 — Logika inti & konsistensi

| #   | Temuan                                                                                                                                                                     | Dampak                                                                                                                                                              | Lokasi                                                                                                             | Fix                                                                                                             |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------- |
| 4   | **Batas harian punya 3 sumber kebenaran.** `100_000` (domain), `"dari Rp 100.000"` (strings), `"Limit: 100k"` (layout).                                                    | Ubah satu → dua tampilan lain jadi bohong; format tidak konsisten di layar yang sama ("Rp 100.000" vs "100k").                                                      | `DailyBudget.DEFAULT_DAILY_LIMIT` · `strings.xml:limit_placeholder` · `activity_main.xml:228`                      | Satu konstanta tunggal; string pakai placeholder `%1$s`; hapus `limit_placeholder`.                             |
| 5   | **Pagu kategori hanya literal di ViewModel** (`"50k"`/`"30k"`/`"20k"`). Tidak ada konsep pagu kategori di domain, tidak tersimpan, tidak bisa diubah user.                 | Rasio kategori dibandingkan terhadap angka mati. Tombol **"Atur Limit"** di header "KATEGORI POPULER" adalah `TextView` tanpa id → **UI mati** (tidak ada handler). | `HomeViewModel.kt:118-120` · `HomeUiState.kt:30-32` · `activity_main.xml` header kategori                          | Pindahkan pagu ke domain (`CategoryBudget`) + config tersimpan; atau hapus UI "Atur Limit" sampai fiturnya ada. |
| 6   | **Header kartu utama statis "● PENGELUARAN TANGGAL INI"** — `TextView` itu tidak punya id, jadi tidak bisa di-update.                                                      | User memilih tanggal lampau, data berubah, tapi header masih bilang "TANGGAL INI".                                                                                  | `activity_main.xml:139`                                                                                            | Beri id + set dinamis dari tanggal terpilih.                                                                    |
| 7   | **UI menjanjikan dompet yang tidak ada.** "SUMBER DANA / DOMPET ● Tunai" + "Tersimpan otomatis dan tersinkron ke dompet Tunai", tapi tidak ada tabel/fitur dompet di kode. | UI menipu user; sumber dana tidak pernah benar-benar dicatat.                                                                                                       | `activity_add_expense.xml:436,537`                                                                                 | Implementasikan dompet (tabel + model) atau hapus blok & teksnya.                                               |
| 8   | **"Saldo Tabungan" ikut berubah saat navigasi tanggal.** Nilainya `observeBalance(monthKeyOf(tanggalTerpilih))`.                                                           | Pilih tanggal bulan lalu → kartu menampilkan saldo bulan itu tanpa penjelasan; terlihat seperti saldo yang hilang.                                                  | `HomeViewModel.kt:43`                                                                                              | Label eksplisit ("Saldo Tabungan · Okt 2026") atau pisahkan saldo berjalan vs saldo bulanan.                    |
| 9   | **`refresh()` memicu pengecekan DB 3× per alur tambah pengeluaran**: `init` + `MainActivity.onResume()` + callback `addExpenseLauncher`.                                   | Rollover/check dijalankan berulang; bergantung pada `lastTodayKey` yang bisa race (lihat #14).                                                                      | `HomeViewModel.kt:57-59` + `MainActivity.kt:33-35,48-50`                                                           | Hapus `init { refresh() }`, andalkan `onResume` saja.                                                           |
| 10  | **Perbandingan tanggal via `String`** (`lastActiveDate >= todayKey`, `key <= todayKey()`, `dateKey < todayKey()`).                                                         | Kebetulan benar untuk `yyyy-MM-dd`, tapi rapuh & implisit — tidak ada type safety.                                                                                  | `Rollover:18` · `HomeViewModel:72` · `AddExpenseViewModel:35` · `AddExpenseUseCase:37` · `DeleteExpenseUseCase:18` | Bandingkan `LocalDate`; konversi di satu tempat (`DateUtils`).                                                  |

---

## P2 — Kualitas kode

| #   | Temuan                                                                                                                                                                                        | Lokasi                                                                                                                                                                                                                                                                           | Fix                                                                                                                                                  |
| --- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| 11  | **String Indonesia ter-hardcode di Kotlin** (tidak lokalizable, tidak bisa diuji).                                                                                                            | `HomeViewModel.kt:103-120` (`"Batas harian: "`, `"Sisa "`, `"% Terpakai"`, `"Sangat Aman"`, `"Perlu Dijaga"`, `"Melebihi Limit"`, `"lebih dari batas harian"`) · `HomeUiState.kt:26-32` (`"Rp 0"`, `"Rp 0/50k"`, …) · `AddExpenseViewModel.kt:53,72` · `AddExpenseUseCase.kt:24` | Pindahkan ke `strings.xml` + `stringResource()` / `getString()` di layer UI.                                                                         |
| 12  | **`strings.xml` jadi file mati: 7 dari 25 string tak pernah dipakai** (`today_spending`, `today_history`, `zero_rupiah`, `limit_placeholder`, `empty_emoji`, `empty_message`, `add_expense`). | `res/values/strings.xml`                                                                                                                                                                                                                                                         | Pindahkan 49 literal `android:text` dari layout ke `strings.xml`, lalu hapus string yang memang tidak dipakai.                                       |
| 13  | **`HomeUiState` menyimpan string siap-tampil, bukan data.** `spentText`, `conditionText`, `makanText`, `usageText` sudah diformat di ViewModel.                                               | `HomeUiState.kt`                                                                                                                                                                                                                                                                 | State pegang nilai mentah (`spent: Long`, `condition: BudgetStatus`, `spentByCategory: Map<ExpenseCategory, Long>`); formatting di layer presentasi. |
| 14  | **`lastTodayKey` bisa race.** `var` biasa dibaca & ditulis di dalam `viewModelScope.launch` tanpa thread-safety; `refresh()` dipanggil dari init/onResume/result callback.                    | `HomeViewModel.kt:36,62-68`                                                                                                                                                                                                                                                      | ✅ `91b2e32` — critical section dibungkus `Mutex`.                                                                                                   |
| 15  | **Pesan error mentah exception ditampilkan ke user** (`throwable.message`), bisa jadi "SQLiteConstraintException: …".                                                                         | `AddExpenseViewModel.kt:72`                                                                                                                                                                                                                                                      | ✅ `b669983` — sudah selesai di gelombang 4: pesan generik `@StringRes`.                                                                             |
| 16  | **`textAverage` menampilkan saldo tabungan** — id layout bilang "average", isinya saldo; label di bawahnya "Saldo Tabungan".                                                                  | `MainActivity.kt:103` · `activity_main.xml:270`                                                                                                                                                                                                                                  | ✅ `aee4b07` — rename id → `textSavings`.                                                                                                            |
| 17  | **Format tanggal beda dengan mockup**: `"EEEE, d MMMM yyyy"` → "Jumat, 9 Oktober 2026"; mockup & README tulis "Jumat, 9 Okt 2026".                                                            | `DateUtils.kt:18`                                                                                                                                                                                                                                                                | ✅ `b6e9dda` — pakai `MMM`.                                                                                                                          |
| 18  | **`reset()` juga mereset kategori ke MAKAN.**                                                                                                                                                 | `AddExpenseViewModel.reset()`                                                                                                                                                                                                                                                    | ✅ `3e76d60` — `copy` hanya mengosongkan nominal/catatan.                                                                                            |
| 19  | **State form hilang saat proses mati.** `if (savedInstanceState == null)` → `EXTRA_DATE_KEY` tidak dipakai lagi setelah restore, jadi tanggal kembali ke hari ini.                            | `AddExpenseActivity.kt:35-37`                                                                                                                                                                                                                                                    | ✅ `f15f202` — kategori, nominal, catatan, tanggal disimpan di `SavedStateHandle`.                                                                   |

---

## P3 — Testing

| #   | Temuan                                                                                                          | Risiko                                                                                                                                | Fix                                                                                                                                                                             |
| --- | --------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 20  | **0 test ViewModel** — 20 test di layer `domain` + 1 test state form, tidak ada yang menyentuh ViewModel.       | Bagian paling rawan (navigasi tanggal, guard masa depan, `refresh()`) justru tanpa pelindung.                                         | ✅ `38eff73`: `HomeViewModelTest` (navigasi tanggal, ganti status budget, refresh), `AddExpenseViewModelTest` (validasi nominal, quick amount, reset, error).                   |
| 21  | **Kasus "hari terlewat" tidak ada test.** `RolloverDailySavingsUseCaseTest` hanya cover selisih 1 hari (11→12). | Bug #1 lolos ke produksi.                                                                                                             | ✅ **Selesai** bersama #1 (`c259660`): test lompatan 3+ hari, gap panjang, hari tanpa data, hari over limit, hari berjalan belum final.                                         |
| 22  | **Tidak ada `androidTest`** — folder `app/src/androidTest` tidak ada.                                           | Alur `MainActivity` → `AddExpenseActivity` (kirim `EXTRA_DATE_KEY`, balik `RESULT_OK`) tak teruji; `resultCode` tak pernah diperiksa. | ✅ `4436b4a`: `AddExpenseFlowTest` — FAB → form → simpan → Home ikut berubah; `EXTRA_DATE_KEY` dipakai form. Setelah #9 data kembali lewat DB + `onResume`, bukan `resultCode`. |
| 23  | **Migrasi Room v1→v2 tanpa test.** `MIGRATION_1_2` membuat tabel `daily_savings` + `app_state`.                 | User yang sudah punya DB v1 tidak terlindungi; migrasi gagal = data hilang.                                                           | ✅ `f427e16`: `MoneyLifeDatabaseMigrationTest` (`MigrationTestHelper`, butuh `room-testing` + `exportSchema = true`).                                                           |
| 24  | **`exportSchema = false`** — skema tidak pernah diekspor.                                                       | Riwayat skema hilang, tidak bisa divalidasi antar versi.                                                                              | ✅ `0f7f20f`: `exportSchema = true` + `room.schemaLocation` → `app/schemas/.../{1,2}.json`.                                                                                     |

---

## P4 — Build & konfigurasi

| #   | Temuan                                                                                                                                                                                   | Fix                                                                                                                      |
| --- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| 25  | **Release tanpa R8**: `minifyEnabled false`, `proguard-rules.pro` masih template (~11 baris).                                                                                            | ✅ `74062b4` — `minifyEnabled true` + `shrinkResources true` + aturan keep Room.                                         |
| 26  | **Dependency sia-sia**: `androidx.fragment.ktx` & `androidx.lifecycle.livedata.ktx` di `app/build.gradle`, **nol import** di seluruh `app/src/main` (app ini pure Activity + StateFlow). | ✅ `3673c26` — hapus dependency + entri `libs.versions.toml`.                                                            |
| 27  | **Tidak ada CI** — repo tidak punya `.github/`.                                                                                                                                          | ✅ `3f98498` — workflow minimal: `./gradlew :app:testDebugUnitTest` + `:app:ktlintCheck` + `:app:lintDebug` per push/PR. |
| 28  | **Tidak ada lint / ktlint / detekt** — tidak ada blok `lint {}`; `kotlin.code.style=official` hanya anjuran.                                                                             | ✅ `910668e` — `lint { abortOnError = true }` + ktlint.                                                                  |
| 29  | **Target JDK tertinggal**: `sourceCompatibility`/`targetCompatibility` 1.8 & `jvmTarget '1.8'`, padahal build di JDK 17 + `compileSdk 35`.                                               | ✅ `5a9a0a1` — naikkan ke Java 17 (AGP 8.5 + desugaring).                                                                |
| 30  | **`versionName "1.0"`**, `versionCode 1` belum ada skema.                                                                                                                                | ✅ `d3e5766` — semver `1.0.0` + `versionCode = major*10000 + minor*100 + patch` (`10000`).                               |
| 31  | **`android.suppressUnsupportedCompileSdk=35`** — menekan warning AGP 8.5 alih-alih menaikkan AGP.                                                                                        | ✅ `5508510` — AGP 8.6.1 (Gradle 8.7) + baris suppress dihapus.                                                          |

---

## P5 — Kebersihan repo

| #   | Temuan                                                                                                                                                                                        | Fix                                                                          |
| --- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------- |
| 32  | **Aset PNG duplikat ±1,18 MB** — `moneylife_app_android/ui/*.png` identik byte dengan `ui/moneylife/*.png` (md5 cocok: `Halaman_Utama.png` 651.271 B, `Halaman_Add_Transaksi.png` 533.548 B). | ✅ `5adcd0f` — hapus duplikat dari modul; aset tetap di root `ui/moneylife`. |
| 33  | **Folder `%GRADLE_USER_HOME%/` di working tree** — hasil ekspansi env var yang gagal; kosong. Tidak ter-track git (folder kosong), tapi tetap perlu dihapus & di-ignore.                      | ✅ `6a7a7e0` — folder dihapus + pola `%GRADLE_USER_HOME%/` di `.gitignore`.  |
| 34  | **Root `README.md` belum menyebut `moneylife_app_android`** — repo hanya mendokumentasikan `money_app_android`.                                                                               | ✅ `aac8e23` — daftar modul + perintah build/test/lint di root README.       |

---

## P6 — Privasi & aksesibilitas

| #   | Temuan                                                                                                                                                               | Fix                                                                            |
| --- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------ |
| 35  | **Backup data keuangan aktif tanpa filter**: `android:allowBackup="true"`, dan tidak ada `dataExtractionRules`/`fullBackupContent`.                                  | ✅ `e6774b3` — `allowBackup="false"`.                                          |
| 36  | **`contentDescription` hardcoded**: `"Kembali"` dan `"Atur ulang"` literal di layout.                                                                                | ✅ `1f29b71` — pindah ke `@string/navigate_back` & `@string/reset_form`.       |
| 37  | **Elemen dekoratif terbaca TalkBack**: emoji kategori `textEmoji` (44dp, tanpa `contentDescription`), ikon `"≡"`, `"‹"`, `"›"`, `"●"`, `"M"/"T"/"J"`, avatar `"AK"`. | ✅ `bd8505d` — `importantForAccessibility="no"` untuk elemen purely dekoratif. |
| 38  | **Warna hardcoded di layout**: `#B8D5D0` (header "Pengatur Budget Pintar") di luar `colors.xml`.                                                                     | ✅ `bd46bf0` — pindah ke `@color/headerTagline`.                               |

---

## Urutan pengerjaan yang disarankan

| Gelombang | Isi                                                              | Estimasi   | Status                         |
| --------- | ---------------------------------------------------------------- | ---------- | ------------------------------ |
| 1         | #1, #2, #3 (kerusakan data)                                      | 0,5–1 hari | ✅ Selesai (`035d663`)         |
| 2         | #4, #5, #6, #7, #8, #9, #10 (logika & konsistensi)               | 1–2 hari   | ✅ Selesai                     |
| 3         | #20, #21, #22, #23, #24 (test ViewModel + androidTest + migrasi) | 2–3 hari   | ✅ Selesai                     |
| 4         | #11, #12, #13 (string + state)                                   | 1–2 hari   | ✅ Selesai                     |
| 5         | #25, #26, #27, #28, #29 (R8, dependency, CI, lint, JDK)          | 1–2 hari   | ✅ Selesai                     |
| 6         | #14–#19, #30–#38 (P2 detail, P4–P6 hygiene)                      | 1–2 hari   | ✅ Selesai (`fix/gelombang-6`) |

## Yang sudah baik — pertahankan

| Area                        | Bukti                                                                                                                                                              |
| --------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Arsitektur berlapis         | `presentation → domain ← data`; domain tanpa Android/Room, mudah diuji                                                                                             |
| DI manual                   | `AppContainer` satu tempat, tanpa framework berat                                                                                                                  |
| Room + KSP                  | KSP menggantikan kapt, aman di JDK 17; index `dateKey` pada `expenses`                                                                                             |
| Test domain                 | 60 test hijau: rollover multi-hari, atomisitas expense+savings, batas harian 50k/100k, snapshot per tanggal, over-limit, tepat batas, nol pengeluaran, reset bulan, ViewModel Home/AddExpense, formatter rupiah |
| Atomisitas data             | `TransactionRunner` (Room `withTransaction`) — expense + `daily_savings` + `lastActiveDate` selalu konsisten                                                       |
| Riwayat skema Room          | `app/schemas/.../MoneyLifeDatabase/{1,2}.json` + `MoneyLifeDatabaseMigrationTest` — migrasi divalidasi terhadap skema asli                                         |
| `stateIn` + `flatMapLatest` | Alur data reaktif bersih, tanpa `LiveData`                                                                                                                         |
| Manifest Activity           | `exported` & `parentActivityName` sudah benar; `local.properties`/`.gradle` sudah di-ignore                                                                        |

> Catatan historis: hasil build pada audit lama tidak menjamin build terbaru lulus. Gunakan CI pada commit terbaru dan release checklist untuk keputusan rilis.
