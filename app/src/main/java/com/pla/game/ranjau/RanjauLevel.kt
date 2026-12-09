package com.pla.game.ranjau

import com.pla.game.common.level.JourneyDeck

/**
 * Penghasil susunan ranjau per level memakai DEK PERJALANAN atas
 * ruang kombinasi posisi ranjau. Untuk satu blok level yang ukuran
 * papan dan jumlah ranjaunya sama, himpunan ranjau adalah kombinasi
 * ke-n dari C(selain-tengah, jumlahRanjau) yang di-unrank dari indeks
 * bijektif berbenih pemasangan — jadi susunan ranjau TIDAK pernah
 * berulang di dalam blok, untuk benih apa pun. (Cara lama mengundi
 * posisi dari Random per level dan terbukti bisa mengulang pada
 * sebagian benih.) Sel tengah selalu aman agar ketukan pertama tidak
 * pernah langsung kena ranjau.
 */
object RanjauLevel {
    private const val GAME_ID = 16L

    fun ukuran(level: Int): Int = 5 + minOf(3, (level - 1) / 250)

    fun jumlahRanjau(level: Int): Int {
        val u = ukuran(level)
        return (u * 3) / 2 + (level - 1) / 100
    }

    private fun binom(n: Int, k: Int): Long {
        if (k < 0 || k > n) return 0
        var hasil = 1L
        for (i in 1..k) hasil = hasil * (n - k + i) / i
        return hasil
    }

    /** Unrank kombinasi ke-[idx] (ukuran [k] dari [items], urut naik). */
    private fun unrankKombinasi(items: List<Int>, k: Int, idx: Long): List<Int> {
        var sisa = idx
        val hasil = mutableListOf<Int>()
        var awal = 0
        for (posisi in 0 until k) {
            var c = awal
            while (true) {
                val hitung = binom(items.size - 1 - c, k - posisi - 1)
                if (sisa < hitung) break
                sisa -= hitung
                c++
            }
            hasil.add(items[c])
            awal = c + 1
        }
        return hasil
    }

    /** Awal blok level yang ukuran papan dan jumlah ranjaunya sama dengan [level]. */
    private fun awalBlok(level: Int): Int {
        var awal = level
        while (awal > 1 && ukuran(awal - 1) == ukuran(level) && jumlahRanjau(awal - 1) == jumlahRanjau(level)) {
            awal--
        }
        return awal
    }

    /** Posisi ranjau untuk level ini (indeks sel, baris utama). */
    fun posisiRanjau(level: Int): Set<Int> {
        val u = ukuran(level)
        val total = u * u
        val tengah = total / 2
        val sel = (0 until total).filter { it != tengah }
        val k = jumlahRanjau(level)
        val ruang = binom(sel.size, k)
        val urutan = level - awalBlok(level)
        val indeks = JourneyDeck.petaBijektif(
            ruang, GAME_ID,
            subRuang = u * 1_000L + k,
            urutan = urutan.toLong()
        )
        return unrankKombinasi(sel, k, indeks).toSet()
    }

    fun deskriptor(level: Int): String =
        "ukuran=${ukuran(level)};ranjau=${posisiRanjau(level).sorted().joinToString(",")}"
}
