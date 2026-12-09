package com.pla.game.perangkapal

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil peta kapal Perang Kapal per level: ukuran petak, kapal-
 * kapal (posisi & panjang) ditempatkan deterministik berbenih
 * pemasangan tanpa tumpang tindih, dan batas tembakan.
 *
 * Keunikan antar level dijamin secara konstruktif: susunan mentah
 * berbenih (pemasangan, level) dibandingkan dengan susunan FINAL
 * semua level sebelumnya dalam blok deskriptor yang sama (ukuran dan
 * batas tembakan sama); bila sama, benih digeser percobaan berikutnya
 * sampai berbeda. (Pengundian polos terbukti bisa menghasilkan
 * susunan yang sama di dua level pada sebagian benih.) Hasil akhir
 * disimpan dalam cache proses agar konsisten selama aplikasi berjalan
 * dan tetap deterministik dari (benih pemasangan, level).
 */
object PerangKapalLevel {
    private const val GAME_ID = 21L

    fun ukuran(level: Int): Int = 6 + minOf(3, (level - 1) / 250)

    fun jumlahKapal(level: Int): Int = 3 + (level - 1) / 250

    fun batasTembakan(level: Int): Int {
        val u = ukuran(level)
        return u * u - 8 - (level - 1) / 100
    }

    private val cache = HashMap<Int, List<List<Int>>>()

    /** Daftar kapal final untuk level ini: tiap kapal adalah daftar indeks selnya. */
    fun kapalUntuk(level: Int): List<List<Int>> {
        synchronized(cache) {
            return cache.getOrPut(level) { hitungUnik(level) }
        }
    }

    private fun hitungUnik(level: Int): List<List<Int>> {
        var percobaan = 0
        while (true) {
            val kandidat = mentah(level, percobaan)
            var tabrakan = false
            var prev = level - 1
            while (prev >= 1 && ukuran(prev) == ukuran(level) && batasTembakan(prev) == batasTembakan(level)) {
                if (kapalUntuk(prev) == kandidat) { tabrakan = true; break }
                prev--
            }
            if (!tabrakan) return kandidat
            percobaan++
        }
    }

    /** Susunan mentah satu level dari benih (pemasangan, level, percobaan). */
    private fun mentah(level: Int, percobaan: Int): List<List<Int>> {
        val u = ukuran(level)
        val benih = if (percobaan == 0) {
            InstallSeed.mix(GAME_ID, level)
        } else {
            InstallSeed.mix(GAME_ID, level, 9_000L + percobaan)
        }
        val acak = Random(benih)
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
