package com.pla.game.kuis

import com.pla.game.common.level.JourneyDeck
import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Pembangkit soal Kuis per level memakai DEK PERJALANAN: perjalanan
 * satu pemain dari level 1 sampai 1000 menyajikan
 * [SOAL_PER_LEVEL] x 1000 = 5000 soal yang diambil berurutan dari satu
 * permutasi atas seluruh ruang soal [KuisBank] (permutasi dibangkitkan
 * dari benih pemasangan, jadi urutannya khas perangkat ini).
 *
 * Akibatnya: (1) dalam satu pemain tidak ada soal yang berulang sebelum
 * ruang soal habis — kapasitas ruang terverifikasi >= 5000; (2) antar
 * pemain, soal level 1 pun sudah berbeda karena benihnya berbeda.
 */
object KuisLevelGenerator {
    const val SOAL_PER_LEVEL = 5
    private const val GAME_ID = 8L

    fun soalUntukLevel(level: Int): List<KuisSoal> {
        val ruang = KuisBank.ruang()
        val permutasi = JourneyDeck.permutasi(ruang.size, GAME_ID)
        val awal = (level - 1) * SOAL_PER_LEVEL
        return (0 until SOAL_PER_LEVEL).map { i ->
            val urutan = awal + i
            val indeks = if (urutan < ruang.size) {
                permutasi[urutan]
            } else {
                // Hanya tercapai bila ruang < 5000 (gudang TXT belum
                // dimuat): putaran kedua memakai sub-ruang berbeda.
                JourneyDeck.indeksKe(ruang.size, GAME_ID, urutan % ruang.size, subRuang = 1L + urutan / ruang.size)
            }
            val asal = ruang[indeks]
            // Urutan pilihan diacak per sajian agar posisi jawaban benar
            // tidak berpola; identitas soal (pertanyaannya) tidak berubah.
            val rng = Random(InstallSeed.mix(GAME_ID, level, i.toLong()))
            val pilihan = asal.pilihan.shuffled(rng)
            KuisSoal(asal.pertanyaan, pilihan, pilihan.indexOf(asal.pilihan[asal.jawabanBenar]))
        }
    }

    /** Deskriptor unik konten satu level. */
    fun deskriptor(level: Int): String =
        soalUntukLevel(level).joinToString("||") { soal ->
            soal.pertanyaan + ">>" + soal.pilihan.joinToString("|") + ">>" + soal.jawabanBenar
        }
}
