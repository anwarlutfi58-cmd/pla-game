package com.pla.game.geser2048

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil level Geser 2048: susunan awal papan dan target per level,
 * deterministik dari nomor level. Target skor naik setiap level sehingga
 * deskriptor tiap level pasti berbeda; susunan awal dihasilkan dari
 * benih level.
 */
object Geser2048Level {
    fun targetSkor(level: Int): Int = 300 + (level - 1) * 5

    /** Papan awal: dua ubin di posisi acak berbenih level. */
    fun papanAwal(level: Int): IntArray {
        val papan = IntArray(16)
        val acak = Random(InstallSeed.mix(14L, level))
        val posisi = (0..15).shuffled(acak).take(2)
        papan[posisi[0]] = if (acak.nextInt(4) == 0) 4 else 2
        papan[posisi[1]] = if (acak.nextInt(4) == 0) 4 else 2
        return papan
    }

    fun deskriptor(level: Int): String =
        "target=${targetSkor(level)};awal=${papanAwal(level).joinToString(",")}"
}
