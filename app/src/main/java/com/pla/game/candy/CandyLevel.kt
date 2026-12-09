package com.pla.game.candy

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Konfigurasi level Candy (match-3 ala Candy Crush): target skor naik
 * mengikuti level, langkah terbatas dan makin sedikit di level tinggi,
 * dan bintang 1–3 dari skor akhir. Papan awal dibuat deterministik dari
 * benih level, jadi level 1..1000 semuanya berbeda (dibuktikan
 * LevelUniquenessTest) dan tanpa tiga berurutan sejak awal.
 */
object CandyLevel {
    const val UKURAN = 8
    const val JENIS = 6

    fun targetSkor(level: Int): Int = 500 + (level - 1) * 250

    fun langkah(level: Int): Int = maxOf(18, 30 - (level - 1) / 10)

    /** Bintang 1–3: 1 bila target tercapai, 2 bila 1,5x target, 3 bila 2x target. */
    fun bintang(skor: Int, level: Int): Int {
        val target = targetSkor(level)
        return when {
            skor >= target * 2 -> 3
            skor >= target * 3 / 2 -> 2
            skor >= target -> 1
            else -> 0
        }
    }

    /** Papan awal 8x8 tanpa tiga berurutan dan selalu ada satu langkah sah. */
    fun papanAwal(level: Int): Array<IntArray> {
        var benih = InstallSeed.mix(CandyEngine.GAME_ID, level)
        while (true) {
            val rng = Random(benih)
            val papan = Array(UKURAN) { IntArray(UKURAN) }
            for (baris in 0 until UKURAN) {
                for (kolom in 0 until UKURAN) {
                    var jenis: Int
                    do {
                        jenis = rng.nextInt(JENIS)
                    } while (
                        (kolom >= 2 && papan[baris][kolom - 1] == jenis && papan[baris][kolom - 2] == jenis) ||
                        (baris >= 2 && papan[baris - 1][kolom] == jenis && papan[baris - 2][kolom] == jenis)
                    )
                    papan[baris][kolom] = jenis
                }
            }
            if (CandyEngine.adaLangkahPada(papan)) return papan
            benih++
        }
    }

    /** Deskriptor unik konten satu level. */
    fun deskriptor(level: Int): String =
        "target=" + targetSkor(level) + ";langkah=" + langkah(level) + ";papan=" +
            papanAwal(level).joinToString(",") { it.joinToString("") }
}
