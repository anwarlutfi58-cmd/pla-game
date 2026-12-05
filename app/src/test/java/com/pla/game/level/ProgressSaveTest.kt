package com.pla.game.level

import android.content.Context
import org.robolectric.RuntimeEnvironment
import com.pla.game.common.level.LevelProgress
import com.pla.game.tekateki.TekaTekiProgress
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Uji penyimpanan progres: level yang disimpan harus terbaca lagi oleh
 * objek baru (mensimulasikan keluar aplikasi lalu masuk kembali), dan
 * progres Teka-Teki harus terpisah per tema.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProgressSaveTest {

    private lateinit var context: Context

    @Before
    fun bersihkan() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("uji_progress", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("tekateki_progress", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun levelTersimpanTerbacaLagiSetelahDibuatUlang() {
        val pertama = LevelProgress(context, "uji_progress")
        pertama.setCurrent(7)
        pertama.completeLevel(7, 30)
        // Objek baru = aplikasi dibuka lagi.
        val kedua = LevelProgress(context, "uji_progress")
        assertEquals(8, kedua.currentLevel)
        assertEquals(8, kedua.highestUnlocked)
        assertEquals(30, kedua.totalScore)
    }

    @Test
    fun menyelesaikanLevelMembukaLevelBerikutnya() {
        val p = LevelProgress(context, "uji_progress")
        assertEquals(1, p.currentLevel)
        assertEquals(1, p.highestUnlocked)
        p.completeLevel(1)
        val lagi = LevelProgress(context, "uji_progress")
        assertEquals(2, lagi.currentLevel)
        assertEquals(2, lagi.highestUnlocked)
        // Memilih level lama tidak mengunci level yang sudah terbuka.
        lagi.setCurrent(1)
        assertEquals(2, LevelProgress(context, "uji_progress").highestUnlocked)
    }

    @Test
    fun progresTekaTekiTerpisahPerTema() {
        val hewan = TekaTekiProgress.create(context, "hewan")
        hewan.completeLevel(3, 50)
        val alam = TekaTekiProgress.create(context, "alam")
        assertEquals("Tema lain tidak boleh ikut maju", 1, alam.currentLevel)
        val hewanLagi = TekaTekiProgress.create(context, "hewan")
        assertEquals(4, hewanLagi.currentLevel)
        assertEquals(50, hewanLagi.totalScore)
        TekaTekiProgress.simpanTemaTerakhir(context, "alam")
        assertEquals("alam", TekaTekiProgress.temaTerakhir(context))
    }
}
