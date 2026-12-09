package com.pla.game.sudokumini

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/** Satu soal Sudoku Mini: petak solusi lengkap dan posisi angka bawaan soal. */
data class SudokuMiniSoal(val solusi: Array<IntArray>, val bawaan: BooleanArray) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SudokuMiniSoal) return false
        return solusi.contentDeepEquals(other.solusi) && bawaan.contentEquals(other.bawaan)
    }
    override fun hashCode(): Int = 31 * solusi.contentDeepHashCode() + bawaan.contentHashCode()
}

/**
 * Pembangkit soal Sudoku Mini per level. Solusi dasar (SudokuMiniData)
 * diubah dengan cara yang selalu sah: mengganti nama angka (permutasi
 * 1..4), menukar baris/kolom di dalam kelompoknya, menukar kelompok
 * baris/kolom, dan memutar petak — semuanya dari benih level. Jumlah
 * angka bawaan berkurang mengikuti level. Deskriptor level 1..1000
 * semuanya berbeda (dibuktikan LevelUniquenessTest).
 */
object SudokuMiniLevel {
    fun jumlahBawaan(level: Int): Int = when {
        level <= 250 -> 9
        level <= 500 -> 8
        level <= 750 -> 7
        else -> 6
    }

    fun soalUntuk(level: Int): SudokuMiniSoal {
        val rng = Random(InstallSeed.mix(11L, level))
        val dasar = SudokuMiniData.solusi
        // Permutasi angka 1..4.
        val peta = (1..4).shuffled(rng)
        var petak = Array(4) { r -> IntArray(4) { c -> peta[dasar[r][c] - 1] } }
        // Putar petak 0..3 kali.
        repeat(rng.nextInt(4)) {
            petak = Array(4) { r -> IntArray(4) { c -> petak[3 - c][r] } }
        }
        // Tukar baris dalam kelompok (0,1) dan (2,3), dan antar kelompok.
        fun tukarBaris(a: Int, b: Int) { val t = petak[a]; petak[a] = petak[b]; petak[b] = t }
        fun tukarKolom(a: Int, b: Int) { for (r in 0..3) { val t = petak[r][a]; petak[r][a] = petak[r][b]; petak[r][b] = t } }
        if (rng.nextBoolean()) tukarBaris(0, 1)
        if (rng.nextBoolean()) tukarBaris(2, 3)
        if (rng.nextBoolean()) { tukarBaris(0, 2); tukarBaris(1, 3) }
        if (rng.nextBoolean()) tukarKolom(0, 1)
        if (rng.nextBoolean()) tukarKolom(2, 3)
        if (rng.nextBoolean()) { tukarKolom(0, 2); tukarKolom(1, 3) }

        val posisi = (0..15).shuffled(rng).take(jumlahBawaan(level)).toSet()
        val bawaan = BooleanArray(16) { it in posisi }
        return SudokuMiniSoal(petak, bawaan)
    }

    /** Deskriptor unik konten satu level: petak soal (0 = kosong) dan solusinya. */
    fun deskriptor(level: Int): String {
        val soal = soalUntuk(level)
        val petakSoal = (0..15).joinToString("") { i ->
            if (soal.bawaan[i]) soal.solusi[i / 4][i % 4].toString() else "0"
        }
        val solusi = soal.solusi.joinToString("") { baris -> baris.joinToString("") }
        return "$petakSoal/$solusi"
    }
}
