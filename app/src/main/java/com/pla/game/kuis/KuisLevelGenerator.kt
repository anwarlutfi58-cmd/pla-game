package com.pla.game.kuis

import kotlin.random.Random

/**
 * Pembangkit soal Kuis per level: satu level berisi [SOAL_PER_LEVEL] soal —
 * sebagian dari bank tertulis (KuisData, tanpa pengulangan dalam satu
 * level) dan sebagian soal hitungan yang angkanya dihasilkan dari benih
 * level. Deterministik dari nomor level, dan deskriptor level 1..1000
 * semuanya berbeda (dibuktikan LevelUniquenessTest).
 */
object KuisLevelGenerator {
    const val SOAL_PER_LEVEL = 5
    private const val SOAL_HITUNGAN = 2

    fun soalUntukLevel(level: Int): List<KuisSoal> {
        val rng = Random(level * 31_337L + 7L)
        val bank = KuisData.soal
        val dariBank = bank.indices.shuffled(rng).take(SOAL_PER_LEVEL - SOAL_HITUNGAN).map { bank[it] }
        val hitungan = (0 until SOAL_HITUNGAN).map { soalHitungan(level, rng) }
        return (dariBank + hitungan).shuffled(rng)
    }

    private fun soalHitungan(level: Int, rng: Random): KuisSoal {
        return if (rng.nextBoolean()) {
            val batas = 20 + level
            val a = rng.nextInt(2, batas)
            val b = rng.nextInt(2, batas)
            val benar = a + b
            buatSoalAngka("Hasil dari $a ditambah $b adalah?", benar, rng)
        } else {
            val a = rng.nextInt(2, 13)
            val b = rng.nextInt(2, 4 + level / 40)
            val benar = a * b
            buatSoalAngka("Hasil dari $a dikali $b adalah?", benar, rng)
        }
    }

    private fun buatSoalAngka(pertanyaan: String, benar: Int, rng: Random): KuisSoal {
        val pengecoh = mutableSetOf<Int>()
        while (pengecoh.size < 3) {
            val calon = benar + rng.nextInt(-12, 13)
            if (calon != benar && calon > 0) pengecoh.add(calon)
        }
        val pilihan = (listOf(benar) + pengecoh.toList()).shuffled(rng).map { it.toString() }
        return KuisSoal(pertanyaan, pilihan, pilihan.indexOf(benar.toString()))
    }

    /** Deskriptor unik konten satu level. */
    fun deskriptor(level: Int): String =
        soalUntukLevel(level).joinToString("||") { soal ->
            soal.pertanyaan + ">>" + soal.pilihan.joinToString("|") + ">>" + soal.jawabanBenar
        }
}
