package com.pla.game.puzzlegeser

import com.pla.game.common.seed.InstallSeed

/**
 * Pembangkit susunan awal Puzzle Geser per level.
 *
 * Susunan diambil dari enumerasi SEMUA permutasi genap 8 ubin (blank di
 * posisi terakhir) dengan pemetaan yang benar-benar satu-satu: indeks
 * 0..20159 diurai dengan bobot radix campuran (2520, 360, 60, 12, 3, 1)
 * menjadi enam pilihan ambil, dan dua ubin terakhir urutannya dipaksa
 * oleh paritas inversi agar susunan pasti bisa diselesaikan. Indeks 0
 * adalah papan selesai (1,2,3,…,8), jadi indeks papan yang dipakai
 * adalah 1..20159.
 *
 * Indeks untuk level L = ((L-1) * 181 + 999 + geseran) mod 20159, lalu
 * +1. 181 koprima dengan 20159, jadi untuk geseran berapa pun (geseran
 * berasal dari benih pemasangan, khas perangkat ini) level 1..1000
 * memetakan ke 1000 papan yang PASTI berbeda, tidak pernah papan
 * selesai, dan semuanya bisa diselesaikan.
 */
object PuzzleGeserLevel {
    private const val TOTAL = 20159 // permutasi genap 8 ubin (20160) minus papan selesai
    private const val LANGKAH = 181
    private const val GESERAN = 999
    private val BOBOT = intArrayOf(2520, 360, 60, 12, 3, 1)

    /** Susunan ubin awal (indeks 0..8, 0 = tempat kosong) untuk satu level. */
    fun susunanUntuk(level: Int): IntArray {
        val geseran = Math.floorMod(InstallSeed.mix(13L, 0), TOTAL.toLong()).toInt()
        var idx = ((level - 1) * LANGKAH + GESERAN + geseran) % TOTAL + 1
        val sisa = (1..8).toMutableList()
        val hasil = IntArray(9)
        var pos = 0
        for (w in BOBOT) {
            val pilih = idx / w
            idx %= w
            hasil[pos++] = sisa.removeAt(pilih)
        }
        // Dua ubin terakhir: urutkan agar jumlah inversi genap (bisa diselesaikan).
        val a = sisa[0]; val b = sisa[1]
        val cand1 = hasil.copyOf(); cand1[6] = a; cand1[7] = b
        if (inversi(cand1) % 2 == 0) {
            hasil[6] = a; hasil[7] = b
        } else {
            hasil[6] = b; hasil[7] = a
        }
        hasil[8] = 0
        return hasil
    }

    private fun inversi(petak: IntArray): Int {
        var total = 0
        for (i in 0..7) for (j in i + 1..7) if (petak[i] != 0 && petak[j] != 0 && petak[i] > petak[j]) total++
        return total
    }

    /** Deskriptor unik konten satu level. */
    fun deskriptor(level: Int): String = susunanUntuk(level).joinToString("|")
}
