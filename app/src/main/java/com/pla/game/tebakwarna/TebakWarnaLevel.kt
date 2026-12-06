package com.pla.game.tebakwarna

import kotlin.random.Random

/**
 * Penghasil soal Tebak Warna per level: untuk tiap soal, satu warna
 * target dan beberapa ubin pilihan (target + pengecoh) yang urutannya
 * deterministik berbenih (level, soal). Jumlah soal dan ubin naik
 * mengikuti level.
 */
object TebakWarnaLevel {
    fun jumlahSoal(level: Int): Int = 3 + (level - 1) / 150

    fun jumlahUbin(level: Int): Int = 4 + minOf(3, (level - 1) / 300)

    class Soal(val target: TebakWarnaData.Warna, val pilihan: List<TebakWarnaData.Warna>)

    fun soalUntuk(level: Int): List<Soal> {
        val hasil = mutableListOf<Soal>()
        val jumlahUbin = jumlahUbin(level)
        for (s in 0 until jumlahSoal(level)) {
            val acak = Random(level * 51_101L + s * 911L + 7L)
            val target = TebakWarnaData.daftar[acak.nextInt(TebakWarnaData.daftar.size)]
            val pengecoh = TebakWarnaData.daftar.filter { it.nama != target.nama }
                .shuffled(acak).take(jumlahUbin - 1)
            val pilihan = (pengecoh + target).shuffled(acak)
            hasil.add(Soal(target, pilihan))
        }
        return hasil
    }

    fun deskriptor(level: Int): String =
        soalUntuk(level).joinToString(";") { soal ->
            soal.target.nama + ">" + soal.pilihan.joinToString(",") { it.nama }
        }
}
