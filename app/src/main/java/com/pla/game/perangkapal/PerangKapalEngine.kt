package com.pla.game.perangkapal

/**
 * Logika Perang Kapal saja: peta kapal level ini, catatan tembakan,
 * dan keadaan tenggelam semua / batas habis.
 */
class PerangKapalEngine {
    var level = 1; private set
    var ukuran = 6; private set
    var kapal: List<List<Int>> = emptyList(); private set
    private val selKapal = mutableMapOf<Int, Int>()
    val sudahDitembak = mutableSetOf<Int>()
    var tembakan = 0; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        ukuran = PerangKapalLevel.ukuran(level)
        kapal = PerangKapalLevel.kapalUntuk(level)
        selKapal.clear()
        kapal.forEachIndexed { i, sel -> for (s in sel) selKapal[s] = i }
        sudahDitembak.clear()
        tembakan = 0
    }

    fun totalSelKapal(): Int = selKapal.size
    fun batas(): Int = PerangKapalLevel.batasTembakan(level)

    /** Hasil tembakan: 0 = sudah ditembak, 1 = meleset, 2 = kena, 3 = kapal tenggelam. */
    fun tembak(posisi: Int): Int {
        if (posisi in sudahDitembak) return 0
        sudahDitembak.add(posisi)
        tembakan++
        val kapalIdx = selKapal[posisi] ?: return 1
        val tenggelam = kapal[kapalIdx].all { it in sudahDitembak }
        return if (tenggelam) 3 else 2
    }

    fun kenaCount(): Int = sudahDitembak.count { it in selKapal }

    fun semuaTenggelam(): Boolean = kenaCount() == totalSelKapal()

    fun batasHabis(): Boolean = tembakan >= batas() && !semuaTenggelam()
}
