# Deklarasi Data Safety — MoneyLife

Dokumen ini adalah sumber jawaban untuk form **Data safety** di Play Console.
Audit dokumentasi: 2 Desember 2026 (baseline `7fc79ac`). Verifikasi ulang
terhadap manifest gabungan release, dependency/SDK, dan perilaku aplikasi
sebelum setiap rilis. Dokumen ini bukan bukti formulir telah disubmit.

Dokumen ini berlaku untuk rilis MoneyLife 1.x yang tidak menambah pengumpulan
data. Jika perilaku data berubah, dokumen ini wajib diperbarui sebelum rilis.

## Ringkasan jawaban

- Apakah aplikasi mengumpulkan atau membagikan jenis data pengguna yang wajib
  dideklarasikan? **Tidak.** Data finansial diproses lokal. Snapshot backup CSV
  disimpan di Downloads pada perangkat. Aplikasi tidak mengirimkan data ke
  server atau pengembang. Laporan CSV juga dapat diekspor ke lokasi yang
  dipilih sendiri oleh pengguna melalui pemilih dokumen Android.
- Apakah data dibagikan kepada pihak ketiga? **Tidak.**
- Apakah aplikasi memiliki akun pengguna? **Tidak.**
- Apakah pengguna dapat meminta penghapusan data? **Tidak relevan untuk server**
  karena tidak ada akun/server. Pengguna dapat menghapus transaksi di aplikasi
  atau menghapus data privat aplikasi melalui pengaturan Android/uninstall.
  File CSV di Downloads atau lokasi ekspor lain dapat tetap ada dan harus
  dihapus secara manual oleh pengguna jika tidak lagi diperlukan.
- Apakah data dienkripsi saat transit? **Tidak relevan**, karena aplikasi tidak
  mentransmisikan data melalui jaringan. Lokasi penyimpanan yang dipilih
  pengguna dapat dikelola oleh aplikasi/provider lain di luar MoneyLife.
- Apakah pengguna dapat memilih ikut/tidak ikut pengumpulan data? **Tidak
  relevan**, karena tidak ada pengumpulan data.
- Apakah aplikasi mengikuti Families Policy? **Tidak ditujukan khusus untuk
  anak-anak.** Target audience final tetap harus dipilih secara akurat di Play
  Console.
- Apakah aplikasi berisi iklan? **Tidak.**
- Apakah aplikasi telah memperoleh independent security review? **Tidak.**

## Bukti implementasi

- Manifest sumber tidak mendeklarasikan `android.permission.INTERNET`.
  Izin `WRITE_EXTERNAL_STORAGE` dibatasi API 28 ke bawah untuk backup lokal;
  `POST_NOTIFICATIONS` digunakan pada Android 13+, dan
  `RECEIVE_BOOT_COMPLETED` untuk menjadwalkan ulang notifikasi. Izin penyimpanan
  dan notifikasi diminta saat diperlukan sesuai versi Android.
- Data transaksi disimpan melalui Room di sandbox aplikasi.
- `android:allowBackup="false"`, `fullBackupContent`, dan
  `dataExtractionRules` mengecualikan data aplikasi dari backup cloud dan
  transfer perangkat Android.
- MoneyLife membuat atau memperbarui CSV lokal pada `Downloads/MoneyLife` saat
  layar utama diperbarui jika data tersedia; pengguna juga dapat mengekspor
  dari Pengaturan. CSV berisi teks biasa tanpa enkripsi atau kata sandi dan
  dapat bertahan setelah aplikasi dihapus.
- Restore CSV dipilih pengguna melalui pemilih dokumen Android, dari onboarding
  atau Settings saat tidak ada data pengguna lokal. Backup menyimpan transaksi,
  tabungan dan state budget, bukan preferensi onboarding/reminder.
- Ekspor laporan bulanan terpisah dari backup. Laporan agregat berisi total
  pengeluaran/tabungan, rincian kategori dan pengeluaran harian. Pengguna
  menentukan lokasi file; MoneyLife tidak mengunggah laporan secara otomatis.
- About membuka tautan project dan feedback melalui browser eksternal;
  tidak menyertakan data transaksi otomatis dalam tautan tersebut.
- Dependency langsung pada baseline tidak memuat SDK analytics, ads, crash
  reporting, authentication, atau cloud. Periksa ulang dependency transitif
  dan merged manifest release pada ML-013/ML-014.
- Credential audit ML-003 tercatat di `docs/SECURITY_PRIVACY_AUDIT.md`.
- Privacy policy tersedia di dalam aplikasi, `PRIVACY_POLICY.md`, dan halaman
  publik `docs/privacy-policy/index.html`.

## URL privacy policy (publik)

`https://algokelvin-373.github.io/MoneyApp/`

- Sumber halaman: `moneylife_app_android/docs/privacy-policy/index.html`.
- Deploy: `.github/workflows/pages.yml` (GitHub Pages). Artifact hanya memuat
  folder `docs/privacy-policy`, sehingga dokumen internal dan source code tidak
  ikut dipublikasikan.
- Repo `MoneyApp` bersifat private, jadi URL `raw.githubusercontent.com` tidak
  dapat dipakai (selalu 404 untuk pengguna tanpa login).
- Karena repo private, GitHub Pages harus diaktifkan oleh pemilik repo di
  **Settings → Pages → Source: GitHub Actions** (memerlukan GitHub Pro).
- Status deploy versi terbaru belum diverifikasi pada audit dokumentasi ini.
- Verifikasi wajib: buka URL pada jendela private/incognito **tanpa login**,
  pastikan HTTP 200, sertifikat HTTPS valid, dan isinya sama dengan
  `PRIVACY_POLICY.md` serta kebijakan di dalam aplikasi.
- String aplikasi `privacy_policy_url` harus tetap sama dengan URL di atas.

## Langkah submit di Play Console

1. **App content → Privacy policy**: tempel URL publik di atas, lalu simpan.
2. **App content → Data safety**: jawab formulir memakai ringkasan di dokumen
   ini setelah memeriksa ulang aturan Google Play yang berlaku, merged
   manifest release, dependency transitif, serta konsistensi policy in-app
   dan halaman publik. Tinjau disclosure ekspor laporan yang dipilih pengguna,
   lalu submit jika jawaban sesuai perilaku build final.
3. Simpan tangkapan layar konfirmasi dan tanggal submit sebagai bukti release.
