package com.pla.game.tekateki

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.pla.game.R
import com.pla.game.common.level.LevelProgress

/**
 * Layar awal Teka-Teki: pilih tema, langsung bermain.
 *
 * Aturan ingat-sendiri (arahan Lutfi 7 Des 2026): tidak ada kolom ketik
 * level. Mengetuk satu tema LANGSUNG membuka permainan tema itu di level
 * tersimpannya (atau level 1 bila tema itu belum pernah dimainkan).
 * Tombol tema yang sudah pernah dimainkan menampilkan "— Level N";
 * tema yang belum pernah dimainkan tampil namanya saja, tanpa tanda
 * level apa pun. Semua tombol tema seragam: lebar penuh, tinggi 64dp,
 * jarak antar tombol sama, gaya tombol utama seperti Ular Tangga.
 */
class TekaTekiStartActivity : AppCompatActivity() {

    private lateinit var txtInfo: TextView
    private val tombolTema = mutableMapOf<String, Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TekaTekiDataLoader.muat(this)
        setContentView(R.layout.tekateki_start_activity)
        txtInfo = findViewById(R.id.tekatekiStartInfo)

        val wadahTema = findViewById<LinearLayout>(R.id.tekatekiStartTemaContainer)
        val tinggiTema = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 64f, resources.displayMetrics
        ).toInt()
        val tepi = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 16f, resources.displayMetrics
        ).toInt()
        val jarak = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 12f, resources.displayMetrics
        ).toInt()
        for (tema in TekaTekiTema.daftar) {
            val tombol = Button(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, tinggiTema
                ).apply {
                    leftMargin = tepi
                    rightMargin = tepi
                    bottomMargin = jarak
                }
                setBackgroundResource(R.drawable.game_bg_btn_primary)
                setTextColor(ContextCompat.getColor(this@TekaTekiStartActivity, R.color.game_white))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                typeface = Typeface.DEFAULT_BOLD
                setOnClickListener { bukaTema(tema.id) }
            }
            tombolTema[tema.id] = tombol
            wadahTema.addView(tombol)
        }

        findViewById<Button>(R.id.tekatekiStartBantuan).apply {
            contentDescription = "Bantuan cara bermain Teka-Teki"
            setOnClickListener {
                startActivity(Intent(this@TekaTekiStartActivity, TekaTekiHelpActivity::class.java))
            }
        }
        findViewById<Button>(R.id.tekatekiStartKembali).apply {
            contentDescription = "Kembali ke menu utama"
            setOnClickListener { finish() }
        }
    }

    override fun onResume() {
        super.onResume()
        segarkan()
    }

    private fun segarkan() {
        var adaTerakhir = false
        for ((id, tombol) in tombolTema) {
            val tema = TekaTekiTema.byId(id)
            val p = TekaTekiProgress.create(this, id)
            if (p.hasPlayed) {
                adaTerakhir = true
                tombol.text = "Tema ${tema.nama} — Level ${p.currentLevel}"
                tombol.contentDescription =
                    "Tema ${tema.nama}, terakhir main level ${p.currentLevel}. Ketuk dua kali untuk melanjutkan tema ini."
            } else {
                tombol.text = "Tema ${tema.nama}"
                tombol.contentDescription =
                    "Tema ${tema.nama}. Ketuk dua kali untuk mulai bermain tema ini."
            }
        }
        val temaTerakhir = TekaTekiTema.byId(TekaTekiProgress.temaTerakhir(this))
        val pTerakhir = TekaTekiProgress.create(this, temaTerakhir.id)
        val teks = if (adaTerakhir && pTerakhir.hasPlayed) {
            "Teka-Teki. Terakhir main: Tema ${temaTerakhir.nama}, Level ${pTerakhir.currentLevel}. " +
                "Ketuk tema untuk melanjutkan, atau pilih tema lain untuk memainkannya."
        } else {
            TekaTekiHelp.INTRO
        }
        txtInfo.text = teks
        txtInfo.contentDescription = teks
    }

    private fun bukaTema(temaId: String) {
        TekaTekiProgress.simpanTemaTerakhir(this, temaId)
        val p = TekaTekiProgress.create(this, temaId)
        val level = if (p.hasPlayed) p.currentLevel else 1
        startActivity(
            Intent(this, TekaTekiActivity::class.java)
                .putExtra(LevelProgress.EXTRA_LEVEL, level)
                .putExtra(LevelProgress.EXTRA_THEME, temaId)
        )
    }
}
