# MoneyLife v1.0.0 — Feature Freeze (ML-009)

| Metadata | Nilai |
| --- | --- |
| Task | ML-009 · P0 · Phase 2 — Feature Freeze |
| Tanggal audit | 3 Desember 2026 |
| Produk | MoneyLife — Daily Expense Tracker |
| Repository / modul | algokelvin-373/MoneyApp / moneylife_app_android |
| Target branch | staging |
| Baseline source | `77a009e214819a760dbb8385a7eb8d723240db19` (merge PR #36) |
| Versi | 1.0.0 / versionCode 10000 |
| Status kebijakan | Berlaku setelah PR ML-009 merged dengan CI push dan PR sukses |

## 1. Tujuan dan keputusan

Scope fitur v1.0.0 dikunci untuk memasuki stabilisasi produk. Feature Freeze
bukan Code Freeze: branch staging tetap dapat menerima PR bug fix, pengujian,
keamanan, dan dokumentasi. Tidak ada perubahan ruleset GitHub, hak merge,
source code aplikasi, skema Room, atau nomor versi pada ML-009.
Dokumen ini bukan persetujuan rilis, bukti UAT, ataupun release candidate final.

## 2. Baseline scope — fitur yang dipertahankan

| ID | Area | Scope v1.0.0 |
| --- | --- | --- |
| F01 | Onboarding | Pengenalan 3 langkah, budget awal opsional, lewati, restore CSV saat data lokal kosong. |
| F02 | Dashboard | Pengeluaran, sisa budget, kondisi over-limit, kategori, saldo tabungan, navigasi tanggal hari ini/lampau. |
| F03 | Transaksi | Tambah, edit, hapus dengan konfirmasi; tanggal mengikuti pilihan Home, bukan tanggal masa depan. |
| F04 | Kategori | Makan, Transport, Jajan, Kebutuhan lain, Kebutuhan orang tua, Top Up Coins TikTok, Uang Amal, Tabungan. |
| F05 | Budget | Rp50.000, Rp100.000 (default), Rp150.000, Rp200.000, custom positif; snapshot hari lampau terkunci. |
| F06 | Tabungan | Manual dan otomatis setelah rollover; akumulasi bulan sampai tanggal terpilih; total akhir bulan tersimpan. |
| F07 | Riwayat | Pencarian catatan case-insensitive, kategori, rentang tanggal inklusif (default 30 hari), reset, terbaru dahulu, edit/hapus. |
| F08 | Monthly Summary | Total pengeluaran/tabungan, rincian kategori, grafik harian, ekspor laporan CSV melalui pemilih dokumen. |
| F09 | Backup & Restore | Snapshot CSV otomatis/manual, konfirmasi overwrite manual, status waktu/ukuran, restore tervalidasi dan atomik saat data lokal kosong. |
| F10 | Notifikasi | Ringkasan lokal; on/off, waktu, status izin, pengaturan Android. Default 00.00; alarm tidak dijamin tepat menit. |
| F11 | Settings & About | Pengaturan budget/notifikasi/data, privacy policy, versi, tautan project dan feedback eksternal. |
| F12 | UI/UX dan privasi | Touch target, kontras, status pilihan dan deskripsi aksesibilitas; offline, tanpa akun/server/ads/analytics; pengecualian backup sistem. |

### Business rule yang tidak boleh berubah tanpa persetujuan scope

- Tabungan manual tidak mengurangi budget pengeluaran. Pada hari berjalan
  tabungan manual masuk langsung; sisa budget baru menjadi tabungan otomatis
  setelah hari selesai. Tabungan settled = max(limit - spent, 0) + tabungan manual.
- Home menampilkan akumulasi sejak awal bulan sampai tanggal yang dilihat.
  Tanggal lampau tidak menghitung hari setelahnya. Hari ini = settled sampai
  kemarin + manual hari ini. Monthly Summary menampilkan total bulan terpilih;
  bulan berjalan sementara, akhir bulan final setelah rollover.
- Rollover menyelesaikan hari terlewat; perubahan transaksi tanggal lampau
  menghitung ulang hari terdampak dengan limit snapshot. Riwayat bulan lama
  tidak hilang saat bulan baru.
- CSV backup berisi transaksi, tabungan harian dan state budget; bukan
  preferensi onboarding/reminder. Restore bukan merge ke database berisi data.
  Ekspor laporan agregat berbeda dari backup. File CSV tidak terenkripsi dan
  dapat bertahan setelah uninstall; aplikasi tidak mengunggahnya otomatis.

## 3. Out of scope v1.0.0

Pemasukan/debet-kredit dan multiple wallet/transfer, custom category atau
budget per kategori yang dapat diedit, saving goals, monthly budget,
recurring expenses, analytics/insight lanjutan, login/sinkronisasi cloud,
backend baru dan integrasi bank/payment gateway. Redesign besar atau migrasi
arsitektur non-esensial juga ditunda. Web demo/PWA pemasaran adalah scope
terpisah, bukan syarat atau bagian APK v1.0.0. Kandidat versi berikutnya bukan
janji tanggal rilis atau persetujuan implementasi.

## 4. Change control setelah freeze

| Boleh | Tidak boleh tanpa persetujuan pemilik produk dan revisi freeze |
| --- | --- |
| Bug fix sesuai scope; crash/ANR, akurasi finansial, integritas data, security/privacy, kompatibilitas, accessibility, performa, test, dokumentasi dan persiapan rilis. | Fitur baru, perubahan business rule, perluasan kategori/produk, perubahan arsitektur atau UI besar di luar perbaikan, perubahan kebijakan branch untuk melewati gate. |

Setiap perubahan: catat masalah, impact dan acceptance criteria; buat branch
baru dari staging terbaru; review scope/diff; formatter, test, lint, build,
instrumentation sesuai kebutuhan; commit/push dan PR ke staging. Semua job
CI wajib pada head terbaru harus sukses pada push dan PR. Jika staging
berubah, integrasikan dan ulang CI; jika CI gagal atau tidak tersedia,
jangan merge. Owner Only Merge tetap aktif. Merge hanya setelah gate terpenuhi.
Catat PR, SHA, bukti test, dan dampak regression. Pengecualian scope wajib
disetujui pemilik produk, didokumentasikan, serta diikuti re-baseline dan
regression. Tidak membuat tag final v1.0.0 pada tahap ini.

## 5. Bukti kesiapan freeze (baseline, bukan hasil ML-009)

| Task | PR merged | Status |
| --- | --- | --- |
| ML-001 | [#26](https://github.com/algokelvin-373/MoneyApp/pull/26), [#36](https://github.com/algokelvin-373/MoneyApp/pull/36) | Implementasi dan perbaikan akumulasi merged; CI sukses. |
| ML-002 | [#28](https://github.com/algokelvin-373/MoneyApp/pull/28) | Merged; validasi backup/restore pada build terbaru wajib. |
| ML-003 | [#29](https://github.com/algokelvin-373/MoneyApp/pull/29), [#30](https://github.com/algokelvin-373/MoneyApp/pull/30) | Merged; privacy publik dan Data Safety final belum diverifikasi. |
| ML-004 | [#31](https://github.com/algokelvin-373/MoneyApp/pull/31) | Merged. |
| ML-005 | [#32](https://github.com/algokelvin-373/MoneyApp/pull/32) | Merged. |
| ML-006 | [#33](https://github.com/algokelvin-373/MoneyApp/pull/33) | Merged. |
| ML-007 | [#34](https://github.com/algokelvin-373/MoneyApp/pull/34) | Merged; UAT accessibility terbuka. |
| ML-008 | [#35](https://github.com/algokelvin-373/MoneyApp/pull/35) | Merged; dokumentasi savings dikoreksi PR #36. |

Baseline [CI staging 46867565291](https://github.com/algokelvin-373/MoneyApp/actions/runs/46867565291):
unit test, ktlint, lint debug/release, build instrumentation APK, release AAB,
staging AAB/APK, instrumentation API 27 dan 36 sukses. Verifikasi signed
release bundle dilewati; bukan bukti signed RC final. CI PR #28 lama gagal
di API 36 karena resolusi plugin KSP, bukan assertion backup; baseline terbaru
hijau. Tidak menghapus catatan historis tersebut.

## 6. Gate berikutnya dan Definition of Done

| Gate | Acceptance criteria |
| --- | --- |
| ML-009 | Scope dan out-of-scope tercatat, baseline valid, aturan perubahan ditetapkan, CI push/PR head terbaru hijau, PR merged; jangan menganggap DONE sebelum merge. |
| ML-010 | Full regression: seluruh fitur F01–F12; prioritas akumulasi, rollover, data CSV, permission, onboarding dan riwayat; unit, lint, build, instrumentation API 27/36 pada commit terbaru. |
| ML-011 | UAT APK fisik: akumulasi tabungan; backup-uninstall-reinstall-restore dan cocokkan transaksi/saldo/budget, file rusak, backup kosong; notifikasi, TalkBack/font 100%/200%, smoke release API 36. |
| ML-012 | Selesaikan bug kritis UAT; ulangi regression terdampak, CI hijau. |
| ML-013 | Signed APK/AAB final, signature, SHA-256 dan upload-key verification. |
| ML-014 | Privacy Policy publik, Data Safety, listing, tester dan track Play Console; produksi memakai ID com.kelvinht.moneylife, QA staging memakai ID terpisah. |
| ML-015 | Review seluruh gate, persetujuan rilis dan tag v1.0.0 pada commit final. |

Keputusan: **GO untuk Feature Freeze, bukan GO untuk release.** Validasi
perangkat fisik, backup/restore dan signing final belum dinyatakan lulus.
Rujuk [release checklist](RELEASE_CHECKLIST_v1.0.0.md),
[IMPROVEMENTS](../IMPROVEMENTS.md) dan [README](../README.md).
