package com.pla.game

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Uji struktur daftar vertikal (perintah Lutfi 9 Des 2026): pada layar
 * pilihan game buatan Mawar, tombol PILIHAN tidak boleh berjajar
 * menyamping dalam satu baris horizontal — pilihan harus satu per
 * baris, lebar penuh, satu pengumuman TalkBack utuh per baris.
 * Baris horizontal yang hanya berisi tombol perintah (Kembali,
 * Bantuan, Suara) bukan pilihan dan diperbolehkan. Papan permainan
 * (grid) dan game asli Lutfi di luar cakupan uji ini; khusus Tebak
 * Warna, ubin warnanya adalah pilihan sehingga wajib satu kolom.
 */
class VerticalListStructureTest {

    private fun berkas(rel: String): File {
        val a = File(rel)
        if (a.exists()) return a
        return File("app/$rel")
    }

    private fun layout(nama: String): String =
        berkas("src/main/res/layout/$nama").readText()

    /** Id tombol di dalam semua blok LinearLayout horizontal satu berkas layout. */
    private fun idDalamBarisHorizontal(xml: String): List<String> {
        val hasil = mutableListOf<String>()
        var idx = 0
        while (true) {
            val h = xml.indexOf("orientation=\"horizontal\"", idx)
            if (h < 0) break
            val akhir = xml.indexOf("</LinearLayout>", h)
            val blok = if (akhir > h) xml.substring(h, akhir) else xml.substring(h)
            val pola = Regex("android:id=\"@\\+id/([A-Za-z0-9_]+)\"")
            hasil += pola.findAll(blok).map { it.groupValues[1] }.toList()
            idx = h + 1
        }
        return hasil
    }

    @Test
    fun tidakAdaPilihanBerjajarMenyamping() {
        val berkasLayout = listOf(
            "kuis_activity.xml", "tekateki_activity.xml", "sambungkata_activity.xml",
            "susunkata_activity.xml", "tebakdadu_activity.xml", "batuguntingkertas_activity.xml",
            "tebakkata_activity.xml", "tebakangka_activity.xml", "reaksicepat_activity.xml",
            "polasuara_activity.xml", "memori_activity.xml", "hanoi_activity.xml",
            "labirin_activity.xml", "ranjau_activity.xml", "perangkapal_activity.xml",
            "puzzlegeser_activity.xml", "geser2048_activity.xml", "sudokumini_activity.xml",
            "tictactoe_activity.xml", "tebakwarna_activity.xml", "candy_activity.xml"
        )
        for (nama in berkasLayout) {
            val ids = idDalamBarisHorizontal(layout(nama))
            val pilihanMenyamping = ids.filter { it.contains("Pilihan") || it.contains("pilihan") }
            assertTrue(
                "Layout $nama punya tombol pilihan berjajar menyamping: $pilihanMenyamping",
                pilihanMenyamping.isEmpty()
            )
        }
    }

    @Test
    fun layarMulaiTidakMemakaiGridPilihan() {
        val dir = berkas("src/main/res/layout")
        val mulai = dir.listFiles { f -> f.name.endsWith("_start_activity.xml") } ?: emptyArray()
        assertTrue("Harus ada berkas layar mulai", mulai.isNotEmpty())
        for (f in mulai) {
            assertFalse(
                "Layar mulai ${f.name} tidak boleh memakai GridLayout untuk pilihan",
                f.readText().contains("GridLayout")
            )
        }
    }

    @Test
    fun tebakWarnaUbinSatuKolomVertikal() {
        val sumber = berkas("src/main/java/com/pla/game/tebakwarna/TebakWarnaActivity.kt").readText()
        assertTrue("Ubin Tebak Warna harus satu kolom (daftar vertikal)", sumber.contains("grid.columnCount = 1"))
        assertFalse("Ubin Tebak Warna tidak boleh dua kolom lagi", sumber.contains("grid.columnCount = 2"))
    }

    @Test
    fun temaTekaTekiDaftarVertikal() {
        val xml = layout("tekateki_start_activity.xml")
        // Daftar tema memakai wadah LinearLayout vertikal yang diisi
        // tombol tema selebar layar, satu tema per baris.
        assertTrue(
            "Wadah tema Teka-Teki harus LinearLayout vertikal",
            xml.contains("tekatekiStartTemaContainer") &&
                xml.contains("android:orientation=\"vertical\"")
        )
        val sumber = berkas("src/main/java/com/pla/game/tekateki/TekaTekiStartActivity.kt").readText()
        assertFalse("Tombol tema tidak boleh diatur menyamping", sumber.contains("orientation = LinearLayout.HORIZONTAL"))
    }
}
