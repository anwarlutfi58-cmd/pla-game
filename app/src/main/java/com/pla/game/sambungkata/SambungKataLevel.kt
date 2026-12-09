package com.pla.game.sambungkata

import com.pla.game.common.seed.InstallSeed
import com.pla.game.tebakkata.TebakKataData
import kotlin.random.Random

/**
 * Penghasil rantai Sambung Kata per level dari bank kata Tebak Kata
 * (dipakai ulang, tidak diubah): kata-kata tunggal dari bank disusun
 * menjadi rantai yang huruf awal tiap katanya sama dengan huruf akhir
 * kata sebelumnya. Deterministik berbenih level.
 */
object SambungKataLevel {
    private const val GAME_ID = 19L
    /** Kata-kata tunggal yang bisa dipakai (tanpa spasi/tanda hubung). */
    val kataTunggal: List<String> by lazy {
        TebakKataData.bank.map { it.kata }.filter { k ->
            k.length >= 3 && k.all { it.isLetter() }
        }.map { it.lowercase() }.distinct()
    }

    fun panjangTarget(level: Int): Int = 4 + (level - 1) / 100

    /** Rantai kata untuk level ini: indeks 0 kata awal, sisanya jawaban berurutan. */
    fun rantai(level: Int): List<String> {
        val target = panjangTarget(level)
                val menurutAwal = kataTunggal.groupBy { it.first() }
        var percobaan = 0
        while (true) {
            percobaan++
            val benih = Random(InstallSeed.mix(GAME_ID, level, percobaan.toLong()))
            val hasil = mutableListOf<String>()
            hasil.add(kataTunggal[benih.nextInt(kataTunggal.size)])
            while (hasil.size < target) {
                val huruf = hasil.last().last()
                val kandidat = (menurutAwal[huruf] ?: emptyList()).filter { it !in hasil }
                if (kandidat.isEmpty()) break
                hasil.add(kandidat[benih.nextInt(kandidat.size)])
            }
            if (hasil.size >= target) return hasil
            if (percobaan > 60) return hasil
        }
    }

    /** Tiga kata pengecoh untuk satu langkah: huruf awalnya TIDAK cocok. */
    fun pengecoh(level: Int, langkah: Int, hurufBenar: Char, jawaban: String): List<String> {
        val acak = Random(InstallSeed.mix(GAME_ID, level, 10_000L + langkah))
        val hasil = mutableListOf<String>()
        val kandidat = kataTunggal.filter { it.first() != hurufBenar && it != jawaban }.shuffled(acak)
        for (k in kandidat) {
            if (hasil.size >= 3) break
            hasil.add(k)
        }
        return hasil
    }

    fun deskriptor(level: Int): String = rantai(level).joinToString(">")
}
