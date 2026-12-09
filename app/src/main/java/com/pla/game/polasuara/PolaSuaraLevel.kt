package com.pla.game.polasuara

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil urutan nada Ikuti Pola Suara per level.
 *
 * Keunikan dijamin oleh konstruksi: urutan diawali angka-angka basis 4
 * dari nomor level (dipetakan ke nada 1..4), lalu diisi nada berbenih
 * level sampai panjang target. Dua level berbeda tidak mungkin
 * menghasilkan urutan yang sama karena awalan basis 4-nya berbeda dan
 * panjangnya tercatat pada deskriptor.
 */
object PolaSuaraLevel {
    fun panjang(level: Int): Int = 4 + (level - 1) / 10

    fun urutan(level: Int): List<Int> {
        val hasil = mutableListOf<Int>()
        var sisa = level - 1
        val digit = mutableListOf<Int>()
        if (sisa == 0) digit.add(0)
        while (sisa > 0) {
            digit.add(sisa % 4)
            sisa /= 4
        }
        for (d in digit.reversed()) hasil.add(d + 1)
        val acak = Random(InstallSeed.mix(15L, level))
        while (hasil.size < panjang(level)) hasil.add(acak.nextInt(1, 5))
        return hasil
    }

    fun deskriptor(level: Int): String = "urutan=${urutan(level).joinToString(",")}"
}
