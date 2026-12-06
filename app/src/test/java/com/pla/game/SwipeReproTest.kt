package com.pla.game

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import com.pla.game.puzzlegeser.PuzzleGeserActivity
import com.pla.game.puzzlegeser.PuzzleGeserEngine
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * REPRODUKSI laporan Lutfi: Puzzle Geser harus bisa dimainkan dengan USAPAN
 * (termasuk lewat aksi aksesibilitas TalkBack), bukan hanya ketukan ubin,
 * dan aplikasi harus punya komponen suara bersama GameSound.
 * Ditulis hanya memakai API lama + refleksi/identifier agar bisa berjalan
 * (dan GAGAL) pada kode sebelum perbaikan.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SwipeReproTest {

    @Test
    fun enginePuzzleGeserPunyaGeserArah() {
        val ada = PuzzleGeserEngine::class.java.methods.any { it.name == "geserArah" && it.parameterCount == 1 }
        assertTrue("PuzzleGeserEngine harus punya fungsi geserArah(arah) untuk jalur usapan", ada)
    }

    @Test
    fun papanPuzzleGeserSatuAreaDenganAksiUsapTalkBack() {
        val activity = Robolectric.buildActivity(PuzzleGeserActivity::class.java).setup().get()
        val idPapan = activity.resources.getIdentifier("puzzlegeserPapan", "id", activity.packageName)
        assertTrue("Layout Puzzle Geser harus punya SATU area papan (id puzzlegeserPapan), bukan 9 tombol ubin", idPapan != 0)
        val papan = activity.findViewById<View>(idPapan)
        val info = papan.createAccessibilityNodeInfo()
        val labelAksi = info.actionList.map { it.label?.toString() ?: "" }
        for (label in listOf("Usap ke atas", "Usap ke bawah", "Usap ke kiri", "Usap ke kanan")) {
            assertTrue("Area papan harus punya aksi aksesibilitas \"$label\" (ditemukan: $labelAksi)", labelAksi.contains(label))
        }
    }

    @Test
    fun komponenSuaraBersamaAda() {
        try {
            Class.forName("com.pla.game.common.sound.GameSound")
        } catch (e: ClassNotFoundException) {
            fail("Harus ada komponen suara bersama com.pla.game.common.sound.GameSound")
        }
    }
}
