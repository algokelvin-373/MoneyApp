# MoneyLife (Android)

Aplikasi Android Native untuk mencatat pengeluaran harian, mengatur budget, dan
membangun tabungan tanpa akun atau server. Menggunakan Kotlin, XML Views,
ViewBinding, Clean Architecture, MVVM, Repository Pattern, dan Room.
Tidak menggunakan Jetpack Compose.

## Feature Freeze v1.0.0

Scope dan aturan perubahan pasca-freeze mengikuti
[ML-009 — Feature Freeze](docs/FEATURE_FREEZE_v1.0.0.md).
Kebijakan berlaku setelah PR ML-009 merged dengan CI sukses. Bug fix,
pengujian dan dokumentasi tetap boleh dilakukan melalui feature/bugfix branch
dan PR; tidak ada Code Freeze atau penguncian staging.

## Fitur

- **Onboarding:** tiga langkah pengenalan, budget awal opsional, panduan
  tabungan, opsi lewati, dan pemulihan CSV sebelum mengatur budget.
- **Dashboard harian:** lihat nominal pengeluaran, sisa batas, kondisi budget,
  saldo tabungan bulanan, ringkasan kategori, dan peringatan over-limit.
- **Catat transaksi:** tambah, edit, dan hapus dengan konfirmasi. Tanggal
  transaksi baru mengikuti tanggal yang dipilih di Home; tidak dapat diubah
  dari form. Tanggal masa depan tidak dapat dipilih.
- **Kategori:** Makan, Transport, Jajan, Kebutuhan lain, Kebutuhan orang tua,
  Top Up Coins TikTok, Uang Amal, dan Tabungan.
- **Budget harian:** preset Rp 50.000, Rp 100.000 (default), Rp 150.000,
  Rp 200.000, atau custom nominal positif. Batas tanggal lampau terkunci
  sesuai snapshot.
- **Riwayat:** navigasi per hari; halaman pencarian catatan, filter kategori,
  rentang tanggal inklusif (default 30 hari termasuk hari ini), reset filter,
  dan edit/hapus dari hasil pencarian. Hasil terbaru tampil dahulu.
- **Tabungan:** catatan Tabungan tidak mengurangi budget pengeluaran. Sisa
  budget hari lampau dan tabungan manual dijumlahkan saat rollover.
- **Ringkasan bulanan:** total pengeluaran/tabungan, rincian kategori, grafik
  harian, dan ekspor laporan CSV melalui pemilih dokumen Android. Awalnya
  menampilkan bulan sebelumnya; bulan berjalan juga dapat dipilih.
- **Notifikasi:** ringkasan pengeluaran harian lokal, waktu dan status izin
  dapat diatur. Default aktif pukul 00.00 waktu perangkat (ringkasan hari
  sebelumnya); waktu lain merangkum hari tersebut. Jadwal tidak dijamin tepat
  menit karena pembatasan alarm Android.
- **Settings & About:** preset/custom budget, pengaturan notifikasi Android,
  backup/restore CSV, status waktu dan ukuran backup, kebijakan privasi,
  versi aplikasi, tautan project, dan feedback melalui browser eksternal.
- **UI/UX:** touch target yang ditingkatkan, layout adaptif, kontras teks,
  status pilihan dan deskripsi grafik untuk pembaca layar. Uji TalkBack dan
  font 200% pada perangkat masih merupakan gate rilis.

## Struktur Proyek (Clean Architecture)

```
app/src/main/java/com/kelvinht/moneylife/
├── MoneyLifeApplication.kt
├── di/AppContainer.kt              # Manual dependency injection
├── core/                           # Format, tanggal, ekspor laporan CSV
├── domain/
│   ├── model/                      # Expense, DailyBudget, filter, reminder
│   ├── repository/                 # Kontrak repository dan transaksi
│   └── usecase/                    # Expense, history, budget, rollover, summary
├── data/
│   ├── local/                      # Room v2, entity, DAO, migrasi
│   ├── mapper/
│   ├── repository/
│   ├── backup/                     # Snapshot dan restore CSV
│   └── preferences/                # Onboarding dan reminder
├── notification/                   # Alarm lokal dan receiver
└── presentation/
    ├── common/
    ├── home/
    ├── addedit/
    ├── history/
    ├── summary/
    ├── onboarding/
    ├── settings/
    └── privacy/
```

Aliran dependensi: `presentation -> domain <- data`. Domain tidak bergantung
pada Android/Room. Skema Room dan migrasi v1 ke v2 tersedia di `app/schemas/`;
unit test di `app/src/test/` dan instrumentation di `app/src/androidTest/`.

## Logika Budget dan Tabungan

Batas default Rp 100.000. Preset dan custom positif didefinisikan dalam
`DailyBudget`. Batas default tersimpan pada `app_state` (`daily_limit`) dan
snapshot tanggal pada `daily_limit_<tanggal>`. Perubahan berlaku untuk hari ini;
tanggal lampau menggunakan snapshot, atau batas default jika belum tersedia.

- `spent`: jumlah transaksi selain kategori `TABUNGAN`.
- `saved`: jumlah transaksi kategori `TABUNGAN`.
- `remaining = max(limit - spent, 0)`.
- `overSpent = max(spent - limit, 0)`.
- `settledSavings = remaining + saved`.
- `usagePercent`: persentase yang dibatasi 0..100; kondisi over-limit
  ditentukan dari `spent > limit`.

Rollover menyelesaikan semua hari dari tanggal aktif terakhir hingga kemarin,
termasuk hari tanpa pengeluaran; hari berjalan belum diselesaikan otomatis.
Tambah/edit/hapus transaksi tanggal lampau menghitung ulang tabungan tanggal
tersebut. Data bulan sebelumnya tetap tersimpan.

Saldo Tabungan di Home adalah akumulasi sejak awal bulan sampai tanggal yang
dipilih. Tanggal lampau menghitung tabungan yang sudah diselesaikan sampai
tanggal tersebut; tanggal hari ini menghitung tabungan yang sudah
diselesaikan sampai kemarin ditambah tabungan manual hari ini. Sisa budget
hari berjalan belum menjadi tabungan otomatis. Ringkasan bulanan menampilkan
total bulan tersebut (bulan berjalan: total sementara). Pada akhir bulan
total final sama dengan akumulasi pada tanggal terakhir setelah rollover.
Akumulasi bulan baru dimulai dari nol sebelum transaksi tabungan pertama.
Lihat [IMPROVEMENTS.md](IMPROVEMENTS.md) untuk gate validasi ML-001.

## Backup, Restore, dan Ekspor Laporan

- Backup data: `Downloads/MoneyLife/MoneyLife_Backup.csv`. Snapshot otomatis
  dibuat atau diperbarui saat Home diperbarui jika data pengguna tersedia;
  Settings juga menyediakan backup manual dengan konfirmasi penggantian file.
  Snapshot kosong tidak ditulis.
- Pulihkan backup dari onboarding atau Settings melalui pemilih file Android
  saat tidak ada data pengguna lokal. CSV divalidasi (header, tipe record,
  tanggal, nominal, kategori, duplikasi, ringkasan) sebelum penulisan dalam
  transaksi database. Tidak mendukung penggabungan ke database berisi data.
- Backup mencakup transaksi, tabungan harian, dan state budget; preferensi
  onboarding dan reminder tidak termasuk snapshot.
- Ekspor CSV ringkasan bulanan merupakan laporan agregat, bukan format backup
  yang bisa di-restore. Lokasinya dipilih pengguna melalui pemilih dokumen.
- CSV adalah teks biasa tanpa enkripsi tambahan. File di luar sandbox dapat
  bertahan setelah uninstall; simpan dan hapus secara manual jika diperlukan.

## Build

```bash
cd moneylife_app_android
./gradlew :app:assembleDebug
```

Di Windows PowerShell, gunakan `.\gradlew.bat :app:assembleDebug`.

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

### Signed release

Release signing memakai file properti eksternal agar keystore dan password tidak
masuk Git. Salin `signing.properties.example` ke lokasi aman, isi nilai sebenarnya,
lalu set environment variable `MONEYLIFE_SIGNING_PROPERTIES` ke path file tersebut.

```powershell
$env:MONEYLIFE_SIGNING_PROPERTIES = "D:\secure\moneylife-signing.properties"
.\gradlew.bat :app:bundleRelease
```

Signed AAB tersedia di `app/build/outputs/bundle/release/app-release.aab`. Simpan
upload key dan file propertinya di password manager/backup terenkripsi; kehilangan
upload key akan menghambat proses update aplikasi.

### Staging

Build `staging` memakai konfigurasi mirip release (R8 + resource shrinking),
tetapi memakai application ID `com.kelvinht.moneylife.staging` dan label
**MoneyLife Staging**, sehingga bisa dipasang berdampingan dengan versi
production.

```powershell
.\gradlew.bat :app:assembleStaging
.\gradlew.bat :app:bundleStaging
```

Output:

- APK: `app/build/outputs/apk/staging/app-staging.apk`
- AAB: `app/build/outputs/bundle/staging/app-staging.aab`

Jika `MONEYLIFE_SIGNING_PROPERTIES` diisi, staging memakai upload key release.
Jika tidak, build staging memakai debug key agar tetap bisa dipasang untuk QA
lokal; AAB yang akan diunggah ke Play Console tetap harus dibangun dengan
signing release.

Jalankan pemeriksaan yang sama dengan CI dari folder modul (JDK 17, Android SDK
36, Gradle Wrapper 8.11.1):

```bash
./gradlew :app:testDebugUnitTest :app:ktlintCheck \
  :app:lintDebug :app:lintRelease :app:assembleDebugAndroidTest \
  :app:bundleRelease :app:bundleStaging :app:assembleStaging
./gradlew :app:connectedDebugAndroidTest
```

Perintah terakhir membutuhkan emulator/perangkat Android yang tersedia.
Gunakan `.\gradlew.bat` di Windows.

## CI

Workflow `.github/workflows/android.yml` berjalan pada push/PR yang menyentuh
`moneylife_app_android/**` dan bisa dijalankan manual:

- **verify** — unit test, ktlint, `lintDebug`, `lintRelease`,
  `assembleDebugAndroidTest`, `bundleRelease`, `bundleStaging`, dan
  `assembleStaging` (R8 + `shrinkResources`). Artifact meliputi
  `moneylife-release-aab` (dengan checksum SHA-256),
  `moneylife-staging-apk` (berisi `moneylife-staging.apk`), serta
  `moneylife-build-reports`.
- **instrumentation** — emulator API 27 dan API 36 menjalankan
  `connectedDebugAndroidTest` untuk seluruh suite. Artifact laporan tersedia
  sebagai `moneylife-instrumentation-api-27` dan
  `moneylife-instrumentation-api-36`. Kedua job adalah release gate.

Release signing di CI bersifat opsional dan hanya aktif jika repository secrets
berikut diisi. Tidak ada keystore atau password di dalam repo:

| Secret                     | Isi                                      |
| -------------------------- | ---------------------------------------- |
| `MONEYLIFE_KEYSTORE_BASE64`| isi file `.jks` yang di-encode base64    |
| `MONEYLIFE_STORE_PASSWORD` | password keystore                        |
| `MONEYLIFE_KEY_ALIAS`      | alias key                                |
| `MONEYLIFE_KEY_PASSWORD`   | password key                             |

Tanpa secrets, CI tetap membangun AAB unsigned untuk memverifikasi R8. Dengan
secrets, CI juga menjalankan `jarsigner -verify` pada AAB hasil build.

## Privasi

MoneyLife tidak memiliki akun, iklan, analytics, maupun izin internet. Seluruh
data disimpan lokal di perangkat; `android:allowBackup="false"` beserta aturan backup Android mengecualikan
data privat aplikasi dari backup otomatis dan transfer perangkat. CSV yang
sengaja diekspor pengguna tetap dikelola terpisah.

- Kebijakan publik: <https://algokelvin-373.github.io/MoneyApp/>
- Sumber halaman: `docs/privacy-policy/index.html` (dideploy oleh
  `.github/workflows/pages.yml`)
- Dokumen internal: `PRIVACY_POLICY.md` dan `docs/DATA_SAFETY.md`
- Riwayat perubahan: `CHANGELOG.md`
- Checklist rilis: `docs/RELEASE_CHECKLIST_v1.0.0.md`

Halaman publik hanya memuat privacy policy; dokumen internal dan source code
tidak ikut dipublikasikan. Policy menjelaskan bahwa snapshot CSV di
`Downloads/MoneyLife` adalah file teks biasa, sedangkan database dan preferensi
aplikasi dikecualikan dari backup otomatis Android. Lihat juga
`docs/SECURITY_PRIVACY_AUDIT.md`.

## Catatan

- `minSdk 27`, `targetSdk 36`, `compileSdk 36`, Kotlin 1.9.0, Room 2.6.1,
  Material 3 (Material Components 1.12.0), AGP 8.9.1, JDK 17.
- Sumber daya `local.properties` menunjuk ke Android SDK lokal dan tidak
  disertakan ke version control.
