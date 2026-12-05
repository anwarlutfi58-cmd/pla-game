package com.pla.game.puzzlegeser


/**
 * Logika Puzzle Geser saja: susunan ubin per level dari PuzzleGeserLevel
 * (pasti bisa diselesaikan dan berbeda untuk level 1..1000),
 * penggeseran, dan keadaan selesai. Tanpa tampilan.
 */
class PuzzleGeserEngine {
    val ubin = IntArray(9)
    var level = 1; private set
    var langkah = 0; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        val awal = PuzzleGeserLevel.susunanUntuk(level)
        for (i in 0..8) ubin[i] = awal[i]
        langkah = 0
    }

    fun tetangga(posisi: Int): List<Int> {
        val hasil = mutableListOf<Int>()
        val r = posisi / 3; val c = posisi % 3
        if (r > 0) hasil.add(posisi - 3)
        if (r < 2) hasil.add(posisi + 3)
        if (c > 0) hasil.add(posisi - 1)
        if (c < 2) hasil.add(posisi + 1)
        return hasil
    }

    fun posisiKosong(): Int = ubin.indexOf(0)

    /** Menggeser ubin di posisi bila bersebelahan dengan tempat kosong. */
    fun geser(posisi: Int): Boolean {
        val kosong = posisiKosong()
        if (posisi == kosong || posisi !in tetangga(kosong)) return false
        ubin[kosong] = ubin[posisi]; ubin[posisi] = 0
        langkah++
        return true
    }

    fun selesai(): Boolean {
        for (i in 0..7) if (ubin[i] != i + 1) return false
        return ubin[8] == 0
    }

    companion object {
        /** Deskriptor unik konten satu level: susunan ubin awal level itu. */
        fun deskriptor(level: Int): String = PuzzleGeserLevel.deskriptor(level)
    }
}
