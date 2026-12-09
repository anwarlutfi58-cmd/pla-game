package com.pla.game.reaksicepat

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/** Konfigurasi satu level Reaksi Cepat. */
data class ReaksiCepatKonfig(val jumlahRonde: Int, val targetMs: Long, val jedaMs: List<Long>)

/**
 * Pembangkit konfigurasi Reaksi Cepat per level: jumlah ronde bertambah,
 * target waktu menyempit, dan pola jeda tunggu dihasilkan deterministik
 * dari benih level — konfigurasi level 1..1000 semuanya berbeda
 * (dibuktikan LevelUniquenessTest).
 */
object ReaksiCepatLevel {
    fun konfigurasi(level: Int): ReaksiCepatKonfig {
        val rng = Random(InstallSeed.mix(12L, level))
        val ronde = 3 + (level - 1) / 200
        val target = maxOf(200L, 520L - (level - 1) / 3)
        val jeda = (0 until ronde).map { rng.nextLong(1500L, 5501L) }
        return ReaksiCepatKonfig(ronde, target, jeda)
    }

    /** Deskriptor unik konten satu level. */
    fun deskriptor(level: Int): String {
        val k = konfigurasi(level)
        return "ronde=${k.jumlahRonde};target=${k.targetMs};jeda=" + k.jedaMs.joinToString("|")
    }
}
