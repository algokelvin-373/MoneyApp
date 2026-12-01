# Audit Security & Privacy — ML-003

**Tanggal:** 1 Desember 2026
**Scope:** `moneylife_app_android` — source, konfigurasi, dan objek Git yang
terjangkau dari refs lokal saat audit.

## Perlindungan data finansial

- Transaksi, anggaran, saldo tabungan, dan preferensi disimpan di penyimpanan
  privat aplikasi Android.
- Auto Backup dinonaktifkan dan aturan eksplisit mengecualikan seluruh domain
  data aplikasi dari backup cloud serta transfer perangkat.
- Snapshot `MoneyLife_Backup.csv` dibuat atau diperbarui di
  `Downloads/MoneyLife` saat layar utama diperbarui apabila data tersedia.
  Pengguna juga dapat mengekspor dari Pengaturan.
- CSV adalah teks biasa tanpa enkripsi atau kata sandi. File terpisah dari
  penyimpanan privat aplikasi, dapat dibuka oleh aplikasi yang mendapat akses
  ke file di perangkat, dan tidak ikut terhapus saat aplikasi dihapus.
- Aplikasi tidak meminta izin internet; data transaksi tidak dikirim ke server.

## Audit credential

- Tidak ditemukan credential pada berkas yang ter-track maupun pola umum
  credential pada 3.142 objek Git yang terjangkau dari refs lokal saat audit.
- Tidak ada file signing `.jks`, `.keystore`, `signing.properties`, atau
  `local.properties` yang ter-track.
- `signing.properties.example` berisi placeholder; konfigurasi signing nyata
  diarahkan ke file eksternal dan diabaikan Git. CI menerima signing material
  melalui GitHub Actions secrets.
- `.gitignore` juga mengecualikan file `.env`, private-key/certificate bundle
  `.pem`, `.p12`, `.pfx`, dan `.key`.

Pemeriksaan ini adalah audit statis dengan pola credential umum, bukan hasil
scanner entropy-based atau bukti bahwa seluruh credential eksternal telah
dirotasi. Tidak ada nilai credential yang disalin ke laporan ini.

## Tindakan pengguna

- Aktifkan PIN, pola, atau kata sandi layar perangkat.
- Simpan CSV backup dengan aman dan hapus salinannya secara manual saat tidak
  diperlukan; menghapus aplikasi tidak menghapus file di Downloads.
- Jangan masukkan credential rahasia ke catatan transaksi karena catatan dapat
  ikut tersimpan dalam CSV.
