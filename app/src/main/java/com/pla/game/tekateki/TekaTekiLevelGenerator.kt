package com.pla.game.tekateki

import kotlin.random.Random

/**
 * Pembangkit soal Teka-Teki per level.
 *
 * Satu level berisi [SOAL_PER_LEVEL] soal. Soal dihasilkan secara
 * deterministik dari (tema, level): benih acak hanya fungsi dari keduanya,
 * jadi level yang sama selalu berisi soal yang sama, dan deskriptor soal
 * untuk level 1..1000 di dalam satu tema semuanya berbeda (dibuktikan oleh
 * uji LevelUniquenessTest: kombinasi butir bank, templat pertanyaan,
 * pengecoh, dan urutan pilihan menghasilkan ruang variasi yang jauh lebih
 * besar dari 1000).
 */
object TekaTekiLevelGenerator {
    const val SOAL_PER_LEVEL = 5

    private fun benih(temaId: String, level: Int): Long =
        level * 1_000_003L + temaId.hashCode().toLong() * 79_193L

    /** Daftar soal untuk satu level pada satu tema. */
    fun soalUntukLevel(temaId: String, level: Int): List<TekaTekiSoal> {
        val rng = Random(benih(temaId, level))
        return if (TekaTekiTema.isKlasik(temaId)) soalKlasik(rng) else soalTema(temaId, rng)
    }

    private fun soalTema(temaId: String, rng: Random): List<TekaTekiSoal> {
        val tema = TekaTekiTema.byId(temaId)
        val bank = tema.bank
        val urutanButir = bank.indices.shuffled(rng)
        val hasil = mutableListOf<TekaTekiSoal>()
        for (q in 0 until SOAL_PER_LEVEL) {
            val butir = bank[urutanButir[q % urutanButir.size]]
            val pengecoh = bank.filter { it != butir }.shuffled(rng).take(3)
            val soal = when (rng.nextInt(3)) {
                0 -> {
                    val pilihan = (listOf(butir.nama) + pengecoh.map { it.nama }).shuffled(rng)
                    TekaTekiSoal(
                        "Teka-teki tema ${tema.nama}. Aku adalah ${tema.sebutan}. Ciriku: ${butir.ciri}. Siapakah aku?",
                        pilihan, pilihan.indexOf(butir.nama),
                        "Jawabannya ${butir.nama}, karena cirinya: ${butir.ciri}."
                    )
                }
                1 -> {
                    val pilihan = (listOf(butir.ciri) + pengecoh.map { it.ciri }).shuffled(rng)
                    TekaTekiSoal(
                        "Teka-teki tema ${tema.nama}. Manakah ciri yang benar untuk ${butir.nama}?",
                        pilihan, pilihan.indexOf(butir.ciri),
                        "Ciri ${butir.nama} adalah: ${butir.ciri}."
                    )
                }
                else -> {
                    val pilihan = (listOf(butir.nama) + pengecoh.map { it.nama }).shuffled(rng)
                    TekaTekiSoal(
                        "Tebak ${tema.sebutan} ini. Ciri khasnya: ${butir.ciri}. Apakah itu?",
                        pilihan, pilihan.indexOf(butir.nama),
                        "Itu adalah ${butir.nama}: ${butir.ciri}."
                    )
                }
            }
            hasil.add(soal)
        }
        // Satu dari lima soal adalah soal bergambar ("Tebak Gambar") bila
        // tema ini punya bank gambar: posisinya ditentukan benih level ini.
        if (tema.gambar.isNotEmpty()) {
            val g = tema.gambar[rng.nextInt(tema.gambar.size)]
            val pilihanG = (listOf(g.jawaban) + g.pengecoh).shuffled(rng)
            val soalGambar = TekaTekiSoal(
                "Gambar apakah ini?",
                pilihanG, pilihanG.indexOf(g.jawaban),
                "Jawabannya ${g.jawaban}. Petunjuknya: ${g.petunjuk}.",
                gambar = g.gambar,
                petunjukGambar = g.petunjuk
            )
            hasil[rng.nextInt(SOAL_PER_LEVEL)] = soalGambar
        }
        return hasil
    }

    private fun soalKlasik(rng: Random): List<TekaTekiSoal> {
        val sumber = TekaTekiData.soal
        val urutan = sumber.indices.shuffled(rng).take(SOAL_PER_LEVEL)
        return urutan.map { idx ->
            val asli = sumber[idx]
            val jawaban = asli.pilihan[asli.jawabanBenar]
            val pilihan = asli.pilihan.shuffled(rng)
            TekaTekiSoal(asli.pertanyaan, pilihan, pilihan.indexOf(jawaban), asli.penjelasan)
        }
    }

    /** Deskriptor unik konten satu level: gabungan semua soal, pilihannya, dan id gambarnya. */
    fun deskriptor(temaId: String, level: Int): String =
        soalUntukLevel(temaId, level).joinToString("||") { soal ->
            soal.pertanyaan + ">>" + soal.pilihan.joinToString("|") + ">>" + soal.jawabanBenar + ">>" + (soal.gambar ?: "")
        }
}
