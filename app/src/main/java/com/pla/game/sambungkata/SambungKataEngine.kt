package com.pla.game.sambungkata

import kotlin.random.Random

/**
 * Logika Sambung Kata saja: rantai level ini, posisi langkah, pilihan
 * jawaban per langkah (1 benar + 3 pengecoh, urutan berbenih), dan
 * jumlah kesalahan.
 */
class SambungKataEngine {
    var level = 1; private set
    var rantai: List<String> = emptyList(); private set
    /** Indeks kata yang sedang ditampilkan (mulai 0 = kata awal). */
    var langkah = 0; private set
    var kesalahan = 0; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        rantai = SambungKataLevel.rantai(level)
        langkah = 0
        kesalahan = 0
    }

    fun kataKini(): String = rantai[langkah]
    fun hurufDibutuhkan(): Char = kataKini().last()
    fun jawabanBenar(): String = rantai[langkah + 1]

    /** Empat pilihan untuk langkah ini, urutan deterministik berbenih. */
    fun pilihan(): List<String> {
        val benar = jawabanBenar()
        val semua = (SambungKataLevel.pengecoh(level, langkah, hurufDibutuhkan(), benar) + benar)
        return semua.shuffled(Random(com.pla.game.common.seed.InstallSeed.mix(19L, level, 50_000L + langkah)))
    }

    /** Memilih satu kata. True bila benar (rantai maju). */
    fun pilih(kata: String): Boolean {
        if (kata == jawabanBenar()) {
            langkah++
            return true
        }
        kesalahan++
        return false
    }

    fun selesai(): Boolean = langkah >= rantai.size - 1
    fun gagal(): Boolean = kesalahan >= 3
}
