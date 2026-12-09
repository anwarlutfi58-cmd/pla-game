package com.pla.game.tebakwarna

import com.pla.game.common.level.JourneyDeck
import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Penghasil soal Tebak Warna per level memakai DEK PERJALANAN per
 * tingkat jumlah ubin. Satu soal ditentukan oleh pasangan
 * (warna target, himpunan pengecoh): ruang pasangan untuk u ubin
 * adalah 18 x C(17, u-1) — jauh di atas jumlah soal yang disajikan
 * pada tingkat itu — dan sajian diambil berurutan dari permutasi
 * berbenih pemasangan atas ruang pasangan itu, jadi pasangan
 * (target, pengecoh) TIDAK pernah berulang dalam satu perjalanan.
 * Urutan ubin di layar diacak dari nomor sajian. Warna dasarnya memang
 * hanya 18, jadi satu warna yang sama wajar menjadi target lagi di
 * soal lain — tetapi soalnya (target + pengecoh + susunan) tidak sama.
 */
object TebakWarnaLevel {
    private const val GAME_ID = 23L

    fun jumlahSoal(level: Int): Int = 3 + (level - 1) / 150

    fun jumlahUbin(level: Int): Int = 4 + minOf(3, (level - 1) / 300)

    class Soal(val target: TebakWarnaData.Warna, val pilihan: List<TebakWarnaData.Warna>)

    private fun binom(n: Int, k: Int): Long {
        if (k < 0 || k > n) return 0
        var hasil = 1L
        for (i in 1..k) hasil = hasil * (n - k + i) / i
        return hasil
    }

    /** Ruang pasangan (target, himpunan pengecoh) untuk [u] ubin. */
    fun ruangPasangan(u: Int): Int {
        val n = TebakWarnaData.daftar.size
        return (n * binom(n - 1, u - 1)).toInt()
    }

    /** Unrank kombinasi ke-[idx] (ukuran [k] dari [items], urut naik). */
    private fun unrankKombinasi(items: List<Int>, k: Int, idx: Long): List<Int> {
        var sisa = idx
        val hasil = mutableListOf<Int>()
        var awal = 0
        for (posisi in 0 until k) {
            var c = awal
            while (true) {
                val hitung = binom(items.size - 1 - c, k - posisi - 1)
                if (sisa < hitung) break
                sisa -= hitung
                c++
            }
            hasil.add(items[c])
            awal = c + 1
        }
        return hasil
    }

    /** Indeks sajian global soal ke-[s] pada [level] di dalam tingkat ubinnya. */
    private fun indeksSajian(level: Int, s: Int): Int {
        val tingkatAwal = (level - 1) / 300 * 300 + 1
        var total = 0
        for (l in tingkatAwal until level) total += jumlahSoal(l)
        return total + s
    }

    fun soalUntuk(level: Int): List<Soal> {
        val u = jumlahUbin(level)
        val daftar = TebakWarnaData.daftar
        val ruang = ruangPasangan(u)
        return (0 until jumlahSoal(level)).map { s ->
            val g = indeksSajian(level, s)
            val pasangan = JourneyDeck.petaBijektif(ruang.toLong(), GAME_ID, subRuang = u.toLong(), urutan = (g % ruang).toLong()).toInt()
            val perTarget = binom(daftar.size - 1, u - 1).toInt()
            val targetIdx = pasangan / perTarget
            val comboIdx = (pasangan % perTarget).toLong()
            val kandidat = daftar.indices.filter { it != targetIdx }
            val pengecohIdx = unrankKombinasi(kandidat, u - 1, comboIdx)
            val target = daftar[targetIdx]
            val pengecoh = pengecohIdx.map { daftar[it] }
            val acak = Random(InstallSeed.mix(GAME_ID, level, s.toLong()))
            Soal(target, (pengecoh + target).shuffled(acak))
        }
    }

    fun deskriptor(level: Int): String =
        soalUntuk(level).joinToString(";") { soal ->
            soal.target.nama + ">" + soal.pilihan.joinToString(",") { it.nama }
        }
}
