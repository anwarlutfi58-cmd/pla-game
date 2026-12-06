package com.pla.game

import android.view.View
import android.widget.ImageView
import com.pla.game.common.level.LevelProgress
import com.pla.game.tekateki.TekaTekiActivity
import com.pla.game.tekateki.TekaTekiLevelGenerator
import com.pla.game.tekateki.TekaTekiTema
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Uji ekspansi Teka-Teki:
 * a) Bank tiap tema utama minimal 80 butir.
 * b) Tiap tema utama punya minimal 2 soal bergambar; setiap soal
 *    bergambar punya petunjuk teks tidak kosong yang TIDAK memuat
 *    jawabannya, dan sumber gambarnya benar-benar ada sebagai drawable.
 * c) Di TekaTekiActivity, soal bergambar menampilkan ImageView dengan
 *    drawable dan deskripsi gambar tanpa jawaban; soal teks biasa
 *    menyembunyikan ImageView.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TekaTekiGambarTest {

    @Test
    fun bankTemaUtamaMinimal80DanGambarValid() {
        val ctx = RuntimeEnvironment.getApplication()
        for (tema in TekaTekiTema.daftar) {
            if (TekaTekiTema.isKlasik(tema.id)) continue
            assertTrue("Bank tema ${tema.nama} harus minimal 80 butir, sekarang ${tema.bank.size}", tema.bank.size >= 80)
            val namaBank = tema.bank.map { it.nama }
            assertEquals("Nama butir tema ${tema.nama} tidak boleh mengulang", namaBank.size, namaBank.toSet().size)
            assertTrue("Tema ${tema.nama} harus punya minimal 2 soal bergambar", tema.gambar.size >= 2)
            for (g in tema.gambar) {
                assertTrue("Petunjuk soal bergambar ${g.jawaban} tidak boleh kosong", g.petunjuk.isNotBlank())
                assertFalse(
                    "Petunjuk soal bergambar tidak boleh membocorkan jawaban ${g.jawaban}",
                    g.petunjuk.lowercase().contains(g.jawaban.lowercase())
                )
                val resId = ctx.resources.getIdentifier(g.gambar, "drawable", ctx.packageName)
                assertTrue("Drawable ${g.gambar} untuk jawaban ${g.jawaban} harus benar-benar ada", resId != 0)
            }
        }
    }

    @Test
    fun soalBergambarTampilDiActivityDanTeksBiasaSembunyi() {
        // Cari (tema, level) yang soal pertamanya bergambar, dan yang teks biasa.
        var temaGambar: String? = null
        var levelGambar = -1
        var temaTeks: String? = null
        var levelTeks = -1
        for (tema in TekaTekiTema.daftar) {
            if (TekaTekiTema.isKlasik(tema.id)) continue
            for (level in 1..300) {
                val pertama = TekaTekiLevelGenerator.soalUntukLevel(tema.id, level)[0]
                if (pertama.gambar != null && levelGambar < 0) { temaGambar = tema.id; levelGambar = level }
                if (pertama.gambar == null && levelTeks < 0) { temaTeks = tema.id; levelTeks = level }
            }
            if (levelGambar > 0 && levelTeks > 0) break
        }
        assertTrue("Harus ditemukan level dengan soal pertama bergambar", levelGambar > 0)
        assertTrue("Harus ditemukan level dengan soal pertama teks biasa", levelTeks > 0)

        val soalGambar = TekaTekiLevelGenerator.soalUntukLevel(temaGambar!!, levelGambar)[0]
        val jawaban = soalGambar.pilihan[soalGambar.jawabanBenar]
        val actG = Robolectric.buildActivity(
            TekaTekiActivity::class.java,
            android.content.Intent(RuntimeEnvironment.getApplication(), TekaTekiActivity::class.java)
                .putExtra(LevelProgress.EXTRA_LEVEL, levelGambar)
                .putExtra(LevelProgress.EXTRA_THEME, temaGambar)
        ).setup().get()
        val img = actG.findViewById<ImageView>(R.id.tekatekiGambar)
        assertEquals("Soal bergambar: ImageView harus VISIBLE", View.VISIBLE, img.visibility)
        assertNotNull("Soal bergambar: drawable tidak boleh null", img.drawable)
        assertFalse(
            "Deskripsi gambar tidak boleh mengandung jawaban \"$jawaban\"",
            img.contentDescription?.toString()?.lowercase()?.contains(jawaban.lowercase()) == true
        )

        val actT = Robolectric.buildActivity(
            TekaTekiActivity::class.java,
            android.content.Intent(RuntimeEnvironment.getApplication(), TekaTekiActivity::class.java)
                .putExtra(LevelProgress.EXTRA_LEVEL, levelTeks)
                .putExtra(LevelProgress.EXTRA_THEME, temaTeks)
        ).setup().get()
        val imgT = actT.findViewById<ImageView>(R.id.tekatekiGambar)
        assertEquals("Soal teks biasa: ImageView harus GONE", View.GONE, imgT.visibility)
    }
}
