package com.pla.game.candy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Uji logika Candy (murni Kotlin, tanpa Android): papan awal, tukar, skor, langkah, bintang. */
class CandyEngineTest {

    @Test
    fun papanAwalTanpaCocokDanAdaLangkah() {
        for (level in 1..50) {
            val papan = CandyLevel.papanAwal(level)
            assertTrue(
                "Level $level: papan awal tidak boleh ada baris cocok",
                CandyEngine.cariCocokPada(papan).isEmpty()
            )
            assertTrue(
                "Level $level: papan awal harus ada langkah sah",
                CandyEngine.adaLangkahPada(papan)
            )
        }
    }

    @Test
    fun tukarTidakBersebelahanDitolakDanPapanTetap() {
        val e = CandyEngine()
        e.mulai(1)
        val sebelum = e.papan.map { it.copyOf() }.toTypedArray()
        assertEquals(-1, e.tukar(0, 2))
        assertEquals(-1, e.tukar(0, 16))
        for (baris in 0 until 8) assertTrue(sebelum[baris].contentEquals(e.papan[baris]))
    }

    @Test
    fun tukarCocokMenambahSkorMengurangiLangkahDanTanpaCocokTersisa() {
        val e = CandyEngine()
        e.mulai(1)
        val langkah = cariLangkahSah(e.papan)
            ?: throw AssertionError("Level 1 harus punya langkah sah")
        val hilang = e.tukar(langkah.first, langkah.second)
        assertTrue("Tukar cocok harus menghilangkan minimal 3 permen", hilang >= 3)
        assertTrue("Skor harus bertambah", e.skor > 0)
        assertEquals("Satu tukar sah memakai satu langkah", 29, e.langkahTersisa)
        assertTrue(
            "Sesudah berantai, papan tidak boleh ada baris cocok tersisa",
            CandyEngine.cariCocokPada(e.papan).isEmpty()
        )
        assertTrue("Sesudah tukar, harus ada langkah sah", e.adaLangkah())
    }

    @Test
    fun tukarTidakCocokDitolakDanPapanKembali() {
        val e = CandyEngine()
        e.mulai(1)
        val pasangan = cariLangkahTidakCocok(e.papan)
            ?: throw AssertionError("Papan level 1 harus punya tukar yang tidak cocok")
        val sebelum = e.papan.map { it.copyOf() }.toTypedArray()
        assertEquals(-1, e.tukar(pasangan.first, pasangan.second))
        assertEquals("Tukar batal tidak boleh memakai langkah", 30, e.langkahTersisa)
        for (baris in 0 until 8) assertTrue(sebelum[baris].contentEquals(e.papan[baris]))
    }

    @Test
    fun bintangSesuaiTarget() {
        assertEquals(0, CandyLevel.bintang(499, 1))
        assertEquals(1, CandyLevel.bintang(500, 1))
        assertEquals(2, CandyLevel.bintang(750, 1))
        assertEquals(3, CandyLevel.bintang(1000, 1))
    }

    @Test
    fun targetNaikDanLangkahBerbatas() {
        assertEquals(500, CandyLevel.targetSkor(1))
        assertEquals(750, CandyLevel.targetSkor(2))
        assertEquals(30, CandyLevel.langkah(1))
        assertTrue(CandyLevel.langkah(1000) >= 18)
    }

    private fun cariLangkahSah(papan: Array<IntArray>): Pair<Int, Int>? {
        for (a in 0 until 64) {
            for (b in a + 1 until 64) {
                if (!bersebelahan(a, b)) continue
                if (cariCocokPadaSetelahTukar(papan, a, b).isNotEmpty()) return a to b
            }
        }
        return null
    }

    private fun cariLangkahTidakCocok(papan: Array<IntArray>): Pair<Int, Int>? {
        for (a in 0 until 64) {
            for (b in a + 1 until 64) {
                if (!bersebelahan(a, b)) continue
                if (cariCocokPadaSetelahTukar(papan, a, b).isEmpty()) return a to b
            }
        }
        return null
    }

    private fun bersebelahan(a: Int, b: Int): Boolean {
        val ba = a / 8; val ka = a % 8
        val bb = b / 8; val kb = b % 8
        return (ba == bb && kotlin.math.abs(ka - kb) == 1) ||
            (ka == kb && kotlin.math.abs(ba - bb) == 1)
    }

    private fun cariCocokPadaSetelahTukar(
        papan: Array<IntArray>,
        a: Int,
        b: Int
    ): Set<Pair<Int, Int>> {
        val salinan = papan.map { it.copyOf() }.toTypedArray()
        val tmp = salinan[a / 8][a % 8]
        salinan[a / 8][a % 8] = salinan[b / 8][b % 8]
        salinan[b / 8][b % 8] = tmp
        return CandyEngine.cariCocokPada(salinan)
    }
}
