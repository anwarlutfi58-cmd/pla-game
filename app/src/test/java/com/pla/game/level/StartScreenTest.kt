package com.pla.game.level

import android.content.Context
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.tebakangka.TebakAngkaProgress
import com.pla.game.tebakangka.TebakAngkaStartActivity
import com.pla.game.tekateki.TekaTekiProgress
import com.pla.game.tekateki.TekaTekiStartActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Uji layar pilihan: tombol Lanjutkan yang diaktifkan dengan klik
 * aksesibilitas (cara TalkBack) harus membuka layar permainan dengan
 * level yang tersimpan — termasuk tema untuk Teka-Teki.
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

    private fun klikAksesibilitas(view: View): Boolean =
        view.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null)

    @Test
    fun lanjutkanTekaTekiMembukaPermainanDenganLevelDanTemaTersimpan() {
        val context = RuntimeEnvironment.getApplication() as Context
        // Simulasikan progres lama: tema hewan sudah sampai level 4.
        TekaTekiProgress.simpanTemaTerakhir(context, "hewan")
        TekaTekiProgress.create(context, "hewan").setCurrent(4)

        val controller = Robolectric.buildActivity(TekaTekiStartActivity::class.java).setup()
        val activity = controller.get()
        val tombol = activity.findViewById<Button>(R.id.tekatekiStartLanjutkan)
        assertNotNull(tombol)
        assertEquals(true, klikAksesibilitas(tombol))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull("Tombol Lanjutkan harus membuka permainan", intent)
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
        val tombol = activity.findViewById<Button>(R.id.tebakangkaStartLanjutkan)
        assertNotNull(tombol)
        assertEquals(true, klikAksesibilitas(tombol))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals("com.pla.game.tebakangka.TebakAngkaActivity", intent!!.component?.className)
        assertEquals(9, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        controller.close()
    }
}
