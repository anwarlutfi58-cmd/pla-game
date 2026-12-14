# DAFTAR PERIKSA KEAMANAN RILIS — PLA GAME

Syarat wajib sebelum rilis PLA Game diterbitkan ke PLA Store / GitHub
Releases. Daftar ini mengikuti garis besar OWASP MASVS (penyimpanan,
komunikasi, platform, kode, ketahanan) yang disesuaikan untuk aplikasi
permainan luring. Bila satu butir gagal, rilis ditahan sampai beres atau
pengecualiannya dicatat tertulis di berkas ini dengan alasannya.

Ditetapkan 14 Desember 2026 (upgrade keamanan aplikasi PLA atas perintah
Lutfi Anwar). Pemeriksaan otomatis sebagian dijalankan oleh
`ManifestSecurityTest` pada setiap build CI (`testDebugUnitTest`).

## Butir wajib

1. **Pemindaian pola rahasia bersih.** Seluruh pohon repo dipindai untuk
   pola token GitHub (`ghp_…`, `github_pat_…`), kunci API
   (`AKIA…`, `AIza…`), kunci privat PEM, token Telegram, dan berkas
   kunci (`.p12`, `.jks`, `.keystore`, `sandi.properties`). Hasil wajib
   nol temuan. Kunci tanda tangan hanya hidup di Actions Secrets +
   brankas lokal pemilik, tidak pernah sebagai berkas repo
   (lihat `SIGNING-BERSAMA.md`).
2. **Backup aplikasi mati.** `android:allowBackup="false"` pada manifest.
   PLA Game tidak menyimpan data yang perlu dicadangkan ke awan; progres
   level, skor, dan benih pemasangan (InstallSeed) tinggal di perangkat
   dan tidak ikut berpindah lewat backup. (Keputusan 14 Des 2026,
   menggantikan `allowBackup="true"` tanpa aturan.)
3. **Komponen exported minimal.** Hanya Activity peluncur
   (`com.pla.game.MainActivity`, MAIN/LAUNCHER) yang `exported="true"`.
   Semua Activity permainan `exported="false"`; tidak ada
   Service/Receiver/Provider buatan sendiri. Komponen yang datang dari
   library (mis. penerima dinamis AndroidX) harus berizin tingkat
   signature milik aplikasi sendiri.
4. **Izin minimal.** Satu-satunya izin sistem adalah
   `android.permission.VIBRATE`. Izin tambahan dari library hanya boleh
   izin signature milik aplikasi sendiri
   (`com.pla.game.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` dari
   AndroidX). Izin baru apa pun wajib ditinjau dan dicatat di sini.
5. **Lalu lintas jaringan aman.** `android:usesCleartextTraffic="false"`.
   Aplikasi tidak membutuhkan jaringan; tidak ada izin INTERNET.
6. **Tanda tangan kunci tetap.** APK rilis ditandatangani kunci PLA resmi
   yang sama untuk semua aplikasi PLA; sidik jari sertifikat SHA-256
   wajib `3C:F4:FF:F1:73:AF:5E:17:D9:F3:18:F3:B8:71:E0:56:22:7B:A1:CA:BA:54:3F:EF:25:E7:A3:51:E1:13:C2:8F`.
   Workflow CI sudah menggagalkan build bila sidik jari tidak cocok.
7. **Tanpa pustaka native.** APK tidak memuat entri `lib/` sehingga aman
   dipasang di perangkat 32-bit (mis. Realme C30 Android Go) maupun
   64-bit.
8. **Uji lulus sebelum katalog diperbarui.** Seluruh uji unit
   (`testDebugUnitTest`, termasuk `ManifestSecurityTest`) hijau di CI,
   dan entri PLA Game di katalog PLA Store hanya diperbarui sesudah
   rilis GitHub terbit dengan versi, ukuran, dan catatan yang sesuai.
9. **Workflow CI dikeraskan.** Mengikuti dokumentasi resmi GitHub
   "Secure use" untuk Actions: semua action disematkan ke SHA commit
   penuh 40 karakter (bukan tag yang bisa dipindahkan) dengan
   komentar versi di sampingnya; izin bawaan workflow hanya
   `contents: read` dan hanya job publish yang naik ke
   `contents: write` untuk membuat GitHub Release — job build yang
   memegang rahasia kunci tanda tangan tidak punya izin menulis;
   tidak ada trigger `pull_request_target`/`workflow_run` dan tidak
   ada checkout kode fork/PR; konteks workflow tidak disisipkan
   langsung ke `run:` melainkan dilewatkan lewat `env:`; rahasia
   hanya berasal dari Actions Secrets, tidak pernah teks biasa di
   berkas workflow.

## Catatan pemeriksaan terakhir

- 14 Des 2026 — ronde upgrade keamanan: butir 1–8 diperiksa dan lulus
  (rincian bukti di laporan ronde). Backup dimatikan, cleartext
  dimatikan secara eksplisit, daftar periksa ini dibuat.
- 15 Des 2026 — ronde pengerasan workflow GitHub Actions: butir 9
  ditambahkan dan diterapkan (action disematkan SHA penuh, izin
  minimal per job, tanpa checkout tak tepercaya, konteks lewat
  `env:`). Butir 1–8 tetap lulus; fitur aplikasi tidak berubah.
