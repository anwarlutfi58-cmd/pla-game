package com.pla.game.tebakwarna

/**
 * Logika Tebak Warna saja: daftar soal level ini, posisi soal, dan
 * pemeriksaan pilihan ubin pemain.
 */
class TebakWarnaEngine {
    var level = 1; private set
    var soal: List<TebakWarnaLevel.Soal> = emptyList(); private set
    var posisi = 0; private set
    var kesalahan = 0; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        soal = TebakWarnaLevel.soalUntuk(level)
        posisi = 0
        kesalahan = 0
    }

    fun soalKini(): TebakWarnaLevel.Soal = soal[posisi]

    /** Memilih ubin warna. True bila warnanya sama dengan target. */
    fun pilih(warna: TebakWarnaData.Warna): Boolean {
        val benar = warna.nama == soalKini().target.nama
        if (benar) posisi++ else kesalahan++
        return benar
    }

    fun selesai(): Boolean = posisi >= soal.size
}
