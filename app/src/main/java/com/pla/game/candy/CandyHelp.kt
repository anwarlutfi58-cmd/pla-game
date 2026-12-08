package com.pla.game.candy

/** Data bantuan Candy: file ini hanya berisi teks bantuan, tanpa logika dan tanpa tampilan. */
object CandyHelp {
    const val INTRO: String = "Tukar dua permen bersebelahan sampai tiga atau lebih permen sewarna berbaris, lalu raih target skor sebelum langkah habis."
    const val TITLE: String = "Bantuan Candy"
    const val TEXT: String = "Ketuk satu permen, lalu ketuk permen bersebelahan (atas, bawah, kiri, atau kanan) untuk menukarnya. Bila tukar membentuk baris tiga atau lebih permen sejenis — mendatar atau menurun — permen itu hilang dan menambah skor, permen di atasnya jatuh, dan permen baru masuk dari atas. Baris cocok yang terbentuk dari jatuhan ikut hilang berantai dan menambah skor lebih banyak. Tukar yang tidak membentuk baris cocok dibatalkan dan tidak memakai langkah. Setiap level punya target skor dan langkah terbatas: capai target sebelum langkah habis untuk menang. Semakin tinggi skor dibanding target, semakin banyak bintang: 1 bintang bila target tercapai, 2 bintang bila skor 1,5 kali target, 3 bintang bila skor 2 kali target. Permainan ini mempunyai level 1 sampai 1000. Aplikasi mengingat sendiri level terakhirmu: di layar awal tinggal tekan tombol Lanjutkan untuk meneruskan, dan bila kamu belum pernah main tombolnya berbunyi Mulai Bermain. Progres tersimpan otomatis, jadi keluar dari aplikasi lalu masuk lagi akan kembali ke level terakhir."
}
