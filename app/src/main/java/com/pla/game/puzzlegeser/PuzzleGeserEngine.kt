package com.pla.game.puzzlegeser

/** Logika Puzzle Geser saja: susunan ubin, penggeseran, keadaan selesai. Tanpa tampilan. */
class PuzzleGeserEngine {
    val ubin = IntArray(9)
    var langkah = 0; private set

    fun mulai() {
        for (i in 0..8) ubin[i] = if (i == 8) 0 else i + 1
        langkah = 0
        // Acak dengan langkah acak yang sah dari keadaan selesai, jadi pasti bisa diselesaikan.
        var kosong = 8
        repeat(80) {
            val tetangga = tetangga(kosong)
            val pilih = tetangga.random()
            ubin[kosong] = ubin[pilih]; ubin[pilih] = 0; kosong = pilih
        }
        if (selesai()) mulai()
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
}
