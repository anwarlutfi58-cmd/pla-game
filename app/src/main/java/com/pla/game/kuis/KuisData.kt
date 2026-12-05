package com.pla.game.kuis

/** Satu soal Kuis: pertanyaan, empat pilihan, dan indeks jawaban benar. */
data class KuisSoal(
    val pertanyaan: String,
    val pilihan: List<String>,
    val jawabanBenar: Int
)

/**
 * Gabungan bank soal Kuis dari file-file kategori:
 * KuisDataGeografi, KuisDataSains, KuisDataSejarah, KuisDataUmum.
 * Menambah soal cukup edit file kategorinya masing-masing.
 */
object KuisData {
    val soal: List<KuisSoal> =
        KuisDataGeografi.soal + KuisDataSains.soal + KuisDataSejarah.soal + KuisDataUmum.soal
}
