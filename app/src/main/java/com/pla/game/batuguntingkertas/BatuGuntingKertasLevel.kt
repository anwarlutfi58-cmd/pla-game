package com.pla.game.batuguntingkertas

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Pembangkit pertandingan Batu Gunting Kertas per level: target kemenangan
 * (bertambah mengikuti level) dan urutan pilihan komputer yang dihasilkan
 * deterministik dari benih level, jadi pertandingan level 1..1000
 * semuanya berbeda (dibuktikan LevelUniquenessTest).
 */
object BatuGuntingKertasLevel {
    const val PANJANG_URUTAN = 200
    val PILIHAN = listOf("Batu", "Gunting", "Kertas")

    fun targetMenang(level: Int): Int = 3 + (level - 1) / 100

    fun urutanKomputer(level: Int): List<String> {
        val rng = Random(InstallSeed.mix(9L, level))
        return (0 until PANJANG_URUTAN).map { PILIHAN[rng.nextInt(PILIHAN.size)] }
    }

    /** Deskriptor unik konten satu level. */
    fun deskriptor(level: Int): String =
        "target=" + targetMenang(level) + ";" + urutanKomputer(level).take(40).joinToString("|")
}
