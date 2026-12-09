package com.pla.game.kuis

/**
 * Ruang soal Kuis gabungan: bank tertulis lama (40 soal), soal fakta
 * dari gudang TXT (bila sudah dimuat [KuisDataLoader]), dan keluarga
 * soal hitungan kombinatorial [KuisSoalHitung].
 *
 * Urutan daftar ini deterministik. Keunikan perjalanan pemain dijaga
 * oleh dek permutasi di [KuisLevelGenerator]: sajian ke-n dalam
 * perjalanan mengambil ruang[permutasi[n]], jadi tidak ada soal yang
 * berulang sebelum seluruh ruang habis.
 */
object KuisBank {
    /**
     * Ruang soal efektif. Sumber-sumber digabung lalu disaring menurut
     * teks pertanyaan: pertanyaan yang sama yang kebetulan ada di dua
     * sumber (mis. bank tertulis dan gudang fakta TXT) hanya dihitung
     * SEKALI, supaya dek perjalanan tidak menyajikan soal yang sama
     * dua kali dari dua salinan berbeda.
     */
    fun ruang(): List<KuisSoal> =
        (KuisData.soal + KuisBankTxt.soal + KuisSoalHitung.semua).distinctBy { it.pertanyaan }

    fun kapasitas(): Int = ruang().size
}
