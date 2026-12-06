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

    /** Arah usapan pada papan. */
    enum class Arah { ATAS, BAWAH, KIRI, KANAN }

    /**
     * Posisi ubin yang akan bergerak bila pemain mengusap ke [arah],
     * atau -1 bila tidak ada ubin yang bisa bergerak ke arah itu.
     *
     * Semantiknya: usapan ke satu arah menggeser ubin yang berada di sisi
     * BERLAWANAN tempat kosong ke arah itu. Contoh: usap ke KANAN menggeser
     * ubin di sebelah KIRI tempat kosong ke kanan, masuk ke tempat kosong.
     * Usap ke ATAS menggeser ubin di BAWAH tempat kosong ke atas.
     */
    fun posisiSumberGeser(arah: Arah): Int {
        val kosong = posisiKosong()
        val r = kosong / 3
        val c = kosong % 3
        return when (arah) {
            Arah.KANAN -> if (c > 0) kosong - 1 else -1
            Arah.KIRI -> if (c < 2) kosong + 1 else -1
            Arah.BAWAH -> if (r > 0) kosong - 3 else -1
            Arah.ATAS -> if (r < 2) kosong + 3 else -1
        }
    }

    /**
     * Menggeser satu ubin sesuai arah usapan. Mengembalikan true bila ada
     * ubin yang benar-benar bergerak; false bila arah itu mustahil
     * (tempat kosong sudah di tepi yang sesuai). Fungsi murni tanpa Android
     * agar bisa diuji unit langsung.
     */
    fun geserArah(arah: Arah): Boolean {
        val sumber = posisiSumberGeser(arah)
        if (sumber < 0) return false
        return geser(sumber)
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
