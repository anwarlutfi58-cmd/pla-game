package com.pla.game.labirin

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil labirin per level dengan algoritma penelusuran mundur
 * (recursive backtracker) berbenih level: labirin selalu sempurna —
 * setiap sel terhubung dan selalu ada jalan dari awal ke pintu keluar.
 *
 * Dinding disimpan sebagai dua susunan: dindingKanan[r][c] memisahkan
 * sel (r,c) dari sel di kanannya; dindingBawah[r][c] memisahkan dari
 * sel di bawahnya. Tepi luar selalu tertutup kecuali pintu keluar yang
 * adalah sel tujuan itu sendiri.
 */
object LabirinLevel {
    fun ukuran(level: Int): Int = 4 + minOf(4, (level - 1) / 200)

    class Peta(
        val ukuran: Int,
        val dindingKanan: BooleanArray,
        val dindingBawah: BooleanArray,
        /** Indeks sel awal pemain dan sel pintu keluar (baris utama). */
        val awal: Int,
        val tujuan: Int
    )

    /**
     * Pasangan (awal, tujuan) yang dijamin berbeda untuk tiap level dalam
     * satu tingkat ukuran: indeks level di tingkat itu dipetakan suntik ke
     * pasangan sel awal + jarak putar ke sel tujuan. Dengan ini dua level
     * tidak pernah sama persis walau petanya kebetulan mirip.
     */
    fun pasanganAwalTujuan(level: Int): Pair<Int, Int> {
        val n = ukuran(level)
        val sel = n * n
        val indeks = (level - 1) % 200
        val awal = indeks % sel
        val jarak = 1 + (indeks / sel) % (sel - 1)
        return awal to (awal + jarak) % sel
    }

    fun peta(level: Int): Peta {
        val n = ukuran(level)
        val kanan = BooleanArray(n * n) { true }
        val bawah = BooleanArray(n * n) { true }
        val acak = Random(InstallSeed.mix(17L, level))
        val (awal, tujuan) = pasanganAwalTujuan(level)
        val dikunjungi = BooleanArray(n * n)
        val tumpukan = mutableListOf(awal)
        dikunjungi[awal] = true
        while (tumpukan.isNotEmpty()) {
            val kini = tumpukan[tumpukan.size - 1]
            val r = kini / n
            val c = kini % n
            val tetangga = mutableListOf<Int>()
            if (r > 0 && !dikunjungi[kini - n]) tetangga.add(kini - n)
            if (r < n - 1 && !dikunjungi[kini + n]) tetangga.add(kini + n)
            if (c > 0 && !dikunjungi[kini - 1]) tetangga.add(kini - 1)
            if (c < n - 1 && !dikunjungi[kini + 1]) tetangga.add(kini + 1)
            if (tetangga.isEmpty()) {
                tumpukan.removeAt(tumpukan.size - 1)
                continue
            }
            val berikut = tetangga[acak.nextInt(tetangga.size)]
            when (berikut - kini) {
                -n -> bawah[berikut] = false
                n -> bawah[kini] = false
                -1 -> kanan[berikut] = false
                1 -> kanan[kini] = false
            }
            dikunjungi[berikut] = true
            tumpukan.add(berikut)
        }
        return Peta(n, kanan, bawah, awal, tujuan)
    }

    fun deskriptor(level: Int): String {
        val p = peta(level)
        val sb = StringBuilder()
        sb.append("n=").append(p.ukuran).append(";")
        for (b in p.dindingKanan) sb.append(if (b) '1' else '0')
        sb.append(";")
        for (b in p.dindingBawah) sb.append(if (b) '1' else '0')
        sb.append(";awal=").append(p.awal).append(";tujuan=").append(p.tujuan)
        return sb.toString()
    }
}
