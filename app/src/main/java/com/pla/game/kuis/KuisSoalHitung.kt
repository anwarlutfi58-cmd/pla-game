package com.pla.game.kuis

import kotlin.random.Random

/**
 * Keluarga soal hitungan Kuis yang dibangkitkan kombinatorial dari
 * parameter: tiap pasangan parameter yang berbeda adalah soal yang
 * berbeda, jadi ruang soal keluarga ini besar dan terhitung persis.
 *
 * Daftar dibangun sekali (lazy) dengan urutan deterministik; pengecoh
 * tiap soal diturunkan dari indeks soalnya sendiri, jadi daftar yang
 * sama selalu terbentuk di semua perangkat. Keunikan perjalanan dijaga
 * oleh dek di [KuisLevelGenerator], bukan oleh daftar ini.
 *
 * Ukuran keluarga (terverifikasi uji NoRepeatAuditTest):
 * tambah 1500, kurang 1300, kali 846, bagi 940, kuadrat 50, akar 50,
 * persen 114, campur 500 — total 5300 soal.
 */
object KuisSoalHitung {

    val semua: List<KuisSoal> by lazy { bangun() }

    private fun bangun(): List<KuisSoal> {
        val hasil = ArrayList<KuisSoal>(5400)

        // Penjumlahan: pasangan (a, b) suntik dari indeks 0..1499.
        for (i in 0 until 1500) {
            val blok = i / 460
            val a = 23 + (i % 460)
            val b = 37 + ((i % 460) + blok * 151) % 430
            hasil.add(angka("Hasil dari $a ditambah $b adalah?", a + b, i))
        }
        // Pengurangan: a selalu lebih besar dari b, pasangan suntik.
        for (i in 0 until 1300) {
            val blok = i / 430
            val a = 210 + (i % 430)
            val b = 25 + ((i % 430) + blok * 97) % 160
            hasil.add(angka("Hasil dari $a dikurang $b adalah?", a - b, 2000 + i))
        }
        // Perkalian: kisi penuh a 6..99 kali b 4..12.
        var idx = 0
        for (a in 6..99) {
            for (b in 4..12) {
                hasil.add(angka("Hasil dari $a dikali $b adalah?", a * b, 4000 + idx))
                idx++
            }
        }
        // Pembagian bulat: pembagi 3..12, hasil 6..99.
        idx = 0
        for (b in 3..12) {
            for (h in 6..99) {
                hasil.add(angka("Hasil dari ${b * h} dibagi $b adalah?", h, 6000 + idx))
                idx++
            }
        }
        // Kuadrat dan akar kuadrat 11..60.
        for (n in 11..60) {
            hasil.add(angka("Hasil dari $n pangkat dua adalah?", n * n, 8000 + n))
            hasil.add(angka("Akar kuadrat dari ${n * n} adalah?", n, 9000 + n))
        }
        // Persen dari bilangan bulat (hasil selalu bulat).
        idx = 0
        for (p in listOf(5, 10, 20, 25, 50, 75)) {
            for (dasar in 40..400 step 20) {
                hasil.add(angka("Hasil dari $p persen dari $dasar adalah?", dasar * p / 100, 10000 + idx))
                idx++
            }
        }
        // Campuran tambah-kurang tiga angka: pasangan suntik dari indeks.
        for (i in 0 until 500) {
            val a = 45 + (i % 210)
            val b = 18 + ((i * 7) % 120)
            val c = 9 + ((i * 13) % 80)
            hasil.add(angka("Hasil dari $a ditambah $b dikurang $c adalah?", a + b - c, 12000 + i))
        }
        return hasil
    }

    /** Buat soal angka dengan tiga pengecoh deterministik dari [benih]. */
    private fun angka(pertanyaan: String, benar: Int, benih: Int): KuisSoal {
        val rng = Random(benih * 2654435761L + 97L)
        val pengecoh = mutableSetOf<Int>()
        var jaga = 0
        while (pengecoh.size < 3 && jaga < 60) {
            jaga++
            val jarak = rng.nextInt(1, 16) * if (rng.nextBoolean()) 1 else -1
            val calon = benar + jarak
            if (calon != benar && calon > 0) pengecoh.add(calon)
        }
        var tambahan = 17
        while (pengecoh.size < 3) {
            val calon = benar + tambahan
            if (calon != benar && calon > 0) pengecoh.add(calon)
            tambahan += 6
        }
        val pilihan = (listOf(benar) + pengecoh.toList()).shuffled(rng).map { it.toString() }
        return KuisSoal(pertanyaan, pilihan, pilihan.indexOf(benar.toString()))
    }
}
