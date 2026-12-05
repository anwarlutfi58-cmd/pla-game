package com.pla.game.sudokumini

/** Data Sudoku Mini: file ini hanya berisi kunci solusi dan posisi angka bawaan soal. */
object SudokuMiniData {
    val solusi: Array<IntArray> = arrayOf(
        intArrayOf(1, 2, 3, 4),
        intArrayOf(3, 4, 1, 2),
        intArrayOf(2, 1, 4, 3),
        intArrayOf(4, 3, 2, 1)
    )
    /** true berarti angka bawaan soal, tidak bisa diubah. Indeks = baris * 4 + kolom. */
    val bawaan: BooleanArray = booleanArrayOf(
        true, false, false, true,
        false, true, false, false,
        false, false, true, false,
        true, false, false, true
    )
}
