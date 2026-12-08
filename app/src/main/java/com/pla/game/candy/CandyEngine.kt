package com.pla.game.candy

import kotlin.random.Random

/**
 * Logika Candy saja (match-3): tukar dua permen bersebelahan, baris tiga
 * atau lebih permen sejenis hilang, permen di atasnya jatuh dan permen
 * baru masuk dari atas, berantai bila cocok baru terbentuk. Murni Kotlin
 * tanpa dependensi Android, jadi bisa diuji unit tanpa emulator.
 *
 * Papan disimpan baris-per-baris: papan[baris][kolom], nilai 0..5 untuk
 * enam jenis permen, -1 hanya sesaat saat sel sedang dikosongkan.
 */
class CandyEngine {

    var level = 1; private set
    var target = 0; private set
    var skor = 0; private set
    var langkahTersisa = 0; private set
    var papan: Array<IntArray> = Array(UKURAN) { IntArray(UKURAN) }; private set
    var selesai = false; private set
    var menang = false; private set

    private var rng = Random(0)

    fun mulai(levelBaru: Int) {
        level = levelBaru
        target = CandyLevel.targetSkor(level)
        skor = 0
        langkahTersisa = CandyLevel.langkah(level)
        papan = CandyLevel.papanAwal(level)
        rng = Random(level * 10_007L + 29L)
        selesai = false
        menang = false
    }

    fun namaJenis(jenis: Int): String = when (jenis) {
        0 -> "merah"
        1 -> "kuning"
        2 -> "hijau"
        3 -> "biru"
        4 -> "ungu"
        else -> "oranye"
    }

    fun bintang(): Int = CandyLevel.bintang(skor, level)

    fun posisi(baris: Int, kolom: Int): Int = baris * UKURAN + kolom
    fun barisDari(posisi: Int): Int = posisi / UKURAN
    fun kolomDari(posisi: Int): Int = posisi % UKURAN

    fun bersebelahan(a: Int, b: Int): Boolean {
        val ba = barisDari(a); val ka = kolomDari(a)
        val bb = barisDari(b); val kb = kolomDari(b)
        return (ba == bb && kotlin.math.abs(ka - kb) == 1) ||
            (ka == kb && kotlin.math.abs(ba - bb) == 1)
    }

    /**
     * Tukar dua posisi. Mengembalikan jumlah permen yang hilang bila tukar
     * sah dan membentuk cocok, atau -1 bila tidak bersebelahan, level sudah
     * selesai, atau tukar tidak membentuk baris cocok (papan dikembalikan).
     * Tukar yang sah memakai satu langkah.
     */
    fun tukar(a: Int, b: Int): Int {
        if (selesai) return -1
        if (!bersebelahan(a, b)) return -1
        tukarSel(a, b)
        if (cariCocokPada(papan).isEmpty()) {
            tukarSel(a, b)
            return -1
        }
        langkahTersisa--
        var totalHilang = 0
        var ronde = 0
        while (true) {
            val cocok = cariCocokPada(papan)
            if (cocok.isEmpty()) break
            totalHilang += cocok.size
            skor += cocok.size * (10 + 5 * ronde)
            for ((baris, kolom) in cocok) papan[baris][kolom] = -1
            jatuhkan()
            ronde++
        }
        if (!adaLangkahPada(papan)) acakUlang()
        if (skor >= target) {
            selesai = true
            menang = true
        } else if (langkahTersisa <= 0) {
            selesai = true
            menang = false
        }
        return totalHilang
    }

    fun adaLangkah(): Boolean = adaLangkahPada(papan)

    private fun tukarSel(a: Int, b: Int) {
        val ba = barisDari(a); val ka = kolomDari(a)
        val bb = barisDari(b); val kb = kolomDari(b)
        val tmp = papan[ba][ka]
        papan[ba][ka] = papan[bb][kb]
        papan[bb][kb] = tmp
    }

    /** Permen di atas jatuh mengisi sel kosong; sel paling atas diisi permen baru. */
    private fun jatuhkan() {
        for (kolom in 0 until UKURAN) {
            var tulis = UKURAN - 1
            for (baris in UKURAN - 1 downTo 0) {
                if (papan[baris][kolom] != -1) {
                    papan[tulis][kolom] = papan[baris][kolom]
                    tulis--
                }
            }
            while (tulis >= 0) {
                papan[tulis][kolom] = rng.nextInt(JENIS)
                tulis--
            }
        }
    }

    /** Acak ulang isi papan bila sudah tidak ada langkah sah, sampai ada lagi. */
    private fun acakUlang() {
        val isi = papan.flatMap { it.toList() }.filter { it >= 0 }.toMutableList()
        repeat(200) {
            isi.shuffle(rng)
            var i = 0
            for (baris in 0 until UKURAN) {
                for (kolom in 0 until UKURAN) papan[baris][kolom] = isi[i++]
            }
            if (cariCocokPada(papan).isEmpty() && adaLangkahPada(papan)) return
        }
        papan = CandyLevel.papanAwal(level)
    }

    companion object {
        const val UKURAN = CandyLevel.UKURAN
        const val JENIS = CandyLevel.JENIS

        /** Semua sel yang masuk baris cocok (tiga atau lebih sejenis mendatar/menurun). */
        fun cariCocokPada(papan: Array<IntArray>): Set<Pair<Int, Int>> {
            val hasil = mutableSetOf<Pair<Int, Int>>()
            for (baris in 0 until UKURAN) {
                var awal = 0
                while (awal < UKURAN) {
                    val jenis = papan[baris][awal]
                    var akhir = awal + 1
                    while (akhir < UKURAN && papan[baris][akhir] == jenis) akhir++
                    if (jenis >= 0 && akhir - awal >= 3) {
                        for (kolom in awal until akhir) hasil.add(baris to kolom)
                    }
                    awal = akhir
                }
            }
            for (kolom in 0 until UKURAN) {
                var awal = 0
                while (awal < UKURAN) {
                    val jenis = papan[awal][kolom]
                    var akhir = awal + 1
                    while (akhir < UKURAN && papan[akhir][kolom] == jenis) akhir++
                    if (jenis >= 0 && akhir - awal >= 3) {
                        for (baris in awal until akhir) hasil.add(baris to kolom)
                    }
                    awal = akhir
                }
            }
            return hasil
        }

        /** Ada satu tukar bersebelahan yang membentuk baris cocok. */
        fun adaLangkahPada(papan: Array<IntArray>): Boolean {
            for (baris in 0 until UKURAN) {
                for (kolom in 0 until UKURAN) {
                    val tetangga = listOf(baris to kolom + 1, baris + 1 to kolom)
                    for ((b2, k2) in tetangga) {
                        if (b2 >= UKURAN || k2 >= UKURAN) continue
                        val salinan = Array(UKURAN) { papan[it].copyOf() }
                        val tmp = salinan[baris][kolom]
                        salinan[baris][kolom] = salinan[b2][k2]
                        salinan[b2][k2] = tmp
                        if (cariCocokPada(salinan).isNotEmpty()) return true
                    }
                }
            }
            return false
        }
    }
}
