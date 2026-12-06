package com.pla.game.tebakdadu

import kotlin.random.Random

/**
 * Penghasil urutan dadu Tebak Dadu per level: pasangan dadu tiap ronde
 * deterministik berbenih (level, ronde). Jumlah ronde dan target poin
 * naik mengikuti level.
 */
object TebakDaduLevel {
    fun jumlahRonde(level: Int): Int = 5 + (level - 1) / 100

    fun targetPoin(level: Int): Int = jumlahRonde(level) * 8

    fun dadu(level: Int, ronde: Int): Pair<Int, Int> {
        val acak = Random(level * 1_000L + ronde * 37L + 3L)
        return acak.nextInt(1, 7) to acak.nextInt(1, 7)
    }

    fun deskriptor(level: Int): String {
        val sb = StringBuilder()
        sb.append("target=").append(targetPoin(level)).append(";")
        for (r in 0 until jumlahRonde(level)) {
            val (a, b) = dadu(level, r)
            sb.append(a).append(b)
            if (r < jumlahRonde(level) - 1) sb.append(",")
        }
        return sb.toString()
    }
}
