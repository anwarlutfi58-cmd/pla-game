package com.pla.game.candy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Uji logika Candy (murni Kotlin, tanpa Android): papan awal, tukar, skor,
 * langkah, bintang, dan mekanik permen khusus ala Candy Crush (bergaris,
 * terbungkus, bom warna, kombo khusus, rantai skor, Sugar Crush).
 *
 * Papan uji dibangun dari pola dasar (baris + 2*kolom) mod 6 yang tidak
 * punya cocok dan tidak punya dua permen sama bersebelahan, lalu sel
 * tertentu ditimpa untuk membentuk skenario yang diuji.
 */
class CandyEngineTest {

    // ------------------------------------------------------------------
    // Dasar (perilaku lama yang dipertahankan)
    // ------------------------------------------------------------------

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

    // ------------------------------------------------------------------
    // Tukar sah / tidak sah di papan suntik
    // ------------------------------------------------------------------

    @Test
    fun tukarSahDiPapanSuntikMengurangiSatuLangkah() {
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papanTukarSah(), langkah = 10)
        val hilang = e.tukar(pos(6, 3), pos(7, 3))
        assertTrue("Tukar sah harus menghilangkan minimal 3 permen", hilang >= 3)
        assertEquals(9, e.langkahTersisa)
        assertTrue("Skor harus bertambah", e.skor > 0)
        assertTrue(
            "Semua sel terisi lagi sesudah jatuh",
            e.papan.all { baris -> baris.all { it in 0..5 } }
        )
        assertTrue(CandyEngine.cariCocokPada(e.papan).isEmpty())
    }

    @Test
    fun tukarTidakCocokDiPapanSuntikLangkahTidakBerkurang() {
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papanDasar(), langkah = 10)
        val sebelum = e.papan.map { it.copyOf() }.toTypedArray()
        assertEquals(-1, e.tukar(pos(0, 0), pos(0, 1)))
        assertEquals("Tukar batal tidak memakai langkah", 10, e.langkahTersisa)
        for (baris in 0 until 8) assertTrue(sebelum[baris].contentEquals(e.papan[baris]))
    }

    // ------------------------------------------------------------------
    // Permen bergaris
    // ------------------------------------------------------------------

    @Test
    fun cocokEmpatMenciptakanPermenBergaris() {
        val papan = papanDasar()
        // Baris 4 menjadi 0,0,_,0 lalu 0 di (3,3) ditukar turun ke (4,3).
        papan[4][2] = 0
        papan[3][3] = 0
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10)
        val hilang = e.tukar(pos(3, 3), pos(4, 3))
        assertTrue(hilang >= 3)
        val info = e.infoTerakhir ?: throw AssertionError("Info tukar harus ada")
        assertTrue(
            "Cocok-4 menurun harus menciptakan permen bergaris menurun",
            info.khususTercipta.any { it.khusus == CandyEngine.BERGARIS_V }
        )
        assertTrue(
            "Permen bergaris harus ada di papan",
            e.papanKhusus.any { baris -> baris.any { it == CandyEngine.BERGARIS_V } }
        )
    }

    @Test
    fun ledakanBergarisMembersihkanSatuKolom() {
        val papan = papanDasar()
        val khusus = papanKhususKosong()
        // Kolom 3: (4,3)=5, (5,3)=permen 5 bergaris menurun, lalu 5 di
        // (6,4) ditukar masuk ke (6,3) membentuk cocok-3 menurun.
        papan[4][3] = 5
        papan[5][3] = 5
        papan[6][4] = 5
        khusus[5][3] = CandyEngine.BERGARIS_V
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10, papanKhususAwal = khusus)
        val hilang = e.tukar(pos(6, 3), pos(6, 4))
        assertTrue(
            "Bergaris menurun yang ikut cocok harus membersihkan seluruh kolom (8 sel); hilang=$hilang",
            hilang >= 8
        )
    }

    // ------------------------------------------------------------------
    // Bom warna
    // ------------------------------------------------------------------

    @Test
    fun cocokLimaMenciptakanBomWarna() {
        val papan = papanDasar()
        // Baris 2 menjadi 4,4,_,4,4 lalu 4 di (1,2) ditukar turun ke (2,2).
        papan[2][0] = 4
        papan[2][3] = 4
        papan[1][2] = 4
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10)
        val hilang = e.tukar(pos(1, 2), pos(2, 2))
        assertTrue(hilang >= 4)
        val info = e.infoTerakhir ?: throw AssertionError("Info tukar harus ada")
        assertTrue(
            "Cocok-5 harus menciptakan bom warna",
            info.khususTercipta.any { it.khusus == CandyEngine.BOM_WARNA }
        )
        assertTrue(
            "Bom warna harus ada di papan",
            e.papanKhusus.any { baris -> baris.any { it == CandyEngine.BOM_WARNA } }
        )
    }

    @Test
    fun bomDitukarPermenBiasaMenghilangkanSemuaWarnaItu() {
        val papan = papanDasar()
        val khusus = papanKhususKosong()
        papan[4][4] = CandyEngine.JENIS_BOM
        khusus[4][4] = CandyEngine.BOM_WARNA
        papan[4][5] = 2
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10, papanKhususAwal = khusus)
        val jumlahHijau = e.papan.sumOf { baris -> baris.count { it == 2 } }
        val hilang = e.tukar(pos(4, 4), pos(4, 5))
        assertTrue(
            "Bom + permen hijau harus menghilangkan semua hijau ($jumlahHijau) plus bomnya; hilang=$hilang",
            hilang >= jumlahHijau + 1
        )
        assertEquals(9, e.langkahTersisa)
    }

    @Test
    fun bomBomMembersihkanSeluruhPapanLaluTerisiUlang() {
        val papan = papanDasar()
        val khusus = papanKhususKosong()
        papan[4][4] = CandyEngine.JENIS_BOM
        khusus[4][4] = CandyEngine.BOM_WARNA
        papan[4][5] = CandyEngine.JENIS_BOM
        khusus[4][5] = CandyEngine.BOM_WARNA
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10, papanKhususAwal = khusus)
        val hilang = e.tukar(pos(4, 4), pos(4, 5))
        assertTrue("Bom + bom harus membersihkan 64 sel; hilang=$hilang", hilang >= 64)
        assertTrue(
            "Sesudah jatuh semua sel terisi ulang permen berwarna (tidak ada sel kosong/bom)",
            e.papan.all { baris -> baris.all { it in 0..5 } }
        )
    }

    // ------------------------------------------------------------------
    // Permen terbungkus
    // ------------------------------------------------------------------

    @Test
    fun bentukTMenciptakanPermenTerbungkus() {
        val papan = papanDasar()
        // T: baris 4 kolom 2..4 warna 1 dan kolom 3 baris 4..6 warna 1,
        // terbentuk saat 1 di (3,3) ditukar turun ke (4,3).
        papan[4][2] = 1
        papan[4][4] = 1
        papan[3][3] = 1
        papan[5][3] = 1
        papan[6][3] = 1
        papan[7][3] = 2
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10)
        val hilang = e.tukar(pos(3, 3), pos(4, 3))
        assertTrue(hilang >= 4)
        val info = e.infoTerakhir ?: throw AssertionError("Info tukar harus ada")
        assertTrue(
            "Bentuk T harus menciptakan permen terbungkus",
            info.khususTercipta.any { it.khusus == CandyEngine.TERBUNGKUS }
        )
        assertTrue(
            "Permen terbungkus harus ada di papan",
            e.papanKhusus.any { baris -> baris.any { it == CandyEngine.TERBUNGKUS } }
        )
    }

    @Test
    fun terbungkusMeledakDuaGelombang3x3() {
        val papan = papanDasar()
        val khusus = papanKhususKosong()
        // Baris 4: (4,2)=1, (4,3)=permen 1 terbungkus, lalu 1 di (3,4)
        // ditukar turun ke (4,4) membentuk cocok-3 yang memicu terbungkus.
        papan[4][2] = 1
        papan[4][3] = 1
        papan[3][4] = 1
        khusus[4][3] = CandyEngine.TERBUNGKUS
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10, papanKhususAwal = khusus)
        val hilang = e.tukar(pos(3, 4), pos(4, 4))
        assertTrue(
            "Terbungkus meledak dua gelombang 3x3 (9 + 9 sel); hilang=$hilang",
            hilang >= 15
        )
    }

    // ------------------------------------------------------------------
    // Kombo dua permen khusus
    // ------------------------------------------------------------------

    @Test
    fun bergarisTerbungkusKomboMembersihkan3Baris3Kolom() {
        val papan = papanDasar()
        val khusus = papanKhususKosong()
        papan[4][3] = 0
        khusus[4][3] = CandyEngine.BERGARIS_H
        papan[4][4] = 1
        khusus[4][4] = CandyEngine.TERBUNGKUS
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10, papanKhususAwal = khusus)
        val hilang = e.tukar(pos(4, 3), pos(4, 4))
        assertTrue(
            "Kombo bergaris+terbungkus membersihkan 3 baris + 3 kolom (39 sel); hilang=$hilang",
            hilang >= 35
        )
        assertEquals(9, e.langkahTersisa)
    }

    @Test
    fun komboKhususTanpaCocokTigaDiterima() {
        val papan = papanDasar()
        val khusus = papanKhususKosong()
        papan[3][3] = 0
        khusus[3][3] = CandyEngine.BERGARIS_V
        papan[3][4] = 1
        khusus[3][4] = CandyEngine.BERGARIS_H
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10, papanKhususAwal = khusus)
        assertTrue(
            "Papan dasar tidak punya cocok pada dua sel itu",
            CandyEngine.cariCocokPada(e.papan).isEmpty()
        )
        val hilang = e.tukar(pos(3, 3), pos(3, 4))
        assertTrue(
            "Dua bergaris ditukar harus meledak (kolom 8 + baris 8 - tumpang 1); hilang=$hilang",
            hilang >= 13
        )
        assertEquals("Kombo khusus memakai satu langkah", 9, e.langkahTersisa)
    }

    // ------------------------------------------------------------------
    // Rantai (cascade) dan skor berjenjang
    // ------------------------------------------------------------------

    @Test
    fun cascadeDuaGelombangSkorGelombangKeduaLebihBesar() {
        val papan = papanDasar()
        // Gelombang 1: kolom 1 baris 5..7 warna 2, terbentuk saat 2 di
        // (5,2) ditukar masuk ke (5,1); (6,1) pola dasar sudah 2.
        // Kolom 1 lalu jatuh 3, sehingga (7,1) terisi permen lama (4,1)
        // warna 3 yang sejajar dengan (7,0) dan (7,2) warna 3: gelombang 2
        // mendatar di baris 7 kolom 0..2.
        papan[7][1] = 2
        papan[5][2] = 2
        papan[7][0] = 3
        papan[4][1] = 3
        papan[7][2] = 3
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papan, langkah = 10)
        val hilang = e.tukar(pos(5, 1), pos(5, 2))
        val info = e.infoTerakhir ?: throw AssertionError("Info tukar harus ada")
        assertEquals("Harus terjadi tepat dua gelombang", 2, info.gelombang)
        assertEquals("Dua gelombang masing-masing menghilangkan 3 permen", 6, hilang)
        assertEquals(
            "Skor = 3*10 (gelombang 1) + 3*15 (gelombang 2)",
            3 * 10 + 3 * 15, e.skor
        )
    }

    // ------------------------------------------------------------------
    // Akhir level
    // ------------------------------------------------------------------

    @Test
    fun langkahHabisTanpaTargetSelesaiDanKalah() {
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papanTukarSah(), langkah = 1)
        val hilang = e.tukar(pos(6, 3), pos(7, 3))
        assertTrue(hilang >= 3)
        assertTrue("Skor jauh di bawah target 500", e.skor < e.target)
        assertTrue("Level harus selesai", e.selesai)
        assertFalse("Tanpa target tercapai harus kalah", e.menang)
    }

    @Test
    fun targetTercapaiMenangBintangDanBonusSisaLangkah() {
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papanTukarSah(), langkah = 6, skorAwal = 490)
        val hilang = e.tukar(pos(6, 3), pos(7, 3))
        assertTrue(hilang >= 3)
        assertTrue("Level harus selesai", e.selesai)
        assertTrue("Target tercapai harus menang", e.menang)
        assertTrue("Bintang minimal 1", e.bintang() >= 1)
        assertEquals(
            "Semua sisa langkah harus habis menjadi ledakan bonus Sugar Crush",
            0, e.langkahTersisa
        )
        val info = e.infoTerakhir ?: throw AssertionError("Info tukar harus ada")
        assertEquals("Lima sisa langkah menjadi lima ledakan bonus", 5, info.bonusLangkah)
        assertTrue(
            "Bonus harus menambah skor jauh di atas skor tukar saja (490+30); skor=${e.skor}",
            e.skor > 700
        )
    }

    @Test
    fun sesudahTukarPapanTidakBuntu() {
        val e = CandyEngine()
        e.mulaiDenganPapan(1, papanTukarSah(), langkah = 10)
        e.tukar(pos(6, 3), pos(7, 3))
        assertTrue(
            "Sesudah tukar harus selalu ada langkah (mesin mengacak ulang bila buntu)",
            e.adaLangkah()
        )
    }

    // ------------------------------------------------------------------
    // Pembantu papan uji
    // ------------------------------------------------------------------

    private fun pos(baris: Int, kolom: Int): Int = baris * 8 + kolom

    /** Pola (baris + 2*kolom) mod 6: tanpa cocok, tanpa dua sama bersebelahan. */
    private fun papanDasar(): Array<IntArray> =
        Array(8) { baris -> IntArray(8) { kolom -> (baris + 2 * kolom) % 6 } }

    private fun papanKhususKosong(): Array<IntArray> = Array(8) { IntArray(8) }

    /**
     * Papan dasar dengan cocok-3 yang terbentuk saat permen di (6,3)
     * ditukar turun ke (7,3): baris 7 kolom 1..3 menjadi warna 0.
     * (6,3) pola dasar sudah 0 dan (7,3) pola dasar 1.
     */
    private fun papanTukarSah(): Array<IntArray> {
        val papan = papanDasar()
        papan[7][1] = 0
        papan[7][2] = 0
        return papan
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
