package com.pla.game

import android.content.Context
import android.widget.Button
import com.pla.game.batuguntingkertas.BatuGuntingKertasActivity
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Uji saklar suara bersama (SoundToggleHelper): tombol "Suara: Hidup/Mati"
 * di layar permainan mematikan dan menghidupkan suara, dan pilihan itu
 * tersimpan sehingga berlaku lagi saat permainan dibuka kembali.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SoundToggleTest {

    @Before
    fun bersihkan() {
        val context = RuntimeEnvironment.getApplication() as Context
        context.getSharedPreferences("pla_game_suara", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun saklarSuaraMatiHidupDanTersimpan() {
        val controller1 = Robolectric.buildActivity(BatuGuntingKertasActivity::class.java).setup()
        val btn = controller1.get().findViewById<Button>(R.id.batuguntingkertasSuara)
        assertEquals("Suara: Hidup", btn.text.toString())
        btn.performClick()
        assertEquals("Suara: Mati", btn.text.toString())
        controller1.close()

        val controller2 = Robolectric.buildActivity(BatuGuntingKertasActivity::class.java).setup()
        val btn2 = controller2.get().findViewById<Button>(R.id.batuguntingkertasSuara)
        assertEquals("Pilihan suara mati harus tersimpan antar pembukaan", "Suara: Mati", btn2.text.toString())
        btn2.performClick()
        assertEquals("Suara: Hidup", btn2.text.toString())
        controller2.close()
    }
}
