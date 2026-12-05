package com.pla.game.level

import com.pla.game.batuguntingkertas.BatuGuntingKertasLevel
import com.pla.game.kuis.KuisLevelGenerator
import com.pla.game.memori.MemoriLevel
import com.pla.game.puzzlegeser.PuzzleGeserEngine
import com.pla.game.reaksicepat.ReaksiCepatLevel
import com.pla.game.sudokumini.SudokuMiniLevel
import com.pla.game.tebakangka.TebakAngkaEngine
import com.pla.game.tebakkata.TebakKataData
import com.pla.game.tekateki.TekaTekiData
import com.pla.game.tekateki.TekaTekiLevelGenerator
import com.pla.game.tekateki.TekaTekiTema
import com.pla.game.tictactoe.TicTacToeLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji keunikan konten level 1..1000 untuk semua permainan di bawah Catur:
 * deskriptor konten tiap level harus semuanya berbeda (tidak ada satu pun
 * level yang mengulang level lain), dan konfigurasi harus sah dimainkan.
 */
class LevelUniquenessTest {

    private fun assertUnik(nama: String, deskriptor: (Int) -> String) {
        val terlihat = HashSet<String>()
        for (level in 1..1000) {
            val d = deskriptor(level)
            assertTrue("$nama: deskriptor level $level mengulang level sebelumnya", terlihat.add(d))
        }
        assertEquals("$nama harus punya 1000 deskriptor unik", 1000, terlihat.size)
    }

    @Test
    fun tekaTekiSemuaTemaUnik1000() {
        for (tema in TekaTekiTema.daftar) {
            if (TekaTekiTema.isKlasik(tema.id)) {
                assertTrue("Bank klasik tertulis minimal 20 soal", TekaTekiData.soal.size >= 20)
            } else {
                assertTrue("Bank tema ${tema.nama} minimal 40 butir", tema.bank.size >= 40)
            }
            assertUnik("TekaTeki-${tema.id}") { level -> TekaTekiLevelGenerator.deskriptor(tema.id, level) }
        }
    }

    @Test
    fun kuisUnik1000() = assertUnik("Kuis") { KuisLevelGenerator.deskriptor(it) }

    @Test
    fun tebakAngkaUnik1000() = assertUnik("TebakAngka") { TebakAngkaEngine.deskriptor(it) }

    @Test
    fun memoriUnik1000() = assertUnik("Memori") { MemoriLevel.deskriptor(it) }

    @Test
    fun ticTacToeUnik1000DanPapanSah() {
        assertUnik("TicTacToe") { TicTacToeLevel.deskriptor(it) }
        for (level in 1..1000) {
            val papan = TicTacToeLevel.papanAwal(level)
            assertTrue("Level $level: papan awal tidak boleh sudah ada pemenang", !TicTacToeLevel.adaPemenang(papan))
            assertEquals("Level $level: jumlah X dan O harus seimbang", papan.count { it == 'X' }, papan.count { it == 'O' })
            assertTrue("Level $level: papan tidak boleh penuh", papan.any { it == ' ' })
        }
    }

    @Test
    fun batuGuntingKertasUnik1000() = assertUnik("BatuGuntingKertas") { BatuGuntingKertasLevel.deskriptor(it) }

    @Test
    fun tebakKataBank1000UnikDanLevelUnik() {
        assertEquals("Bank Tebak Kata harus tepat 1000 kata", 1000, TebakKataData.bank.size)
        assertEquals("Semua kata dalam bank harus unik", 1000, TebakKataData.bank.map { it.kata }.toSet().size)
        assertUnik("TebakKata") { TebakKataData.untukLevel(it).kata }
    }

    @Test
    fun sudokuUnik1000DanSelaluAdaSolusiSah() {
        assertUnik("SudokuMini") { SudokuMiniLevel.deskriptor(it) }
        for (level in 1..1000) {
            val soal = SudokuMiniLevel.soalUntuk(level)
            // Solusi harus petak 4x4 yang sah: tiap baris/kolom/kotak 2x2 berisi 1..4.
            for (r in 0..3) {
                assertEquals("Level $level baris $r", setOf(1, 2, 3, 4), soal.solusi[r].toSet())
                assertEquals("Level $level kolom $r", setOf(1, 2, 3, 4), (0..3).map { soal.solusi[it][r] }.toSet())
            }
            for (br in listOf(0, 2)) for (bc in listOf(0, 2)) {
                val kotak = (0..1).flatMap { dr -> (0..1).map { dc -> soal.solusi[br + dr][bc + dc] } }.toSet()
                assertEquals("Level $level kotak $br,$bc", setOf(1, 2, 3, 4), kotak)
            }
            // Angka bawaan harus cocok dengan solusi.
            for (i in 0..15) if (soal.bawaan[i]) assertTrue(soal.solusi[i / 4][i % 4] in 1..4)
            assertEquals("Jumlah bawaan level $level", SudokuMiniLevel.jumlahBawaan(level), soal.bawaan.count { it })
        }
    }

    @Test
    fun reaksiCepatUnik1000() = assertUnik("ReaksiCepat") { ReaksiCepatLevel.deskriptor(it) }

    @Test
    fun puzzleGeserUnik1000DanBisaDiselesaikan() {
        assertUnik("PuzzleGeser") { PuzzleGeserEngine.deskriptor(it) }
        for (level in 1..1000) {
            val e = PuzzleGeserEngine()
            e.mulai(level)
            assertEquals("Level $level harus permutasi 0..8", (0..8).toList(), e.ubin.sorted())
            // Puzzle 3x3 bisa diselesaikan bila jumlah inversi genap.
            val tanpaNol = e.ubin.filter { it != 0 }
            var inversi = 0
            for (i in tanpaNol.indices) for (j in i + 1 until tanpaNol.size) if (tanpaNol[i] > tanpaNol[j]) inversi++
            assertTrue("Level $level harus bisa diselesaikan (inversi genap)", inversi % 2 == 0)
            assertTrue("Level $level tidak boleh mulai dalam keadaan selesai", !e.selesai())
        }
    }
}
