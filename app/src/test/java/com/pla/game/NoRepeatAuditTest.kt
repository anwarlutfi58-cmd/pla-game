package com.pla.game

import com.pla.game.common.seed.InstallSeed
import com.pla.game.kuis.KuisBank
import com.pla.game.kuis.KuisBankTxt
import com.pla.game.kuis.KuisDataLoader
import com.pla.game.kuis.KuisLevelGenerator
import com.pla.game.sambungkata.SambungKataLevel
import com.pla.game.susunkata.SusunKataLevel
import com.pla.game.tebakkata.TebakKataData
import com.pla.game.tebakwarna.TebakWarnaLevel
import com.pla.game.tekateki.TekaTekiBankTxt
import com.pla.game.tekateki.TekaTekiDataLoader
import com.pla.game.tekateki.TekaTekiLevelGenerator
import com.pla.game.tekateki.TekaTekiTema
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

/**
 * Audit anti-pengulangan (standar Lutfi, 9 Des 2026):
 *  (i) satu pemain sampai level 1000 tidak boleh menerima soal/kata
 *      yang sama dua kali (dalam ruang yang memang cukup), dan
 *  (ii) dua pemasangan berbeda (dua benih berbeda) harus menerima
 *      himpunan soal awal yang berbeda.
 * Gudang TXT dimuat dari berkas aset di cakram, sama seperti runtime
 * memuatnya dari AssetManager.
 */
class NoRepeatAuditTest {

    companion object {
        private fun berkasAset(rel: String): File {
            val a = File("src/main/assets/$rel")
            if (a.exists()) return a
            return File("app/src/main/assets/$rel")
        }

        @JvmStatic
        @BeforeClass
        fun muatGudang() {
            KuisBankTxt.isi(KuisDataLoader.bangun { nama ->
                val f = berkasAset("data/kuis/$nama")
                if (f.exists()) f.readLines() else emptyList()
            })
            val perBerkas = HashMap<String, List<String>>()
            val dir = berkasAset("data/tekateki")
            dir.listFiles()?.forEach { f -> perBerkas[f.name] = f.readLines() }
            TekaTekiBankTxt.isi(TekaTekiDataLoader.bangun(perBerkas))
        }

        @JvmStatic
        @AfterClass
        fun resetBenih() {
            // Kembalikan benih ke bawaan agar kelas uji lain di JVM yang
            // sama tidak mewarisi benih uji audit ini.
            InstallSeed.overrideForTest(null)
        }
    }

    @Test
    fun kuisKapasitasCukupDanPerjalanan5000Unik() {
        InstallSeed.overrideForTest(111_222_333L)
        val kapasitas = KuisBank.kapasitas()
        println("Kuis: kapasitas ruang = $kapasitas")
        assertTrue("Kapasitas Kuis harus >= 5000, sekarang $kapasitas", kapasitas >= 5000)
        val terlihat = HashSet<String>()
        var tersaji = 0
        for (level in 1..1000) {
            for (soal in KuisLevelGenerator.soalUntukLevel(level)) {
                tersaji++
                assertTrue("Soal Kuis berulang di level $level: ${soal.pertanyaan}", terlihat.add(soal.pertanyaan))
            }
        }
        assertEquals(5000, tersaji)
        assertEquals(5000, terlihat.size)
    }

    @Test
    fun kuisAntarPemasanganBerbeda() {
        fun awalLevel(): Set<String> {
            val s = HashSet<String>()
            for (level in 1..10) for (soal in KuisLevelGenerator.soalUntukLevel(level)) s.add(soal.pertanyaan)
            return s
        }
        InstallSeed.overrideForTest(111_222_333L)
        val a = awalLevel()
        InstallSeed.overrideForTest(999_888_777L)
        val b = awalLevel()
        assertTrue("Himpunan soal awal Kuis dua pemasangan harus berbeda", a != b)
        InstallSeed.overrideForTest(111_222_333L)
        assertEquals("Benih yang sama harus memberi rangkaian yang sama", a, awalLevel())
    }

    @Test
    fun tekaTekiPerjalananPerTema() {
        InstallSeed.overrideForTest(111_222_333L)
        for (tema in TekaTekiTema.daftar) {
            if (TekaTekiTema.isKlasik(tema.id)) {
                println("TekaTeki klasik: bank inti hanya ${com.pla.game.tekateki.TekaTekiData.soal.size} soal tertulis (dilaporkan apa adanya)")
                continue
            }
            val kapasitasTeks = TekaTekiLevelGenerator.kapasitasTeks(tema.id)
            val kapasitasGambar = TekaTekiLevelGenerator.kapasitasGambar(tema.id)
            val deskriptor = HashSet<String>()
            val gambarTerlihat = HashSet<String>()
            var tersaji = 0
            for (level in 1..1000) {
                for (soal in TekaTekiLevelGenerator.soalUntukLevel(tema.id, level)) {
                    tersaji++
                    val d = soal.pertanyaan + ">>" + soal.pilihan.joinToString("|") + ">>" + (soal.gambar ?: "") + ">>" + (soal.petunjukGambar ?: "")
                    assertTrue("Deskriptor soal Teka-Teki tema ${tema.id} berulang di level $level", deskriptor.add(d))
                    soal.gambar?.let { gambarTerlihat.add(it) }
                }
            }
            assertEquals(5000, tersaji)
            assertEquals("Soal bergambar tema ${tema.id} harus 1000 unik dalam perjalanan", 1000, gambarTerlihat.size)
            println("TekaTeki ${tema.id}: bank=${TekaTekiLevelGenerator.bankUntuk(tema.id).size} kapasitasTeks=$kapasitasTeks kapasitasGambar=$kapasitasGambar unikTerverifikasi=${deskriptor.size}")
        }
    }

    @Test
    fun tekaTekiAntarPemasanganBerbeda() {
        fun awalLevel(): Set<String> {
            val s = HashSet<String>()
            for (level in 1..10) for (soal in TekaTekiLevelGenerator.soalUntukLevel("hewan", level)) {
                s.add(soal.pertanyaan + soal.pilihan.joinToString("|"))
            }
            return s
        }
        InstallSeed.overrideForTest(111_222_333L)
        val a = awalLevel()
        InstallSeed.overrideForTest(999_888_777L)
        val b = awalLevel()
        assertTrue("Himpunan soal awal Teka-Teki dua pemasangan harus berbeda", a != b)
    }

    @Test
    fun tebakKataPerjalananUnikDanAntarPemasanganBerbeda() {
        InstallSeed.overrideForTest(111_222_333L)
        val terlihat = HashSet<String>()
        for (level in 1..1000) {
            assertTrue("Kata Tebak Kata berulang di level $level", terlihat.add(TebakKataData.untukLevel(level).kata))
        }
        fun awal(): Set<String> = (1..10).map { TebakKataData.untukLevel(it).kata }.toSet()
        val a = awal()
        InstallSeed.overrideForTest(999_888_777L)
        assertTrue("Urutan Tebak Kata dua pemasangan harus berbeda", a != awal())
    }

    @Test
    fun susunKataSoalPerjalananUnik() {
        InstallSeed.overrideForTest(111_222_333L)
        val terlihat = HashSet<String>()
        var tersaji = 0
        for (level in 1..1000) {
            for (soal in SusunKataLevel.soalUntuk(level)) {
                tersaji++
                assertTrue("Soal Susun Kata berulang di level $level", terlihat.add(soal.kata.kata + "=" + soal.acakan))
            }
        }
        println("SusunKata: tersaji=$tersaji unik=${terlihat.size} bankCocok=${SusunKataLevel.bankCocok.size}")
        assertEquals(tersaji, terlihat.size)
    }

    @Test
    fun sambungDanSusunAntarPemasanganBerbeda() {
        fun rantaiAwal(): Set<String> = (1..10).map { SambungKataLevel.deskriptor(it) }.toSet()
        fun susunAwal(): Set<String> = (1..10).map { SusunKataLevel.deskriptor(it) }.toSet()
        InstallSeed.overrideForTest(111_222_333L)
        val r1 = rantaiAwal(); val s1 = susunAwal()
        InstallSeed.overrideForTest(999_888_777L)
        assertTrue("Rantai Sambung Kata dua pemasangan harus berbeda", r1 != rantaiAwal())
        assertTrue("Soal Susun Kata dua pemasangan harus berbeda", s1 != susunAwal())
    }

    @Test
    fun tebakWarnaPasanganTidakBerulang() {
        InstallSeed.overrideForTest(111_222_333L)
        val terlihat = HashSet<String>()
        var tersaji = 0
        for (level in 1..1000) {
            for (soal in TebakWarnaLevel.soalUntuk(level)) {
                tersaji++
                val pasangan = soal.target.nama + ">" + soal.pilihan.map { it.nama }.sorted().joinToString(",")
                assertTrue("Pasangan (target, pengecoh) Tebak Warna berulang di level $level", terlihat.add(pasangan))
            }
        }
        println("TebakWarna: tersaji=$tersaji pasanganUnik=${terlihat.size}")
        assertEquals(tersaji, terlihat.size)
    }
}
