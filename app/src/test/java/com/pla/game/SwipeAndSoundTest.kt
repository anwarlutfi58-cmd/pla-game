package com.pla.game

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import com.pla.game.common.sound.GameSound
import com.pla.game.puzzlegeser.PuzzleGeserActivity
import com.pla.game.puzzlegeser.PuzzleGeserEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Uji ronde USAPAN + SUARA:
 * 1) PuzzleGeserEngine.geserArah menggerakkan ubin yang benar untuk
 *    keempat arah, dan arah mustahil tidak mengubah papan.
 * 2) Di PuzzleGeserActivity, area papan punya 4 aksi aksesibilitas
 *    "Usap ke ..." dan menjalankan salah satunya benar-benar menggeser
 *    ubin sesuai aturan (jalur yang dipakai menu Tindakan TalkBack).
 * 3) GameSound: semua durasi dalam rentang yang diminta (efek biasa
 *    maksimal 120 ms, benar/salah sekitar 200 ms, kemenangan maksimal
 *    600 ms) dan semua fungsi bisa dipanggil tanpa crash.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SwipeAndSoundTest {

    private fun engineDenganPapan(papan: IntArray): PuzzleGeserEngine {
        val e = PuzzleGeserEngine()
        e.mulai(1)
        for (i in 0..8) e.ubin[i] = papan[i]
        return e
    }

    @Test
    fun geserArahMenggerakkanUbinYangBenar() {
        // Tempat kosong di indeks 7 (baris 3, kolom 2).
        val awal = intArrayOf(1, 2, 3, 4, 5, 6, 7, 0, 8)

        val kanan = engineDenganPapan(awal)
        assertTrue(kanan.geserArah(PuzzleGeserEngine.Arah.KANAN))
        assertTrue(intArrayOf(1, 2, 3, 4, 5, 6, 0, 7, 8).contentEquals(kanan.ubin))
        assertEquals(1, kanan.langkah)

        val kiri = engineDenganPapan(awal)
        assertTrue(kiri.geserArah(PuzzleGeserEngine.Arah.KIRI))
        assertTrue(intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 0).contentEquals(kiri.ubin))
        assertTrue(kiri.selesai())

        val bawah = engineDenganPapan(awal)
        assertTrue(bawah.geserArah(PuzzleGeserEngine.Arah.BAWAH))
        assertTrue(intArrayOf(1, 2, 3, 4, 0, 6, 7, 5, 8).contentEquals(bawah.ubin))

        val atas = engineDenganPapan(awal)
        assertFalse("Usap ke atas mustahil: tempat kosong sudah di baris bawah", atas.geserArah(PuzzleGeserEngine.Arah.ATAS))
        assertTrue("Papan tidak boleh berubah untuk arah mustahil", awal.contentEquals(atas.ubin))
        assertEquals(0, atas.langkah)
    }

    @Test
    fun papanPunyaAksiUsapTalkBackDanAksiBenarBenarMenggeser() {
        val activity = Robolectric.buildActivity(PuzzleGeserActivity::class.java).setup().get()
        val papan = activity.findViewById<View>(R.id.puzzlegeserPapan)
        assertNotNull("Area papan harus ada", papan)
        assertTrue(
            "Deskripsi papan harus menjelaskan keadaan papan",
            papan.contentDescription?.toString()?.contains("Papan puzzle") == true
        )

        fun teksGrid(): List<String> = (0..8).map {
            activity.findViewById<TextView>(
                activity.resources.getIdentifier("puzzlegeserTeks$it", "id", activity.packageName)
            ).text.toString()
        }

        val info = papan.createAccessibilityNodeInfo()
        val aksi = info.actionList.associate { it.label?.toString() to it.id }
        for (label in listOf("Usap ke atas", "Usap ke bawah", "Usap ke kiri", "Usap ke kanan")) {
            assertTrue("Papan harus punya aksi aksesibilitas \"$label\"", aksi.containsKey(label))
        }

        val sebelum = teksGrid()
        val kosong = sebelum.indexOf("")
        assertTrue("Harus ada tepat satu tempat kosong", kosong >= 0)
        // Pilih arah pertama yang sah menurut aturan semantik usapan.
        val kolom = kosong % 3
        val baris = kosong / 3
        val (label, sumber) = when {
            kolom > 0 -> "Usap ke kanan" to kosong - 1
            kolom < 2 -> "Usap ke kiri" to kosong + 1
            baris > 0 -> "Usap ke bawah" to kosong - 3
            else -> "Usap ke atas" to kosong + 3
        }
        val berhasil = papan.performAccessibilityAction(aksi[label]!!, null)
        assertTrue("Aksi \"$label\" harus tertangani", berhasil)
        val sesudah = teksGrid()
        assertEquals("Ubin dari posisi sumber harus pindah ke tempat kosong", sebelum[sumber], sesudah[kosong])
        assertEquals("Tempat kosong berpindah ke posisi sumber", "", sesudah[sumber])
    }

    @Test
    fun durasiSuaraDalamRentangDanFungsiAmanDipanggil() {
        assertTrue(GameSound.DUR_KLIK in 50..120)
        assertTrue(GameSound.DUR_GESER in 50..120)
        assertTrue(GameSound.DUR_BALIK in 50..120)
        assertTrue(GameSound.DUR_BENAR in 150..250)
        assertTrue(GameSound.DUR_SALAH in 150..250)
        assertTrue(GameSound.DUR_MENANG in 300..600)
        assertTrue(GameSound.DUR_KALAH in 200..600)
        assertTrue(GameSound.DUR_SELESAI_LEVEL in 300..600)
        assertEquals(60, GameSound.VOLUME)
        val s = GameSound()
        s.klik(); s.geser(); s.balik(); s.benar(); s.salah(); s.menang(); s.kalah(); s.selesaiLevel()
        s.enabled = false
        s.klik()
        s.release()
    }
}
