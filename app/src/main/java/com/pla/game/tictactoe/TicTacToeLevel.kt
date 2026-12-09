package com.pla.game.tictactoe

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Pembangkit tantangan Tic-Tac-Toe per level: papan awal (beberapa kotak
 * sudah terisi secara sah dan belum ada pemenang) dan tingkat kesalahan
 * komputer. Makin tinggi level, papan awal makin penuh dan komputer
 * makin jarang salah. Deterministik dari nomor level; deskriptor level
 * 1..1000 semuanya berbeda (dibuktikan LevelUniquenessTest).
 */
object TicTacToeLevel {
    /** Perseribu peluang komputer memilih langkah acak (bukan langkah terbaik). */
    fun blunderPermille(level: Int): Int = maxOf(50, 650 - (level - 1) / 2)

    private fun jumlahIsiAwal(level: Int): Int = when {
        level <= 200 -> 2
        level <= 500 -> 4
        level <= 800 -> 4
        else -> 6
    }

    /** Papan awal untuk satu level: 'X' dan 'O' bergantian, belum ada pemenang, giliran pemain (X). */
    fun papanAwal(level: Int): CharArray {
        val rng = Random(InstallSeed.mix(5L, level))
        val target = jumlahIsiAwal(level)
        while (true) {
            val papan = CharArray(9) { ' ' }
            var giliran = 'X'
            var sah = true
            repeat(target) {
                val kosong = papan.indices.filter { papan[it] == ' ' }
                if (kosong.isEmpty()) { sah = false; return@repeat }
                papan[kosong.random(rng)] = giliran
                giliran = if (giliran == 'X') 'O' else 'X'
                if (adaPemenang(papan)) sah = false
            }
            if (sah) return papan
        }
    }

    fun adaPemenang(papan: CharArray): Boolean {
        val garis = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        return garis.any { g -> papan[g[0]] != ' ' && papan[g[0]] == papan[g[1]] && papan[g[1]] == papan[g[2]] }
    }

    /**
     * Pola acak komputer untuk satu level: delapan angka pertama dari arus
     * Random berbenih level yang sama dengan yang dipakai TicTacToeEngine
     * saat memilih langkah. Arus ini menentukan perilaku komputer di level
     * itu, jadi termasuk konten level.
     */
    fun polaKomputer(level: Int): String {
        val rng = Random(InstallSeed.mix(5L, level))
        return (0 until 8).joinToString(",") { rng.nextInt(1000).toString() }
    }

    /** Deskriptor unik konten satu level: papan awal, tingkat kesalahan, dan pola komputer. */
    fun deskriptor(level: Int): String =
        papanAwal(level).concatToString() + ";blunder=" + blunderPermille(level) + ";pola=" + polaKomputer(level)
}
