# MoneyAsset — MA-001 (0.1.0)

Aplikasi Android terpisah untuk memantau aset pribadi dan tabungan. Dikembangkan
dari branch `develop` tanpa mengubah MoneyLife maupun backend.

## Scope MA-001

- Dashboard: total nominal aset dan daftar saldo.
- Catat aset berdasarkan kategori: bank, tunai, e-wallet, deposito, emas,
  investasi, dan lainnya.
- Saldo awal, penambahan, pengurangan, transfer antar aset.
- Riwayat 20 aktivitas terbaru dan penyimpanan lokal Room. Satu transfer
  dicatat sebagai satu entri dan tidak mengubah total aset.
- Tidak ada koneksi perbankan, API, akun pengguna, data contoh, atau izin internet.

Semua nominal dicatat manual dalam rupiah bulat (Long), bukan harga pasar
real-time. Jumlah uang tidak boleh negatif; saldo awal boleh nol. Akumulasi
total dibatasi Rp9.000.000.000.000.000 agar operasi aman dari overflow.
Saldo dan riwayat diperbarui atomik dalam transaksi Room. Data disimpan
di database terpisah `moneyasset.db`. Android auto backup dinonaktifkan;
**hapus aplikasi atau clear data akan menghapus data**.

MA-001 adalah prototipe pengembangan, bukan kandidat rilis produksi.
Belum tersedia edit/hapus aset, koreksi transaksi, target tabungan, grafik
perkembangan, histori lengkap, serta backup/restore. Sebelum distribusi
produksi, siapkan mekanisme ekspor skema Room serta migrasi non-destruktif.

## Build & test

JDK 17, Android SDK 36, Gradle 8.11.1, Android Native Kotlin/XML, Room.
Package: `com.kelvinht.moneyasset`. Min SDK 27. Tidak menggunakan data MoneyLife.

```sh
cd moneyasset_app_android
./gradlew :app:ktlintFormat
./gradlew :app:ktlintCheck :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest
./gradlew :app:connectedDebugAndroidTest
```

Windows: gunakan `gradlew.bat`. Instal APK debug dari `app/build/outputs/apk/debug`.

## Test perangkat (manual)

1. Instal MoneyAsset bersamaan dengan MoneyLife; pastikan keduanya dapat dibuka.
2. Tambahkan Bank Rp100.000 dan Tunai Rp20.000. Total Rp120.000.
3. Tambahkan saldo bank Rp30.000. Total Rp150.000.
4. Kurangi Tunai Rp5.000. Total Rp145.000.
5. Transfer Rp25.000 dari Bank ke Tunai: Bank Rp105.000, Tunai Rp40.000,
   total tetap Rp145.000, satu aktivitas transfer.
6. Coba transfer/kurangi melebihi saldo, nominal negatif, kosong (selain saldo
   awal), dan nol (selain saldo awal); data harus tetap sama.
7. Tutup paksa dan buka lagi; saldo serta riwayat tetap sama.
8. Coba ukuran font 100%–200%, orientasi portrait/landscape dan perangkat kecil.

## Roadmap usulan

- MA-001: fondasi aset dan integritas saldo.
- MA-002: edit/arsip aset, koreksi transaksi, histori lengkap.
- MA-003: target tabungan dan progres.
- MA-004: tren nilai aset dan ringkasan kategori.
- MA-005: backup/restore, privasi dan pengujian regresi.
- MA-006: UAT dan persiapan rilis.
