package com.pla.game.tebakdadu

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil urutan dadu Tebak Dadu per level: pasangan dadu tiap ronde
 * deterministik berbenih (benih pemasangan, level, ronde). Jumlah ronde dan target poin
 * naik mengikuti level.
 */
object TebakDaduLevel {
    private const val GAME_ID = 22L
    fun jumlahRonde(level: Int): Int = 5 + (level - 1) / 100

    fun targetPoin(level: Int): Int = jumlahRonde(level) * 8

    fun dadu(level: Int, ronde: Int): Pair<Int, Int> {
        val acak = Random(InstallSeed.mix(GAME_ID, level, ronde.toLong()))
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
