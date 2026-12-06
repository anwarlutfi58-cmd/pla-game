package com.pla.game.susunkata

/**
 * Logika Susun Kata saja: daftar soal level ini, posisi soal, dan
 * pemeriksaan jawaban ketikan pemain.
 */
class SusunKataEngine {
    var level = 1; private set
    var soal: List<SusunKataLevel.Soal> = emptyList(); private set
    var posisi = 0; private set
    var kesalahan = 0; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        soal = SusunKataLevel.soalUntuk(level)
        posisi = 0
        kesalahan = 0
    }

    fun soalKini(): SusunKataLevel.Soal = soal[posisi]

    /** Memeriksa jawaban. True bila benar (maju ke soal berikutnya). */
    fun periksa(jawaban: String): Boolean {
        val benar = jawaban.trim().equals(soalKini().kata.kata, ignoreCase = true)
        if (benar) posisi++ else kesalahan++
        return benar
    }

    fun selesai(): Boolean = posisi >= soal.size
}
