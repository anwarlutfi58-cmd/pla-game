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
}
