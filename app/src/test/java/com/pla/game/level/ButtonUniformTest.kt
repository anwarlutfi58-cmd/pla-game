package com.pla.game.level

import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.pla.game.R
import com.pla.game.geser2048.Geser2048StartActivity
import com.pla.game.ranjau.RanjauStartActivity
import com.pla.game.susunkata.SusunKataStartActivity
import com.pla.game.tebakangka.TebakAngkaStartActivity
import com.pla.game.tekateki.TekaTekiStartActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Uji keseragaman tombol layar awal (arahan Lutfi 7 Des 2026): tombol
 * harus rata seperti halaman awal Ular Tangga — tombol utama 72dp,
 * lebar penuh, tidak ada tombol ber-tinggi wrap_content.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ButtonUniformTest {

    private fun semuaTombol(akar: View): List<Button> {
        val hasil = mutableListOf<Button>()
        fun telusuri(v: View) {
            if (v is Button) hasil.add(v)
            if (v is ViewGroup) for (i in 0 until v.childCount) telusuri(v.getChildAt(i))
        }
        telusuri(akar)
        return hasil
    }

    private fun dp(activity: android.app.Activity, nilai: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, nilai, activity.resources.displayMetrics).toInt()

    @Test
    fun tombolLayarAwalTebakAngkaSeragam() {
        val controller = Robolectric.buildActivity(TebakAngkaStartActivity::class.java).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        val utama = activity.findViewById<Button>(R.id.tebakangkaStartLanjutkan)
        assertEquals("Tombol utama harus 72dp", dp(activity, 72f), utama.layoutParams.height)
        for (tombol in semuaTombol(akar)) {
            assertTrue(
                "Tombol '${tombol.text}' tidak boleh wrap_content tingginya",
                tombol.layoutParams.height != ViewGroup.LayoutParams.WRAP_CONTENT
            )
            assertEquals(
                "Tombol '${tombol.text}' harus lebar penuh",
                ViewGroup.LayoutParams.MATCH_PARENT, tombol.layoutParams.width
            )
        }
        controller.close()
    }

    private fun <T : android.app.Activity> ujiLayarAwal(kelas: Class<T>, idUtama: Int) {
        val controller = Robolectric.buildActivity(kelas).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        val utama = activity.findViewById<Button>(idUtama)
        assertEquals("Tombol utama harus 72dp", dp(activity, 72f), utama.layoutParams.height)
        for (tombol in semuaTombol(akar)) {
            assertTrue("Tombol '${tombol.text}' tidak boleh wrap_content tingginya", tombol.layoutParams.height != ViewGroup.LayoutParams.WRAP_CONTENT)
            assertEquals("Tombol '${tombol.text}' harus lebar penuh", ViewGroup.LayoutParams.MATCH_PARENT, tombol.layoutParams.width)
        }
        controller.close()
    }

    @Test
    fun tombolLayarAwalGameBaruSeragam() {
        ujiLayarAwal(Geser2048StartActivity::class.java, R.id.geser2048StartLanjutkan)
        ujiLayarAwal(RanjauStartActivity::class.java, R.id.ranjauStartLanjutkan)
        ujiLayarAwal(SusunKataStartActivity::class.java, R.id.susunkataStartLanjutkan)
    }

    @Test
    fun tombolLayarAwalTekaTekiSeragam() {
        val controller = Robolectric.buildActivity(TekaTekiStartActivity::class.java).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        val tombol = semuaTombol(akar)
        assertTrue(tombol.isNotEmpty())
        val tinggiTema = tombol.map { it.layoutParams.height }.toSet()
        for (t in tombol) {
            assertTrue(
                "Tombol '${t.text}' tidak boleh wrap_content tingginya",
                t.layoutParams.height != ViewGroup.LayoutParams.WRAP_CONTENT
            )
            assertEquals(
                "Tombol '${t.text}' harus lebar penuh",
                ViewGroup.LayoutParams.MATCH_PARENT, t.layoutParams.width
            )
        }
        // Semua tombol tema tingginya satu nilai yang sama (rata).
        val temaButtons = tombol.filter { it.contentDescription?.toString()?.startsWith("Tema ") == true }
        assertTrue(temaButtons.isNotEmpty())
        assertEquals("Semua tombol tema harus sama tinggi", 1, temaButtons.map { it.layoutParams.height }.toSet().size)
        assertTrue("Set tinggi tombol wajar", tinggiTema.all { it == dp(activity, 72f) || it == dp(activity, 64f) || it == dp(activity, 56f) })
        controller.close()
    }
}
