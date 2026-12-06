package com.pla.game.level

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.geser2048.Geser2048Progress
import com.pla.game.ranjau.RanjauProgress
import com.pla.game.susunkata.SusunKataProgress
import com.pla.game.tebakangka.TebakAngkaProgress
import com.pla.game.geser2048.Geser2048StartActivity
import com.pla.game.ranjau.RanjauStartActivity
import com.pla.game.susunkata.SusunKataStartActivity
import com.pla.game.tebakangka.TebakAngkaStartActivity
import com.pla.game.tekateki.TekaTekiProgress
import com.pla.game.tekateki.TekaTekiStartActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
 * Uji aturan ingat-sendiri layar awal (arahan Lutfi 7 Des 2026):
 * - TIDAK ada kolom ketik nomor level di layar awal mana pun.
 * - Pengguna yang BELUM pernah main: tidak ada tanda terakhir main sama
 *   sekali; tombol utama hanya "Mulai Bermain" dan membuka level 1.
 * - Pengguna yang SUDAH pernah main: info "Terakhir main: Level N" dan
 *   tombol "Lanjutkan Level N" yang membuka level N.
 * - Teka-Teki: tema yang belum dimainkan tampil tanpa tanda level; tema
 *   yang sudah dimainkan menampilkan levelnya dan mengetuknya langsung
 *   melanjutkan tema itu.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StartScreenMemoryTest {

    @Before
    fun bersihkan() {
        val context = RuntimeEnvironment.getApplication() as Context
        for (nama in listOf("tekateki_progress", "tebakangka_progress", "geser2048_progress", "ranjau_progress", "susunkata_progress")) {
            context.getSharedPreferences(nama, Context.MODE_PRIVATE).edit().clear().commit()
        }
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
    fun tebakAngkaPenggunaBaruTanpaKolomDanTanpaTandaTerakhir() {
        val controller = Robolectric.buildActivity(TebakAngkaStartActivity::class.java).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        assertTrue(
            "Layar awal TIDAK boleh punya kolom ketik level",
            semuaView(akar).none { it is EditText }
        )
        val info = activity.findViewById<TextView>(R.id.tebakangkaStartInfo)
        assertFalse("Info pengguna baru tidak boleh menyebut terakhir main", info.text.toString().contains("Terakhir"))
        assertFalse("Info pengguna baru tidak boleh menyebut level tertinggi", info.text.toString().contains("tertinggi"))
        val utama = activity.findViewById<Button>(R.id.tebakangkaStartLanjutkan)
        assertEquals("Mulai Bermain", utama.text.toString())
        assertTrue(klikAksesibilitas(utama))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals("com.pla.game.tebakangka.TebakAngkaActivity", intent!!.component?.className)
        assertEquals(1, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        controller.close()
    }

    @Test
    fun tebakAngkaPenggunaLamaLevel7() {
        val context = RuntimeEnvironment.getApplication() as Context
        // Simulasikan sudah pernah main sampai level 7 (level 6 selesai).
        TebakAngkaProgress.create(context).completeLevel(6, 60)
        val controller = Robolectric.buildActivity(TebakAngkaStartActivity::class.java).setup()
        val activity = controller.get()
        val info = activity.findViewById<TextView>(R.id.tebakangkaStartInfo)
        assertTrue(
            "Info harus berbunyi 'Terakhir main: Level 7', isinya: ${info.text}",
            info.text.toString().contains("Terakhir main: Level 7")
        )
        val utama = activity.findViewById<Button>(R.id.tebakangkaStartLanjutkan)
        assertEquals("Lanjutkan Level 7", utama.text.toString())
        assertTrue(klikAksesibilitas(utama))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals(7, intent!!.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        controller.close()
    }

    @Test
    fun geser2048PenggunaBaruMembukaLevel1() {
        val controller = Robolectric.buildActivity(Geser2048StartActivity::class.java).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        assertTrue(semuaView(akar).none { it is EditText })
        val utama = activity.findViewById<Button>(R.id.geser2048StartLanjutkan)
        assertEquals("Mulai Bermain", utama.text.toString())
        assertTrue(klikAksesibilitas(utama))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals("com.pla.game.geser2048.Geser2048Activity", intent!!.component?.className)
        assertEquals(1, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        controller.close()
    }

    @Test
    fun ranjauPenggunaLamaLevel7() {
        val context = RuntimeEnvironment.getApplication() as Context
        RanjauProgress.create(context).completeLevel(6, 60)
        val controller = Robolectric.buildActivity(RanjauStartActivity::class.java).setup()
        val activity = controller.get()
        val info = activity.findViewById<TextView>(R.id.ranjauStartInfo)
        assertTrue(info.text.toString().contains("Terakhir main: Level 7"))
        val utama = activity.findViewById<Button>(R.id.ranjauStartLanjutkan)
        assertEquals("Lanjutkan Level 7", utama.text.toString())
        assertTrue(klikAksesibilitas(utama))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals("com.pla.game.ranjau.RanjauActivity", intent!!.component?.className)
        assertEquals(7, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        controller.close()
    }

    @Test
    fun susunKataPenggunaBaruTanpaTandaTerakhir() {
        val controller = Robolectric.buildActivity(SusunKataStartActivity::class.java).setup()
        val activity = controller.get()
        val info = activity.findViewById<TextView>(R.id.susunkataStartInfo)
        assertFalse(info.text.toString().contains("Terakhir"))
        val utama = activity.findViewById<Button>(R.id.susunkataStartLanjutkan)
        assertEquals("Mulai Bermain", utama.text.toString())
        assertTrue(klikAksesibilitas(utama))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull(intent)
        assertEquals("com.pla.game.susunkata.SusunKataActivity", intent!!.component?.className)
        assertEquals(1, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        controller.close()
    }

    @Test
    fun tekaTekiTemaBelumDimainkanTanpaTandaLevelDanSudahDimainkanBerlevel() {
        val context = RuntimeEnvironment.getApplication() as Context
        // Tema hewan sudah dimainkan sampai level 4; tema lain belum.
        TekaTekiProgress.create(context, "hewan").completeLevel(3, 30)
        val controller = Robolectric.buildActivity(TekaTekiStartActivity::class.java).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        assertTrue("Teka-Teki juga tidak boleh punya kolom ketik level", semuaView(akar).none { it is EditText })
        val tombolTema = semuaView(akar).filterIsInstance<Button>()
            .filter { it.contentDescription?.toString()?.startsWith("Tema ") == true }
        assertTrue("Harus ada tombol tema", tombolTema.isNotEmpty())
        val hewan = tombolTema.firstOrNull { it.text.toString().contains("Hewan") }
        assertNotNull(hewan)
        assertTrue(
            "Tema yang sudah dimainkan menampilkan levelnya: ${hewan!!.text}",
            hewan.text.toString().contains("Level 4")
        )
        val belum = tombolTema.firstOrNull { it.text.toString().contains("Kendaraan") }
        assertNotNull(belum)
        assertFalse(
            "Tema yang belum dimainkan TIDAK boleh ada tanda level: ${belum!!.text}",
            belum.text.toString().contains("Level", ignoreCase = true)
        )
        controller.close()
    }

    @Test
    fun tekaTekiKetukTemaLangsungMelanjutkanTemaItu() {
        val context = RuntimeEnvironment.getApplication() as Context
        TekaTekiProgress.create(context, "hewan").completeLevel(3, 30)
        val controller = Robolectric.buildActivity(TekaTekiStartActivity::class.java).setup()
        val activity = controller.get()
        val akar = activity.findViewById<View>(android.R.id.content)
        val hewan = semuaView(akar).filterIsInstance<Button>()
            .first { it.text.toString().contains("Hewan") }
        assertTrue(klikAksesibilitas(hewan))
        val intent = shadowOf(activity).nextStartedActivity
        assertNotNull("Ketuk tema harus langsung membuka permainan tema itu", intent)
        assertEquals("com.pla.game.tekateki.TekaTekiActivity", intent!!.component?.className)
        assertEquals(4, intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1))
        assertEquals("hewan", intent.getStringExtra(LevelProgress.EXTRA_THEME))
        assertNull("Tidak boleh ada intent lain sebelum permainan", shadowOf(activity).nextStartedActivity)
        controller.close()
    }
}
