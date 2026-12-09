package com.pla.game.susunkata

import com.pla.game.common.level.JourneyDeck
import com.pla.game.common.seed.InstallSeed
import com.pla.game.tebakkata.KataTebakan
import com.pla.game.tebakkata.TebakKataData
import kotlin.random.Random

/**
 * Penghasil soal Susun Kata per level: kata-kata dari bank Tebak Kata
 * (dipakai ulang, tidak diubah) yang panjangnya 5..9 huruf, beserta
 * acakan huruf deterministik berbenih level yang tidak sama dengan
 * kata aslinya.
 */
object SusunKataLevel {
    val bankCocok: List<KataTebakan> by lazy {
        TebakKataData.bank.filter { k ->
            val kata = k.kata
            kata.all { it.isLetter() } && kata.length in 5..9
        }
    }

    fun jumlahSoal(level: Int): Int = 3 + (level - 1) / 150

    class Soal(val kata: KataTebakan, val acakan: String)

    fun acakKata(kata: String, benih: Long): String {
        if (kata.toSet().size < 2) return kata
        val acak = Random(benih)
        var hasil = kata
        var coba = 0
        while (hasil.equals(kata, ignoreCase = true) && coba < 30) {
            hasil = kata.toList().shuffled(acak).joinToString("")
            coba++
        }
        return hasil
    }

    /** Jumlah soal yang sudah disajikan sebelum [level] (indeks perjalanan global). */
    fun tersajiSebelum(level: Int): Int {
        var total = 0
        for (l in 1 until level) total += jumlahSoal(l)
        return total
    }

    /** Banyaknya susunan huruf berbeda (permutasi unik) dari satu kata. */
    fun jumlahSusunanUnik(kata: String): Long {
        val frekuensi = kata.groupingBy { it }.eachCount().values
        return multinomial(kata.length, frekuensi)
    }

    private fun multinomial(n: Int, frekuensi: Collection<Int>): Long {
        var hasil = faktorial(n)
        for (f in frekuensi) hasil /= faktorial(f)
        return hasil
    }

    private fun faktorial(n: Int): Long {
        var hasil = 1L
        for (i in 2..n) hasil *= i
        return hasil
    }

    /**
     * Susunan huruf berbeda ke-[k] (urutan leksikografis atas huruf
     * kata, huruf ganda dihitung sekali) — unranking permutasi unik,
     * jadi dua nilai k berbeda selalu memberi susunan berbeda selama
     * k < [jumlahSusunanUnik].
     */
    fun susunanKe(kata: String, k: Long): String {
        val sisa = kata.groupingBy { it }.eachCount().toMutableMap()
        val hasil = StringBuilder()
        var indeks = k
        for (posisi in kata.indices) {
            for (huruf in sisa.keys.sorted()) {
                if (sisa[huruf] == 0) continue
                sisa[huruf] = sisa[huruf]!! - 1
                val cara = multinomial(kata.length - posisi - 1, sisa.values.filter { it > 0 })
                if (indeks < cara) {
                    hasil.append(huruf)
                    break
                }
                indeks -= cara
                sisa[huruf] = sisa[huruf]!! + 1
            }
        }
        return hasil.toString()
    }

    /** Peringkat (indeks leksikografis) susunan [kata] di antara semua susunan unik huruf-hurufnya sendiri. */
    fun peringkatSusunan(kata: String): Long {
        val sisa = kata.groupingBy { it }.eachCount().toMutableMap()
        var peringkat = 0L
        for (posisi in kata.indices) {
            val hurufKini = kata[posisi]
            for (huruf in sisa.keys.sorted()) {
                if (huruf >= hurufKini) break
                if (sisa[huruf] == 0) continue
                sisa[huruf] = sisa[huruf]!! - 1
                peringkat += multinomial(kata.length - posisi - 1, sisa.values.filter { it > 0 })
                sisa[huruf] = sisa[huruf]!! + 1
            }
            sisa[hurufKini] = sisa[hurufKini]!! - 1
        }
        return peringkat
    }

    /**
     * Acakan untuk sajian kata pada putaran bank ke-[siklus]. Susunan
     * dipilih dari daftar susunan unik TANPA kata aslinya: siklus
     * memetakan satu-satu ke susunan bukan-asli (indeks digeser
     * melewati peringkat kata asli), jadi dua siklus berbeda dalam
     * jangkauan daftar itu tidak pernah menghasilkan acakan yang sama.
     * Bila siklus melampaui daftar, susunan diputar per putaran ekstra.
     * Hasil tidak pernah sama dengan kata aslinya.
     */
    fun acakanUntukSiklus(kata: String, siklus: Long): String {
        val total = jumlahSusunanUnik(kata)
        if (total <= 2L) return acakKata(kata, InstallSeed.mix(GAME_ID, 0, siklus))
        val peringkatKata = peringkatSusunan(kata)
        val ruang = total - 1
        val dalamDaftar = siklus % ruang
        val indeksDasar = if (dalamDaftar < peringkatKata) dalamDaftar else dalamDaftar + 1
        val dasar = susunanKe(kata, indeksDasar)
        val putaran = ((siklus / ruang) % kata.length).toInt()
        var kandidat = if (putaran == 0) dasar else dasar.drop(putaran) + dasar.take(putaran)
        if (kandidat.equals(kata, ignoreCase = true)) {
            val putar2 = (putaran + 1) % kata.length
            kandidat = dasar.drop(putar2) + dasar.take(putar2)
            if (kandidat.equals(kata, ignoreCase = true)) {
                kandidat = acakKata(kata, InstallSeed.mix(GAME_ID, 0, siklus))
            }
        }
        return kandidat
    }

    /**
     * Soal untuk satu level diambil dari DEK PERJALANAN atas bank kata:
     * sajian global ke-g memakai kata bankCocok[permutasi[g]] (permutasi
     * berbenih pemasangan), jadi kata tidak berulang sebelum bank habis
     * dan urutannya khas perangkat ini. Kata yang tampil lagi pada
     * putaran bank berikutnya membawa susunan huruf BERBEDA yang
     * dijamin oleh unranking permutasi unik per putaran (bukan sekadar
     * benih acak), jadi soalnya tidak pernah sama persis.
     */
    fun soalUntuk(level: Int): List<Soal> {
        val jumlah = jumlahSoal(level)
        val permutasi = JourneyDeck.permutasi(bankCocok.size, GAME_ID)
        val awal = tersajiSebelum(level)
        return (0 until jumlah).map { i ->
            val g = awal + i
            val kata = bankCocok[permutasi[g % bankCocok.size]]
            val siklus = (g / bankCocok.size).toLong()
            Soal(kata, acakanUntukSiklus(kata.kata, siklus))
        }
    }

    private const val GAME_ID = 20L

    fun deskriptor(level: Int): String =
        soalUntuk(level).joinToString(";") { "${it.kata.kata}=${it.acakan}" }
}
