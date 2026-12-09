package com.pla.game.tekateki

import com.pla.game.common.level.JourneyDeck
import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Pembangkit soal Teka-Teki per level memakai DEK PERJALANAN per tema.
 *
 * Bank tema = butir tertulis di kode (TekaTekiData<Tema>) + butir gudang
 * TXT (TekaTekiBankTxt, dimuat TekaTekiDataLoader). Dari tiap butir
 * dibentuk INTI soal: kombinasi (butir, bentuk soal, sub-himpunan
 * petunjuk). Bentuk soal: 0 = tebak nama dari petunjuk (sub-himpunan
 * petunjuk bervariasi: lengkap / pasangan / tunggal), 1 = pilih ciri
 * yang benar, 2 = pilih yang BUKAN ciri. Perjalanan satu pemain
 * menyajikan inti berurutan dari satu permutasi berbenih pemasangan,
 * jadi inti tidak berulang sebelum seluruh ruang inti habis; pengecoh
 * dan urutan pilihan diturunkan dari nomor sajian sehingga soal yang
 * tampil (pertanyaan + pilihan) tetap berbeda antar putaran.
 *
 * Satu dari lima soal adalah soal bergambar bila tema punya bank
 * gambar: bank gambar = gambar tertulis (TekaTekiGambar<Tema>) + ruang
 * generatif (TekaTekiGambarGen, 1440 penyajian per tema), juga diambil
 * dari dek perjalanan gambar.
 */
object TekaTekiLevelGenerator {
    const val SOAL_PER_LEVEL = 5
    private const val GAME_ID = 3L
    private const val SET_PER_INTI = 6

    /** Bank efektif satu tema: tertulis + TXT (nama tidak diduplikasi). */
    fun bankUntuk(temaId: String): List<TekaTekiItem> {
        val tema = TekaTekiTema.byId(temaId)
        val namaAda = tema.bank.map { it.nama.lowercase() }.toMutableSet()
        val gabungan = tema.bank.toMutableList()
        for (item in TekaTekiBankTxt.untukTema(temaId)) {
            if (namaAda.add(item.nama.lowercase())) gabungan.add(item)
        }
        return gabungan
    }

    /** Petunjuk-petunjuk satu butir: ciri dipecah pada ';' atau ','. */
    fun petunjukButir(item: TekaTekiItem): List<String> {
        val mentah = if (item.ciri.contains(';')) item.ciri.split(';') else item.ciri.split(',')
        val hasil = mentah.map { it.trim().removePrefix("dan ").trim() }.filter { it.isNotEmpty() }
        return if (hasil.isEmpty()) listOf(item.ciri) else hasil
    }

    /** Sub-himpunan petunjuk untuk bentuk tebak-nama: lengkap, pasangan, tunggal. */
    private fun subHimpunan(petunjuk: List<String>): List<List<String>> {
        val hasil = mutableListOf<List<String>>()
        hasil.add(petunjuk)
        if (petunjuk.size >= 3) {
            for (i in petunjuk.indices) {
                hasil.add(petunjuk.filterIndexed { j, _ -> j != i })
            }
        }
        if (petunjuk.size >= 2) {
            for (s in petunjuk) hasil.add(listOf(s))
        }
        return hasil.distinctBy { it.joinToString("|") }
    }

    private data class Inti(val butir: Int, val bentuk: Int, val varian: Int, val setPengecoh: Int)

    /**
     * Inti soal satu tema. Tiap kombinasi (butir, bentuk, varian)
     * digandakan [SET_PER_INTI] kali menurut set pengecoh: set
     * pengecoh dipilih deterministik dengan memutar daftar butir lain,
     * jadi soal yang tampil (pertanyaan + pilihan) berbeda antar set.
     */
    private fun intiUntuk(bank: List<TekaTekiItem>): List<Inti> {
        val hasil = ArrayList<Inti>()
        bank.forEachIndexed { i, item ->
            val petunjuk = petunjukButir(item)
            val dasar = ArrayList<Inti>()
            for (v in subHimpunan(petunjuk).indices) dasar.add(Inti(i, 0, v, 0))
            for (v in petunjuk.indices) dasar.add(Inti(i, 1, v, 0))
            if (petunjuk.size >= 3) dasar.add(Inti(i, 2, 0, 0))
            for (d in dasar) for (setIdx in 0 until SET_PER_INTI) {
                hasil.add(d.copy(setPengecoh = setIdx))
            }
        }
        return hasil
    }

    /** Kapasitas inti soal teks satu tema (untuk audit & laporan). */
    fun kapasitasTeks(temaId: String): Int = intiUntuk(bankUntuk(temaId)).size

    /** Ruang soal bergambar satu tema: tertulis + generatif. */
    fun ruangGambar(temaId: String): List<TekaTekiGambarSoal> {
        val tema = TekaTekiTema.byId(temaId)
        return tema.gambar + TekaTekiGambarGen.ruangSoal(temaId)
    }

    fun kapasitasGambar(temaId: String): Int = ruangGambar(temaId).size

    fun soalUntukLevel(temaId: String, level: Int): List<TekaTekiSoal> {
        if (TekaTekiTema.isKlasik(temaId)) return soalKlasik(temaId, level)
        val tema = TekaTekiTema.byId(temaId)
        val bank = bankUntuk(temaId)
        val inti = intiUntuk(bank)
        val gambar = ruangGambar(temaId)
        val jumlahTeks = if (gambar.isEmpty()) SOAL_PER_LEVEL else SOAL_PER_LEVEL - 1
        val subTema = temaId.hashCode().toLong()
        val permutasi = JourneyDeck.permutasi(inti.size, GAME_ID, subRuang = subTema)
        val awal = (level - 1) * jumlahTeks
        val hasil = mutableListOf<TekaTekiSoal>()
        for (i in 0 until jumlahTeks) {
            val g = awal + i
            val intiIni = inti[permutasi[g % inti.size]]
            val rng = Random(InstallSeed.mix(GAME_ID, level, 1_000L + i))
            hasil.add(bangunSoal(tema, bank, intiIni, rng))
        }
        if (gambar.isNotEmpty()) {
            val permutasiGambar = JourneyDeck.permutasi(gambar.size, GAME_ID, subRuang = subTema xor 0x51abL)
            val g = gambar[permutasiGambar[(level - 1) % gambar.size]]
            val rng = Random(InstallSeed.mix(GAME_ID, level, 7_777L))
            val pilihan = (listOf(g.jawaban) + g.pengecoh).shuffled(rng)
            val soalGambar = TekaTekiSoal(
                "Gambar apakah ini?",
                pilihan, pilihan.indexOf(g.jawaban),
                "Jawabannya ${g.jawaban}. Petunjuknya: ${g.petunjuk}.",
                gambar = g.gambar,
                petunjukGambar = g.petunjuk
            )
            hasil.add(rng.nextInt(SOAL_PER_LEVEL), soalGambar)
        }
        return hasil
    }

    private fun bangunSoal(
        tema: TekaTekiTemaInfo,
        bank: List<TekaTekiItem>,
        inti: Inti,
        rng: Random
    ): TekaTekiSoal {
        val butir = bank[inti.butir]
        val petunjuk = petunjukButir(butir)
        // Set pengecoh deterministik: putar daftar butir lain menurut
        // nomor butir + set, ambil dari depan. Berbeda antar set inti.
        val lainMentah = bank.indices.filter { it != inti.butir }
        val geser = if (lainMentah.isEmpty()) 0 else
            ((inti.butir * 131 + inti.setPengecoh * 57) % lainMentah.size + lainMentah.size) % lainMentah.size
        val lain = lainMentah.drop(geser) + lainMentah.take(geser)
        return when (inti.bentuk) {
            0 -> {
                val subset = subHimpunan(petunjuk)[inti.varian % subHimpunan(petunjuk).size]
                val teksPetunjuk = subset.joinToString(", ")
                val pengecoh = lain.take(3).map { bank[it].nama }
                val pilihan = (listOf(butir.nama) + pengecoh).shuffled(rng)
                val pertanyaan = if ((inti.varian + inti.setPengecoh) % 2 == 0) {
                    "Teka-teki tema ${tema.nama}. Aku adalah ${tema.sebutan}. Ciriku: $teksPetunjuk. Siapakah aku?"
                } else {
                    "Tebak ${tema.sebutan} ini. Ciri khasnya: $teksPetunjuk. Apakah itu?"
                }
                TekaTekiSoal(pertanyaan, pilihan, pilihan.indexOf(butir.nama),
                    "Jawabannya ${butir.nama}, karena cirinya: ${butir.ciri}.")
            }
            1 -> {
                val benar = petunjuk[inti.varian % petunjuk.size]
                val pengecoh = lain.take(3).map { petunjukButir(bank[it]).first() }
                val pilihan = (listOf(benar) + pengecoh).shuffled(rng)
                val pertanyaan1 = if (inti.setPengecoh % 2 == 0) {
                    "Teka-teki tema ${tema.nama}. Manakah ciri yang benar untuk ${butir.nama}?"
                } else {
                    "Teka-teki tema ${tema.nama}. Ciri manakah yang tepat untuk ${butir.nama}?"
                }
                TekaTekiSoal(
                    pertanyaan1,
                    pilihan, pilihan.indexOf(benar),
                    "Ciri ${butir.nama} adalah: ${butir.ciri}."
                )
            }
            else -> {
                val asing = petunjukButir(bank[lain.first()]).first()
                val sendiri = petunjuk.shuffled(rng).take(3)
                val pilihan = (listOf(asing) + sendiri).shuffled(rng)
                val pertanyaan2 = if (inti.setPengecoh % 2 == 0) {
                    "Teka-teki tema ${tema.nama}. Manakah yang BUKAN ciri ${butir.nama}?"
                } else {
                    "Teka-teki tema ${tema.nama}. Yang manakah yang bukan termasuk ciri ${butir.nama}?"
                }
                TekaTekiSoal(
                    pertanyaan2,
                    pilihan, pilihan.indexOf(asing),
                    "Yang bukan ciri ${butir.nama} adalah \"$asing\". Ciri ${butir.nama}: ${butir.ciri}."
                )
            }
        }
    }

    private fun soalKlasik(temaId: String, level: Int): List<TekaTekiSoal> {
        val rng = Random(InstallSeed.mix(GAME_ID, level, temaId.hashCode().toLong()))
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
