package com.pla.game.sudokumini

import com.pla.game.common.level.JourneyDeck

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
 * Pembangkit soal Sudoku Mini per level memakai DEK PERJALANAN.
 *
 * Seluruh petak solusi 4x4 yang sah dan terjangkau dari solusi dasar
 * (SudokuMiniData) lewat transformasi yang selalu sah — mengganti nama
 * angka (permutasi 1..4), memutar petak, menukar baris/kolom di dalam
 * kelompoknya, menukar kelompok baris/kolom — dihitung sekali sebagai
 * ORBIT (paling banyak 288 petak, memang hanya segitu banyaknya petak
 * Sudoku 4x4 yang sah). Satu soal = (petak orbit, masker angka bawaan).
 * Ruang gabungannya per tingkat bawaan adalah
 * orbit x C(16, bawaan) — jauh di atas 250 level per tingkat — dan
 * sajian diambil dari permutasi dek atas ruang itu, jadi pasangan
 * (petak, masker) TIDAK pernah berulang dalam satu perjalanan, untuk
 * benih pemasangan apa pun. (Cara lama — mengundi transformasi dari
 * Random per level — terbukti bisa menghasilkan soal yang sama di dua
 * level berbeda pada sebagian benih.)
 */
object SudokuMiniLevel {
    private const val GAME_ID = 11L

    fun jumlahBawaan(level: Int): Int = when {
        level <= 250 -> 9
        level <= 500 -> 8
        level <= 750 -> 7
        else -> 6
    }

    /** Semua petak solusi sah yang terjangkau dari solusi dasar, terurut tetap. */
    val orbit: List<Array<IntArray>> by lazy {
        val dasar = SudokuMiniData.solusi
        val terlihat = LinkedHashMap<String, Array<IntArray>>()
        fun kunci(petak: Array<IntArray>): String =
            petak.joinToString("") { baris -> baris.joinToString("") }
        fun putar(petak: Array<IntArray>): Array<IntArray> =
            Array(4) { r -> IntArray(4) { c -> petak[3 - c][r] } }
        fun tukarBaris(petak: Array<IntArray>, a: Int, b: Int): Array<IntArray> {
            val salin = Array(4) { r -> petak[r].clone() }
            val t = salin[a]; salin[a] = salin[b]; salin[b] = t
            return salin
        }
        fun tukarKolom(petak: Array<IntArray>, a: Int, b: Int): Array<IntArray> {
            val salin = Array(4) { r -> petak[r].clone() }
            for (r in 0..3) { val t = salin[r][a]; salin[r][a] = salin[r][b]; salin[r][b] = t }
            return salin
        }
        val permutasiAngka = ArrayList<List<Int>>()
        fun permutasi(prefix: List<Int>, sisa: List<Int>) {
            if (sisa.isEmpty()) { permutasiAngka.add(prefix); return }
            for (x in sisa) permutasi(prefix + x, sisa - x)
        }
        permutasi(emptyList(), listOf(1, 2, 3, 4))
        for (peta in permutasiAngka) {
            var petak = Array(4) { r -> IntArray(4) { c -> peta[dasar[r][c] - 1] } }
            repeat(4) {
                var v = petak
                for (masker in 0 until 32) {
                    var w = v
                    if (masker and 1 != 0) w = tukarBaris(w, 0, 1)
                    if (masker and 2 != 0) w = tukarBaris(w, 2, 3)
                    if (masker and 4 != 0) { w = tukarBaris(w, 0, 2); w = tukarBaris(w, 1, 3) }
                    if (masker and 8 != 0) w = tukarKolom(w, 0, 1)
                    if (masker and 16 != 0) w = tukarKolom(w, 2, 3)
                    // Tukar kelompok kolom diwakili putaran + tukar baris pada iterasi lain;
                    // kelompok kolom eksplisit:
                    val w2 = if (masker and 4 != 0) { var x = tukarKolom(w, 0, 2); x = tukarKolom(x, 1, 3); x } else w
                    terlihat.putIfAbsent(kunci(w2), w2)
                }
                petak = putar(petak)
            }
        }
        terlihat.values.toList()
    }

    private fun binom(n: Int, k: Int): Long {
        if (k < 0 || k > n) return 0
        var hasil = 1L
        for (i in 1..k) hasil = hasil * (n - k + i) / i
        return hasil
    }

    /** Unrank kombinasi ke-[idx] (ukuran [k] dari 0..n-1, urut naik). */
    private fun unrankKombinasi(n: Int, k: Int, idx: Long): List<Int> {
        var sisa = idx
        val hasil = mutableListOf<Int>()
        var awal = 0
        for (posisi in 0 until k) {
            var c = awal
            while (true) {
                val hitung = binom(n - 1 - c, k - posisi - 1)
                if (sisa < hitung) break
                sisa -= hitung
                c++
            }
            hasil.add(c)
            awal = c + 1
        }
        return hasil
    }

    fun soalUntuk(level: Int): SudokuMiniSoal {
        val tingkat = (level - 1) / 250
        val bawaanCount = jumlahBawaan(level)
        val jumlahMasker = binom(16, bawaanCount)
        val ruang = (orbit.size * jumlahMasker).toInt()
        val indeks = JourneyDeck.petaBijektif(ruang.toLong(), GAME_ID, subRuang = tingkat.toLong(), urutan = ((level - 1) % 250).toLong()).toInt()
        val petak = orbit[indeks % orbit.size]
        val maskerIdx = (indeks / orbit.size).toLong()
        val posisi = unrankKombinasi(16, bawaanCount, maskerIdx).toSet()
        val bawaan = BooleanArray(16) { it in posisi }
        // Salin petak agar pemanggil tidak mengubah orbit bersama.
        val salin = Array(4) { r -> petak[r].clone() }
        return SudokuMiniSoal(salin, bawaan)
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
