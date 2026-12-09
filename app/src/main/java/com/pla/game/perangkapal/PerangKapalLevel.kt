package com.pla.game.perangkapal

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil peta kapal Perang Kapal per level: ukuran petak, kapal-
 * kapal (posisi & panjang) ditempatkan deterministik berbenih level
 * tanpa tumpang tindih, dan batas tembakan.
 */
object PerangKapalLevel {
    fun ukuran(level: Int): Int = 6 + minOf(3, (level - 1) / 250)

    fun jumlahKapal(level: Int): Int = 3 + (level - 1) / 250

    fun batasTembakan(level: Int): Int {
        val u = ukuran(level)
        return u * u - 8 - (level - 1) / 100
    }

    /** Daftar kapal: tiap kapal adalah daftar indeks selnya. */
    fun kapalUntuk(level: Int): List<List<Int>> {
        val u = ukuran(level)
        val acak = Random(InstallSeed.mix(21L, level))
        val terpakai = mutableSetOf<Int>()
        val hasil = mutableListOf<List<Int>>()
        var kapalKe = 0
        while (hasil.size < jumlahKapal(level)) {
            val panjang = if (kapalKe % 2 == 0) 3 else 2
            var berhasil = false
            var coba = 0
            while (!berhasil && coba < 300) {
                coba++
                val horizontal = acak.nextBoolean()
                val r = acak.nextInt(u)
                val c = acak.nextInt(u)
                val sel = mutableListOf<Int>()
                var sah = true
                for (k in 0 until panjang) {
                    val nr = if (horizontal) r else r + k
                    val nc = if (horizontal) c + k else c
                    if (nr !in 0 until u || nc !in 0 until u) { sah = false; break }
                    val idx = nr * u + nc
                    if (idx in terpakai) { sah = false; break }
                    sel.add(idx)
                }
                if (sah) {
                    terpakai.addAll(sel)
                    hasil.add(sel)
                    berhasil = true
                }
            }
            kapalKe++
        }
        return hasil
    }

    fun deskriptor(level: Int): String =
        "ukuran=${ukuran(level)};kapal=${kapalUntuk(level).joinToString(";") { it.joinToString(",") }};batas=${batasTembakan(level)}"
}
