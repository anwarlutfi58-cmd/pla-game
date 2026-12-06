package com.pla.game.susunkata

import com.pla.game.tebakkata.KataTebakan
import com.pla.game.tebakkata.TebakKataData
import kotlin.random.Random

/**
 * Penghasil soal Susun Kata per level: kata-kata dari bank Tebak Kata
 * (dipakai ulang, tidak diubah) yang panjangnya 5..9 huruf, beserta
 * acakan huruf deterministik berbenih level yang tidak sama dengan
 * kata aslinya.
 */
object SusunKataLevel {
    val bankCocok: List<KataTebakan> by lazy {
        TebakKataData.bank.filter { k ->
            val kata = k.kata
            kata.all { it.isLetter() } && kata.length in 5..9
        }
    }

    fun jumlahSoal(level: Int): Int = 3 + (level - 1) / 150

    class Soal(val kata: KataTebakan, val acakan: String)

    fun acakKata(kata: String, benih: Long): String {
        if (kata.toSet().size < 2) return kata
        val acak = Random(benih)
        var hasil = kata
        var coba = 0
        while (hasil.equals(kata, ignoreCase = true) && coba < 30) {
            hasil = kata.toList().shuffled(acak).joinToString("")
            coba++
        }
        return hasil
    }

    fun soalUntuk(level: Int): List<Soal> {
        val jumlah = jumlahSoal(level)
        val acak = Random(level * 19_933L + 29L)
        val indeks = bankCocok.indices.shuffled(acak).take(jumlah)
        return indeks.mapIndexed { i, idx ->
            val kata = bankCocok[idx]
            Soal(kata, acakKata(kata.kata, level * 1_000L + i * 37L + 1L))
        }
    }

    fun deskriptor(level: Int): String =
        soalUntuk(level).joinToString(";") { "${it.kata.kata}=${it.acakan}" }
}
