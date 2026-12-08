package com.pla.game

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.ListView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Uji klik aksesibilitas (cara TalkBack mengaktifkan baris menu utama).
 *
 * TalkBack tidak mengirim sentuhan fisik ke ListView; ia mengirim
 * AccessibilityNodeInfo.ACTION_CLICK ke view baris yang sedang terfokus.
 * Di Android, ACTION_CLICK pada sebuah View diterjemahkan menjadi
 * view.performClick() — jadi baris WAJIB isClickable=true dan punya
 * OnClickListener sendiri, kalau tidak ketuk-dua-kali tidak melakukan apa-apa
 * (persis bug yang dilaporkan pengguna pada build sebelumnya).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityMenuClickTest {

    private val expectedTargets = listOf(
        "com.pla.ulartangga.MainActivity",
        "com.pla.catur.MainActivity",
        "com.pla.game.tekateki.TekaTekiStartActivity",
        "com.matchtriple.pro.MainActivity",
        "com.pla.game.tictactoe.TicTacToeStartActivity",
        "com.pla.game.tebakangka.TebakAngkaStartActivity",
        "com.pla.game.memori.MemoriStartActivity",
        "com.pla.game.kuis.KuisStartActivity",
        "com.pla.game.batuguntingkertas.BatuGuntingKertasStartActivity",
        "com.pla.game.tebakkata.TebakKataStartActivity",
        "com.pla.game.sudokumini.SudokuMiniStartActivity",
        "com.pla.game.reaksicepat.ReaksiCepatStartActivity",
        "com.pla.game.puzzlegeser.PuzzleGeserStartActivity",
        "com.pla.game.geser2048.Geser2048StartActivity",
        "com.pla.game.polasuara.PolaSuaraStartActivity",
        "com.pla.game.ranjau.RanjauStartActivity",
        "com.pla.game.labirin.LabirinStartActivity",
        "com.pla.game.hanoi.HanoiStartActivity",
        "com.pla.game.sambungkata.SambungKataStartActivity",
        "com.pla.game.susunkata.SusunKataStartActivity",
        "com.pla.game.perangkapal.PerangKapalStartActivity",
        "com.pla.game.tebakdadu.TebakDaduStartActivity",
        "com.pla.game.tebakwarna.TebakWarnaStartActivity",
        "com.pla.game.candy.CandyStartActivity"
    )

    /** Mensimulasikan ACTION_CLICK aksesibilitas pada sebuah view baris. */
    private fun accessibilityClick(view: View): Boolean {
        // Jalur persis yang dipakai TalkBack pada View yang terfokus:
        // View.performAccessibilityAction(ACTION_CLICK) — di dalamnya Android
        // memanggil performClick() bila view clickable. Inilah yang gagal
        // total pada kode lama (baris tidak clickable, tidak ada listener).
        return view.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null)
    }

    @Test
    fun semuaBarisMenuBisaDiaktifkanDenganKlikAksesibilitas() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val listView = activity.findViewById<ListView>(R.id.listGames)
        assertNotNull("ListView menu utama harus ada", listView)
        val adapter = listView.adapter
        assertNotNull(adapter)
        assertEquals("Menu utama harus berisi 24 permainan", expectedTargets.size, adapter.count)

        for (position in expectedTargets.indices) {
            val row = adapter.getView(position, null, listView)
            assertTrue(
                "Baris $position harus clickable agar bisa diaktifkan TalkBack",
                row.isClickable
            )
            assertNotNull(
                "Baris $position harus punya contentDescription satu pengumuman utuh",
                row.contentDescription
            )
            val clicked = accessibilityClick(row)
            assertTrue(
                "Klik aksesibilitas pada baris $position harus ditangani (performClick true)",
                clicked
            )
            val intent = shadowOf(activity).nextStartedActivity
            assertNotNull("Baris $position harus membuka sebuah Activity", intent)
            assertEquals(
                "Baris $position membuka Activity yang salah",
                expectedTargets[position],
                intent!!.component?.className
            )
        }
        controller.close()
    }
}
