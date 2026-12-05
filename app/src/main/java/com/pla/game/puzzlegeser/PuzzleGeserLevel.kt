package com.pla.game.puzzlegeser

/**
 * Pembangkit susunan awal Puzzle Geser per level.
 *
 * Susunan diambil dari enumerasi semua permutasi genap 8 ubin (blank di
 * posisi terakhir): indeks papan = ((level-1) * 181 + 999) mod 20160,
 * dan 181 koprima dengan 20160, jadi level 1..1000 memetakan ke 1000
 * papan yang PASTI berbeda. Permutasi genap berarti jumlah inversi genap,
 * yang untuk petak 3x3 dengan blank di baris terbawah berarti puzzle
 * pasti bisa diselesaikan. Metode enumerasi ini menggantikan pengacakan
 * jalan-acak yang terbukti bisa mengulang papan yang sama.
 */
object PuzzleGeserLevel {
    private const val TOTAL_PERMUTASI_GENAP = 20160 // 8! / 2
    private const val LANGKAH = 181
    private const val GESERAN = 999

    /** Susunan ubin awal (indeks 0..8, 0 = tempat kosong) untuk satu level. */
    fun susunanUntuk(level: Int): IntArray {
        var idx = ((level - 1) * LANGKAH + GESERAN) % TOTAL_PERMUTASI_GENAP
        val sisa = (1..8).toMutableList()
        val hasil = IntArray(9)
        var pos = 0
        // Enam posisi pertama dari kode faktorial indeks.
        while (sisa.size > 2) {
            var faktorial = 1
            for (f in 2 until sisa.size) faktorial *= f // (size-1)!
            val pilih = idx / faktorial
            idx %= faktorial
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
