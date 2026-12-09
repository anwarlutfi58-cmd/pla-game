package com.pla.game.memori

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Pembangkit susunan kartu Memori per level. Jumlah pasangan bertambah
 * mengikuti level (3 pasang di awal sampai 6 pasang), dan susunan kartu
 * dihasilkan deterministik dari benih level sehingga susunan level
 * 1..1000 semuanya berbeda (dibuktikan LevelUniquenessTest).
 */
object MemoriLevel {
    fun jumlahPasangan(level: Int): Int = when {
        level <= 100 -> 3
        level <= 300 -> 4
        level <= 600 -> 5
        else -> 6
    }

    /** Susunan kartu (nama, sudah digandakan dan diacak) untuk satu level. */
    fun susunanUntuk(level: Int): List<String> {
        val rng = Random(InstallSeed.mix(7L, level))
        val dipilih = MemoriData.pasangan.shuffled(rng).take(jumlahPasangan(level))
        return (dipilih + dipilih).shuffled(rng)
    }

    /** Deskriptor unik konten satu level: susunan kartu dari posisi pertama. */
    fun deskriptor(level: Int): String = susunanUntuk(level).joinToString("|")
}
