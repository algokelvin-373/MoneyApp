# Changelog

Semua perubahan penting pada MoneyLife Android dicatat di sini. Format mengikuti
[Keep a Changelog](https://keepachangelog.com/id/1.1.0/) dan versi mengikuti
[Semantic Versioning](https://semver.org/lang/id/).

> Status: **1.0.0 belum dirilis**. RC historis 21 November 2026 bukan build
> final setelah penambahan fitur. Bukti RC lama dipertahankan di
> [release checklist](docs/RELEASE_CHECKLIST_v1.0.0.md). Tanggal versi final
> ditetapkan saat tag rilis.

## [Unreleased] — Target 1.0.0

### Added

- Aplikasi pencatatan harian berbasis Room dengan delapan kategori: Makan,
  Transport, Jajan, Kebutuhan lain, Kebutuhan orang tua, Top Up Coins TikTok,
  Uang Amal, dan Tabungan.
- Preset batas Rp 50.000, Rp 100.000, Rp 150.000, Rp 200.000 dan custom
  positif; snapshot batas harian per tanggal.
- Tambah, edit, hapus transaksi; dashboard harian, peringatan over-limit,
  tabungan manual, rollover otomatis dan saldo bulanan.
- Ringkasan bulanan, grafik pengeluaran harian dan ekspor CSV laporan.
- Backup/restore CSV lokal; notifikasi ringkasan pengeluaran harian.
- Settings, About, serta onboarding satu kali dengan budget awal opsional.
- ML-004: onboarding tiga langkah dengan navigasi kembali, lewati,
  pemulihan backup dan pemulihan draft saat rotasi.
- ML-005: preset/custom budget, status izin notifikasi, konfirmasi backup,
  refresh status backup dan penguncian operasi data pada Settings.
- ML-006: pencarian catatan transaksi, filter kategori dan rentang tanggal
  inklusif (default 30 hari), hasil terbaru lebih dahulu, edit/hapus.
- ML-007: touch target, layout adaptif, kontras teks, status pilihan,
  deskripsi tindakan transaksi, dan deskripsi grafik bulanan.
- Privacy policy publik, dokumen Data Safety, dan konfigurasi backup Android.
- Build variant `staging` dengan ID `com.kelvinht.moneylife.staging`,
  label MoneyLife Staging, R8 dan resource shrinking; artifact APK staging
  untuk QA. Room schema export dan pengujian migrasi v1 ke v2.

### Changed

- ML-012A: penyempurnaan Riwayat Transaksi dan Pengaturan berdasarkan
  preview UI, termasuk kontras input, filter compact, kartu riwayat,
  preset budget langsung dan section pengaturan. Alur bisnis tetap sama.
  UAT retest dan REG-RISK-001 tetap terbuka.

- ML-009: baseline scope v1.0.0, daftar fitur yang ditunda, aturan perubahan
  pasca-freeze, dan gate regression/UAT dicatat pada
  [Feature Freeze](docs/FEATURE_FREEZE_v1.0.0.md). Tidak mengubah kode aplikasi.

- Menambahkan aturan eksplisit agar database dan preferensi MoneyLife tidak ikut
  backup cloud maupun transfer perangkat, serta memperluas perlindungan file
  credential lokal.
- Kebijakan privasi di aplikasi, situs publik, dan dokumen internal kini
  menjelaskan snapshot CSV lokal, sifat file CSV tanpa enkripsi, retensi file,
  dan hasil audit credential.
- Status backup di Settings menampilkan waktu dan ukuran file terakhir.
- Pemulihan CSV memeriksa kategori, duplikasi, dan kecocokan ringkasan harian
  sebelum menulis ke database.
- Ringkasan kategori populer ditampilkan sebagai daftar ringkas dengan jarak
  antar-item 2dp.
- Perhitungan tabungan dan rollover memakai batas harian tanggal masing-masing,
  termasuk untuk hari yang terlewat.
- ML-008: sinkronisasi README, CHANGELOG, IMPROVEMENTS, Data Safety dan
  penandaan bukti release candidate historis agar tidak dianggap bukti build
  terbaru.
- Dokumen privasi dan Data Safety tidak lagi terikat pada satu nomor versi
  aplikasi.

### Removed

- Drawable assets with no code or layout references were removed, and adaptive
  launcher icon resources now match the app's minimum supported Android version.
- Field **Tanggal Transaksi** pada halaman Catat Pengeluaran. Tanggal transaksi
  kini mengikuti hari yang dipilih di Home saat tombol Catat Pengeluaran
  ditekan dan tidak dapat diubah lagi dari form.

### Fixed

- ML-012B / REG-RISK-001: restore CSV memvalidasi tabungan settled terhadap
  sisa budget dan transaksi Tabungan manual sebelum database ditulis.
  Nilai tabungan kosong tetap berarti belum settled; format CSV tidak berubah.
  Retest fisik UAT-016 dan round trip backup/restore masih diperlukan.

- ML-001: saldo Home dibatasi hingga tanggal terpilih dalam bulan yang sama;
  tabungan manual hari berjalan ditambahkan tanpa menghitung sisa budget
  yang belum final. Ringkasan bulan berjalan menggunakan cutoff settled yang
  sama. Tambah regression test untuk rollover dan perubahan transaksi.

- Daftar pengeluaran dapat discroll saat isinya melebihi tinggi layar.
- Jarak tombol **Catat Pengeluaran** dari daftar pengeluaran diperbaiki.
- Resource view yang tidak terpakai dihapus.
- Tanggal tersimpan yang jatuh di masa depan (misalnya setelah jam perangkat
  yang sempat dimajukan dikoreksi mundur) tidak lagi membuat form atau
  navigasi tanggal terbuka pada hari yang salah; pilihan tanggal dan rollover
  tabungan otomatis kembali ke hari ini.
- Perubahan tanggal, jam, atau zona waktu perangkat langsung menyegarkan
  tanggal di layar Home tanpa perlu menutup aplikasi.

### Release gates

- CI menjalankan unit test, ktlint, lint debug/release, instrumentation test API
  27/API 36, `assembleDebugAndroidTest`, `bundleRelease`, `bundleStaging`,
  dan `assembleStaging`.
- Bukti signed AAB 21 November dan smoke fisik 23 November adalah historis.
  Full regression, UAT build terbaru, verifikasi signing, Play Console,
  TalkBack/font 200%, dan tag final masih menjadi gate rilis.
