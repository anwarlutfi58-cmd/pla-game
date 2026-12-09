package com.pla.game.ranjau

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil susunan ranjau per level: ukuran papan dan posisi ranjau
 * deterministik dari nomor level. Sel tengah selalu aman agar ketukan
 * pertama tidak pernah langsung kena ranjau.
 */
object RanjauLevel {
    fun ukuran(level: Int): Int = 5 + minOf(3, (level - 1) / 250)

    fun jumlahRanjau(level: Int): Int {
        val u = ukuran(level)
        return (u * 3) / 2 + (level - 1) / 100
    }

    /** Posisi ranjau untuk level ini (indeks sel, baris utama). */
    fun posisiRanjau(level: Int): Set<Int> {
        val u = ukuran(level)
        val total = u * u
        val tengah = total / 2
        val acak = Random(InstallSeed.mix(16L, level))
        val hasil = mutableSetOf<Int>()
        while (hasil.size < jumlahRanjau(level)) {
            val pos = acak.nextInt(total)
            if (pos != tengah) hasil.add(pos)
        }
        return hasil
    }

    fun deskriptor(level: Int): String =
        "ukuran=${ukuran(level)};ranjau=${posisiRanjau(level).sorted().joinToString(",")}"
}
