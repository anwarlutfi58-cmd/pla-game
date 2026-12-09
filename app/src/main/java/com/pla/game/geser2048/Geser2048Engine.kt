package com.pla.game.geser2048

import kotlin.random.Random

/**
 * Logika Geser 2048 saja: papan 4x4, geseran empat arah dengan
 * penggabungan ubin sama, kemunculan ubin baru berbenih (level, langkah),
 * dan keadaan selesai/gagal. Tanpa tampilan, agar bisa diuji unit.
 */
class Geser2048Engine {
    val papan = IntArray(16)
    var level = 1; private set
    var skor = 0; private set
    var langkah = 0; private set

    enum class Arah { ATAS, BAWAH, KIRI, KANAN }

    fun mulai(levelBaru: Int) {
        level = levelBaru
        val awal = Geser2048Level.papanAwal(level)
        for (i in 0..15) papan[i] = awal[i]
        skor = 0
        langkah = 0
    }

    /** Indeks sel ke-(ke) pada garis geser: garis 0..3, posisi 0..3 dari sisi tujuan. */
    private fun indeks(arah: Arah, garis: Int, pos: Int): Int = when (arah) {
        Arah.KIRI -> garis * 4 + pos
        Arah.KANAN -> garis * 4 + (3 - pos)
        Arah.ATAS -> pos * 4 + garis
        Arah.BAWAH -> (3 - pos) * 4 + garis
    }

    /** Menggeser papan ke satu arah. True bila ada ubin yang bergerak/bergabung. */
    fun geser(arah: Arah): Boolean {
        var berubah = false
        for (garis in 0..3) {
            val nilai = IntArray(4) { papan[indeks(arah, garis, it)] }
            val padat = nilai.filter { it != 0 }.toMutableList()
            val hasil = mutableListOf<Int>()
            var i = 0
            while (i < padat.size) {
                if (i + 1 < padat.size && padat[i] == padat[i + 1]) {
                    hasil.add(padat[i] * 2)
                    skor += padat[i] * 2
                    i += 2
                } else {
                    hasil.add(padat[i])
                    i += 1
                }
            }
            while (hasil.size < 4) hasil.add(0)
            for (pos in 0..3) {
                val idx = indeks(arah, garis, pos)
                if (papan[idx] != hasil[pos]) {
                    papan[idx] = hasil[pos]
                    berubah = true
                }
            }
        }
        if (berubah) {
            langkah++
            munculkanUbin()
        }
        return berubah
    }

    private fun munculkanUbin() {
        val kosong = (0..15).filter { papan[it] == 0 }
        if (kosong.isEmpty()) return
        val acak = Random(com.pla.game.common.seed.InstallSeed.mix(14L, level, langkah.toLong()))
        val pos = kosong[acak.nextInt(kosong.size)]
        papan[pos] = if (acak.nextInt(10) == 0) 4 else 2
    }

    fun ubinTerbesar(): Int = papan.max()

    fun targetTercapai(): Boolean = skor >= Geser2048Level.targetSkor(level)

    /** Masih ada geseran yang mungkin: ada sel kosong atau pasangan sama bersebelahan. */
    fun masihBisaGeser(): Boolean {
        if (papan.any { it == 0 }) return true
        for (r in 0..3) for (c in 0..3) {
            val v = papan[r * 4 + c]
            if (c < 3 && papan[r * 4 + c + 1] == v) return true
            if (r < 3 && papan[(r + 1) * 4 + c] == v) return true
        }
        return false
    }

    fun deskripsiBaris(): String = (0..3).joinToString(". ") { r ->
        "Baris ${r + 1}: " + (0..3).joinToString(", ") { c ->
            val v = papan[r * 4 + c]
            if (v == 0) "kosong" else v.toString()
        }
    }
}
