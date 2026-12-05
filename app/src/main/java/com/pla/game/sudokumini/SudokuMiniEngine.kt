package com.pla.game.sudokumini

/** Logika Sudoku Mini saja: soal level ini, isi sel saat ini, dan pemeriksaan jawaban. Tanpa tampilan. */
class SudokuMiniEngine {
    var level = 1; private set
    var solusi: Array<IntArray> = SudokuMiniData.solusi
        private set
    var bawaan: BooleanArray = SudokuMiniData.bawaan
        private set
    val sel = IntArray(16)

    fun mulai(levelBaru: Int) {
        level = levelBaru
        val soal = SudokuMiniLevel.soalUntuk(level)
        solusi = soal.solusi
        bawaan = soal.bawaan
        for (i in 0..15) {
            sel[i] = if (bawaan[i]) solusi[i / 4][i % 4] else 0
        }
    }

    /** Ketukan pada sel kosong berputar 0,1,2,3,4. Sel bawaan tidak berubah. */
    fun ketuk(posisi: Int): Boolean {
        if (bawaan[posisi]) return false
        sel[posisi] = (sel[posisi] + 1) % 5
        return true
    }

    fun semuaBenar(): Boolean {
        for (i in 0..15) if (sel[i] != solusi[i / 4][i % 4]) return false
        return true
    }

    fun periksa(): String {
        var benar = 0
        for (i in 0..15) if (sel[i] == solusi[i / 4][i % 4]) benar++
        return if (benar == 16) {
            "Selamat! Semua 16 sel benar. Sudoku Mini selesai!"
        } else {
            "Baru $benar dari 16 sel yang benar. Periksa lagi baris, kolom, dan kotak dua kali duanya."
        }
    }
}
