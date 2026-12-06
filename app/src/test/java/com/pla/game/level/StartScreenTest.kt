package com.pla.game.level

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import com.pla.game.common.level.LevelProgress
import com.pla.game.tebakangka.TebakAngkaProgress
import com.pla.game.tebakangka.TebakAngkaStartActivity
import com.pla.game.tekateki.TekaTekiProgress
import com.pla.game.tekateki.TekaTekiStartActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Uji layar awal sesudah aturan ingat-sendiri berlaku: tidak ada tombol
 * Lanjutkan terpisah untuk Teka-Teki; mengetuk tema langsung membuka
 * permainan tema itu di level tersimpan. Untuk game biasa, tombol utama
 * berubah menjadi "Lanjutkan Level N" dan membuka level N.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StartScreenTest {

    @Before
    fun bersihkan() {
        val context = RuntimeEnvironment.getApplication() as Context
        context.getSharedPreferences("tekateki_progress", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("tebakangka_progress", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun semuaView(akar: View): List<View> {
        val hasil = mutableListOf<View>()
        fun telusuri(v: View) {
            hasil.add(v)
            if (v is ViewGroup) for (i in 0 until v.childCount) telusuri(v.getChildAt(i))
        }
        telusuri(akar)
        return hasil
    }

    private fun klikAksesibilitas(view: View): Boolean =
        view.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null)

    @Test
    fun ketukTemaTekaTekiMembukaPermainanDenganLevelDanTemaTersimpan() {
        val context = RuntimeEnvironment.getApplication() as Context
        TekaTekiProgress.simpanTemaTerakhir(context, "hewan")
        TekaTekiProgress.create(context, "hewan").setCurrent(4)

        val controller = Robolectric.buildActivity(TekaTekiStartActivity::class.java).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        val tombol = semuaView(akar).filterIsInstance<Button>()
            .first { it.text.toString().contains("Hewan") }
        assertEquals(true, klikAksesibilitas(tombol))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull("Ketuk tema harus membuka permainan", intent)
        assertEquals("com.pla.game.tekateki.TekaTekiActivity", intent!!.component?.className)
        assertEquals(4, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        assertEquals("hewan", intent.getStringExtra(LevelProgress.EXTRA_THEME))
        controller.close()
    }

    @Test
    fun lanjutkanTebakAngkaMembukaPermainanDenganLevelTersimpan() {
        val context = RuntimeEnvironment.getApplication() as Context
        TebakAngkaProgress.create(context).setCurrent(9)

        val controller = Robolectric.buildActivity(TebakAngkaStartActivity::class.java).setup()
        val activity = controller.get()
        val tombol = activity.findViewById<Button>(com.pla.game.R.id.tebakangkaStartLanjutkan)
        assertNotNull(tombol)
        assertEquals("Lanjutkan Level 9", tombol.text.toString())
        assertEquals(true, klikAksesibilitas(tombol))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals("com.pla.game.tebakangka.TebakAngkaActivity", intent!!.component?.className)
        assertEquals(9, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        controller.close()
    }
}
