# PLA Game

Aplikasi Android **PLA Game** — platform permainan dengan 12 game pilihan. Satu menu untuk satu permainan: menu utama berupa daftar gaya WhatsApp (satu baris satu game), dan setiap game membuka layarnya sendiri.

## Cara mengunduh APK

Buka repo ini → **Actions** → run **Build APK** paling atas → **Artifacts** → **PLA-Game**.

## 12 Permainan

1. **Ular Tangga** — dimasukkan lengkap dari repo `pla-ular-tangga` (engine, AI, papan, pilih karakter, suara dan ucapan).
2. **Catur** — dimasukkan lengkap dari repo `pla-catur` (engine, AI, papan, toko, pengaturan, audio spasial).
3. **Teka-Teki** — 24 teka-teki Bahasa Indonesia, 4 pilihan jawaban, skor dan penjelasan.
4. **Tic-Tac-Toe** — X dan O melawan komputer.
5. **Tebak Angka** — tebak angka 1–100 dengan petunjuk lebih besar/kecil.
6. **Memori Pasangan** — temukan 6 pasang kartu.
7. **Kuis Pengetahuan** — 15 soal pilihan ganda dengan skor akhir.
8. **Batu Gunting Kertas** — melawan komputer dengan skor.
9. **Tebak Kata** — tebak kata huruf demi huruf dengan 6 nyawa.
10. **Sudoku Mini** — Sudoku 4x4 dengan tombol Periksa.
11. **Reaksi Cepat** — ketuk secepatnya saat sinyal muncul, waktu reaksi dicatat.
12. **Puzzle Geser** — susun ubin angka 1–8.

## Struktur file (satu file = satu tanggung jawab)

Setiap game punya folder/subpackage sendiri. Di dalamnya file terpisah per tanggung jawab:

- `...Activity.kt` — hanya mengatur tampilan layar game itu.
- `...Engine.kt` — hanya logika permainan.
- `...Data.kt` — hanya data (soal/kata/pasangan/sudoku), bisa ditambah tanpa menyentuh logika/tampilan.
- `...Navigation.kt` — hanya tombol Kembali dan Bantuan.
- `...Help.kt` + `...HelpActivity.kt` + layout `..._help_activity.xml` — teks dan layar bantuan sendiri.
- Satu layar = satu file layout XML sendiri di `app/src/main/res/layout/`.

Menambah game baru cukup: tambah folder+file game baru, satu entri di daftar menu `MainActivity`, dan satu baris activity di `AndroidManifest.xml` — tanpa mengedit file game lain.

Ular Tangga dan Catur mempertahankan pemisahan file asli mereka (satu file per kelas: engine, AI, view papan, data, suara, ucapan).

## Ramah TalkBack

Semua tombol dan item menu berlabel jelas Bahasa Indonesia; item daftar menu dibaca sebagai satu pengumuman utuh; setiap game punya teks status yang dibacakan TalkBack.
