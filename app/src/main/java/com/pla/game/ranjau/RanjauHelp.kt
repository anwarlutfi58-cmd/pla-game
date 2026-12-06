package com.pla.game.ranjau

/** Data bantuan Ranjau: file ini hanya berisi teks, tanpa logika dan tanpa tampilan. */
object RanjauHelp {
    const val INTRO: String = "Buka sel satu per satu dan hindari ranjau yang tersembunyi. Angka memberitahu berapa ranjau di sekitar sel itu."
    const val TITLE: String = "Bantuan Ranjau"
    const val TEXT: String = "Ketuk sel untuk membukanya. Sel pertama yang kamu buka tidak pernah berisi ranjau. Bila sel berisi angka, angka itu adalah jumlah ranjau pada sel-sel di sekitarnya, dan angka itu juga dibacakan untuk pengguna TalkBack pada label sel. Bila kamu membuka sel berisi ranjau, level gagal. Buka semua sel aman untuk menyelesaikan level. Ukuran papan dan jumlah ranjau bertambah di level tinggi. Permainan ini mempunyai level 1 sampai 1000 dan susunan ranjau tiap level berbeda. Aplikasi mengingat sendiri level terakhirmu: di layar awal tinggal tekan tombol Lanjutkan untuk meneruskan, dan bila kamu belum pernah main tombolnya berbunyi Mulai Bermain. Progres tersimpan otomatis."
}
