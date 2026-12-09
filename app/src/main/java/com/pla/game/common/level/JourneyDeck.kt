package com.pla.game.common.level

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Dek perjalanan: permutasi deterministik atas ruang unit (indeks
 * 0..ukuran-1) yang dibangkitkan dari benih pemasangan + id permainan.
 *
 * Unit ke-n dalam perjalanan seorang pemain (n berjalan 0, 1, 2, …
 * lintas level 1..1000) adalah permutasi[n]. Karena permutasi adalah
 * pemetaan satu-satu, unit TIDAK pernah berulang sebelum seluruh ruang
 * habis — inilah pengambilan "tanpa pengembalian" lintas perjalanan.
 * Permutasi yang sama bisa diregenerasi kapan pun dari benih yang sama,
 * jadi tidak ada daftar besar yang harus disimpan di perangkat.
 */
object JourneyDeck {

    /** Permutasi lengkap atas 0..ukuran-1 untuk (permainan, subRuang). */
    fun permutasi(ukuran: Int, gameId: Long, subRuang: Long = 0L): List<Int> {
        if (ukuran <= 0) return emptyList()
        val benih = InstallSeed.mix(gameId, 0, subRuang xor (ukuran.toLong() * 0x2545F4914F6CDD1DuL.toLong()))
        return (0 until ukuran).shuffled(Random(benih))
    }

    /**
     * Indeks unit untuk sajian ke-[urutan] (0-based) dalam perjalanan.
     * Memerlukan urutan < ukuran agar jaminan tanpa pengulangan berlaku;
     * pemanggil yang ruangnya lebih kecil dari kebutuhan perjalanan harus
     * menangani siklusnya sendiri secara eksplisit.
     */
    fun indeksKe(ukuran: Int, gameId: Long, urutan: Int, subRuang: Long = 0L): Int {
        require(urutan in 0 until ukuran) {
            "Urutan sajian $urutan di luar ruang $ukuran untuk game $gameId"
        }
        return permutasi(ukuran, gameId, subRuang)[urutan]
    }

    /**
     * Pemetaan satu-satu (bijektif) urutan -> indeks unit TANPA
     * membangun daftar permutasi: jaringan Feistel berbenih pemasangan
     * atas bit-bit indeks, dengan cycle-walking untuk ukuran yang
     * bukan pangkat dua. Cocok untuk ruang besar (ratusan ribu sampai
     * jutaan) yang terlalu berat diacak sebagai daftar. Sifatnya sama
     * seperti [permutasi]: urutan berbeda selalu memberi indeks
     * berbeda, dan urutannya khas benih pemasangan.
     */
    fun petaBijektif(ukuran: Long, gameId: Long, subRuang: Long = 0L, urutan: Long): Long {
        require(ukuran in 1 until (1L shl 62)) { "Ukuran ruang tidak didukung: $ukuran" }
        require(urutan in 0 until ukuran) { "Urutan $urutan di luar ruang $ukuran" }
        if (ukuran == 1L) return 0L
        var bits = 1
        while ((1L shl bits) < ukuran) bits++
        if (bits % 2 == 1) bits++
        val half = bits / 2
        val masker = (1L shl half) - 1
        fun sekali(x: Long): Long {
            var l = (x shr half) and masker
            var r = x and masker
            for (ronde in 0 until 8) {
                val kunci = InstallSeed.mix(gameId, 5_000 + ronde, subRuang)
                val f = InstallSeed.mix(kunci, r.toInt(), ronde.toLong()) and masker
                val baru = l xor f
                l = r
                r = baru
            }
            return (l shl half) or r
        }
        var y = sekali(urutan)
        while (y >= ukuran) y = sekali(y)
        return y
    }
}
