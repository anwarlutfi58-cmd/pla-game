package com.pla.game.tictactoe

import kotlin.random.Random

/**
 * Logika Tic-Tac-Toe saja: papan (dimulai dari papan awal level), giliran
 * komputer (dengan tingkat kesalahan per level), penentuan pemenang.
 */
class TicTacToeEngine {
    val papan = CharArray(9) { ' ' }
    var level = 1; private set
    var selesai = false
        private set
    private var rng: Random = Random(1)

    /** Siapkan papan awal untuk satu level. */
    fun reset(levelBaru: Int) {
        level = levelBaru
        val awal = TicTacToeLevel.papanAwal(level)
        for (i in 0..8) papan[i] = awal[i]
        rng = Random(com.pla.game.common.seed.InstallSeed.mix(5L, level))
        selesai = false
    }

    fun taruhPemain(posisi: Int): Boolean {
        if (selesai || papan[posisi] != ' ') return false
        papan[posisi] = 'X'
        if (pemenang() != ' ' || penuh()) selesai = true
        return true
    }

    /** Komputer menaruh O. Mengembalikan posisi yang dipilih, atau -1 bila tidak bisa. */
    fun langkahKomputer(): Int {
        if (selesai) return -1
        val kosong = papan.indices.filter { papan[it] == ' ' }
        if (kosong.isEmpty()) return -1
        val salahLangkah = rng.nextInt(1000) < TicTacToeLevel.blunderPermille(level)
        val pos = if (salahLangkah) {
            kosong.random(rng)
        } else {
            cariMenang('O') ?: cariMenang('X') ?: (if (papan[4] == ' ') 4 else -1).takeIf { it >= 0 } ?: kosong.random(rng)
        }
        papan[pos] = 'O'
        if (pemenang() != ' ' || penuh()) selesai = true
        return pos
    }

    private fun cariMenang(tanda: Char): Int? {
        val garis = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (g in garis) {
            val isi = g.map { papan[it] }
            if (isi.count { it == tanda } == 2 && isi.count { it == ' ' } == 1) return g[isi.indexOf(' ')]
        }
        return null
    }

    fun pemenang(): Char {
        val garis = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (g in garis) {
            if (papan[g[0]] != ' ' && papan[g[0]] == papan[g[1]] && papan[g[1]] == papan[g[2]]) return papan[g[0]]
        }
        return ' '
    }

    fun penuh(): Boolean = papan.none { it == ' ' }

    fun namaPosisi(posisi: Int): String {
        val baris = posisi / 3 + 1
        val kolom = posisi % 3 + 1
        return "baris $baris kolom $kolom"
    }
}
