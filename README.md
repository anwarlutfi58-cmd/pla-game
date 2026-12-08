# PLA Game

Aplikasi Android **PLA Game** — satu aplikasi berisi 24 permainan seru untuk semua umur. Cocok untuk mengasah otak, melatih ingatan, menguji kecepatan, dan bersantai. Satu menu untuk satu permainan: menu utama berupa daftar gaya WhatsApp (satu baris satu game), dan setiap game membuka layarnya sendiri.

## Cara mengunduh APK

Buka repo ini → **Actions** → run **Build APK** paling atas → **Artifacts** → **PLA-Game**.

## Cara bermain

Setiap permainan punya layar awal sendiri yang mengingat level terakhirmu — tidak perlu mengetik nomor level, cukup tekan **Lanjutkan**. Setiap permainan juga punya tombol **Bantuan** yang menjelaskan cara main, tombol **Suara: Hidup/Mati** untuk mematikan atau menghidupkan suara, dan progres tersimpan otomatis di perangkat. Semua tombol berlabel jelas dan ramah TalkBack.

## 24 Permainan

1. **Ular Tangga** — permainan papan klasik: kocok dadu, naik tangga, hindari ular. Bisa memilih karakter dan melawan komputer.
2. **Catur** — catur lengkap melawan komputer atau satu lawan satu, dengan toko dan pengaturan.
3. **Teka-Teki** — jawab teka-teki Bahasa Indonesia dari berbagai tema (hewan, buah, makanan, kendaraan, dan lainnya), lengkap dengan gambar. Kumpulkan skor setinggi-tingginya.
4. **Mencocokkan Gambar** — buka kartu bergambar, kumpulkan tiga gambar yang sama ke kotak penampung. Tersedia 600 gambar dalam 6 kategori: Buah, Makanan, Hewan, Bunga & Alam, Benda, Kendaraan & Tempat.
5. **Candy** — game match-3 ala Candy Crush: tukar dua permen bersebelahan untuk membuat baris tiga atau lebih permen sewarna. Permen yang cocok hilang, permen baru jatuh dari atas. Raih target skor sebelum langkah habis dan kumpulkan 1–3 bintang di tiap level. Enam jenis permen: merah, kuning, hijau, biru, ungu, dan oranye.
6. **Tic-Tac-Toe** — X dan O melawan komputer di papan tiga kali tiga.
7. **Tebak Angka** — tebak angka rahasia dari 1 sampai 100 dengan petunjuk lebih besar atau lebih kecil.
8. **Memori Pasangan** — buka kartu dan temukan semua pasangan yang sama.
9. **Kuis Pengetahuan** — soal pilihan ganda pengetahuan umum dengan skor akhir.
10. **Batu Gunting Kertas** — adu batu, gunting, kertas melawan komputer sampai target kemenangan.
11. **Tebak Kata** — tebak kata Bahasa Indonesia huruf demi huruf dengan nyawa terbatas.
12. **Sudoku Mini** — isi kotak empat kali empat dengan angka satu sampai empat, lalu periksa jawabanmu.
13. **Reaksi Cepat** — ketuk secepatnya begitu sinyal muncul; waktu reaksimu dicatat.
14. **Puzzle Geser** — geser ubin angka 1–8 sampai tersusun urut. Bisa dimainkan dengan usapan maupun tombol aksesibilitas TalkBack.
15. **Geser 2048** — geser dan gabungkan ubin angka di papan empat kali empat sampai mencapai target.
16. **Ikuti Pola Suara** — dengarkan urutan nada, lalu ulangi dengan tombol nada yang benar.
17. **Ranjau** — buka sel yang aman dan hindari ranjau yang tersembunyi; angka menunjukkan jumlah ranjau di sekitar.
18. **Labirin** — telusuri labirin dari awal sampai pintu keluar.
19. **Menara Hanoi** — pindahkan tumpukan cakram antar tiga tiang mengikuti aturan Hanoi.
20. **Sambung Kata** — sambung kata dari huruf terakhir kata sebelumnya.
21. **Susun Kata** — susun huruf yang teracak menjadi kata yang benar.
22. **Perang Kapal** — tebak dan tenggelamkan kapal lawan di petak lautan.
23. **Tebak Dadu** — tebak kategori hasil kocokan dua dadu dan kumpulkan poin.
24. **Tebak Warna** — pilih ubin yang warnanya sama dengan warna yang dicari.

## Struktur file (satu file = satu tanggung jawab)

Setiap game punya folder/subpackage sendiri. Di dalamnya file terpisah per tanggung jawab:

- `...Activity.kt` — hanya mengatur tampilan layar game itu.
- `...Engine.kt` — hanya logika permainan.
- `...Data.kt` — hanya data (soal/kata/pasangan/sudoku), bisa ditambah tanpa menyentuh logika/tampilan.
- `...Level.kt` — hanya susunan dan target tiap level.
- `...Progress.kt` — hanya penyimpan progres (SharedPreferences).
- `...Navigation.kt` — hanya tombol Kembali dan Bantuan.
- `...Help.kt` + `...HelpActivity.kt` + layout `..._help_activity.xml` — teks dan layar bantuan sendiri.
- Satu layar = satu file layout XML sendiri di `app/src/main/res/layout/`.

Menambah game baru cukup: tambah folder+file game baru, satu entri di daftar menu `MainActivity`, dan satu baris activity di `AndroidManifest.xml` — tanpa mengedit file game lain.

Ular Tangga dan Catur mempertahankan pemisahan file asli mereka (satu file per kelas: engine, AI, view papan, data, suara, ucapan). Mencocokkan Gambar memakai paket `com.matchtriple.pro` dari repo aslinya, dengan 600 gambar vektor.

## Ramah TalkBack

Semua tombol dan item menu berlabel jelas Bahasa Indonesia; item daftar menu dibaca sebagai satu pengumuman utuh; setiap game punya teks status yang dibacakan TalkBack; sel dan kartu permainan mengumumkan posisi dan isinya (misalnya "Permen merah baris 2 kolom 3" atau "Sel baris 1 kolom 4, angka 2").
