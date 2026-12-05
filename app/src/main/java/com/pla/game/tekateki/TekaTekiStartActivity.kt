package com.pla.game.tekateki

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress

/**
 * Layar pilihan Teka-Teki sebelum bermain: pilih tema dulu (permainan
 * berlanjut di tema yang sama), lalu lanjutkan level tema itu, pilih
 * level lewat nomor, atau mulai dari awal. Progres disimpan per tema.
 */
class TekaTekiStartActivity : AppCompatActivity() {

    private var temaId: String = TekaTekiTema.daftar.first().id
    private lateinit var progress: LevelProgress
    private lateinit var txtInfo: TextView
    private lateinit var btnLanjutkan: Button
    private lateinit var inputLevel: EditText
    private val tombolTema = mutableMapOf<String, Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tekateki_start_activity)
        temaId = TekaTekiProgress.temaTerakhir(this)
        txtInfo = findViewById(R.id.tekatekiStartInfo)
        btnLanjutkan = findViewById(R.id.tekatekiStartLanjutkan)
        inputLevel = findViewById(R.id.tekatekiStartInput)

        val wadahTema = findViewById<LinearLayout>(R.id.tekatekiStartTemaContainer)
        for (tema in TekaTekiTema.daftar) {
            val tombol = Button(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = 8 }
                minHeight = 56
                setOnClickListener { pilihTema(tema.id) }
            }
            tombolTema[tema.id] = tombol
            wadahTema.addView(tombol)
        }

        btnLanjutkan.setOnClickListener { bukaLevel(progress.currentLevel) }
        findViewById<Button>(R.id.tekatekiStartBuka).apply {
            contentDescription = "Buka level tema terpilih yang diketik, bila sudah terbuka"
            setOnClickListener {
                val nomor = inputLevel.text.toString().toIntOrNull()
                when {
                    nomor == null -> umumkan("Ketik dulu nomor level dari 1 sampai ${LevelProgress.MAX_LEVEL}, lalu tekan Buka Level.")
                    nomor < 1 || nomor > LevelProgress.MAX_LEVEL -> umumkan("Nomor level harus antara 1 dan ${LevelProgress.MAX_LEVEL}.")
                    nomor > progress.highestUnlocked -> umumkan("Level $nomor tema ini belum terbuka. Level tertinggi yang terbuka adalah ${progress.highestUnlocked}.")
                    else -> { progress.setCurrent(nomor); bukaLevel(nomor) }
                }
            }
        }
        findViewById<Button>(R.id.tekatekiStartAwal).apply {
            contentDescription = "Main Teka-Teki tema terpilih dari level 1"
            setOnClickListener { progress.setCurrent(1); bukaLevel(1) }
        }
        findViewById<Button>(R.id.tekatekiStartBantuan).apply {
            contentDescription = "Bantuan cara bermain Teka-Teki"
            setOnClickListener { startActivity(Intent(this@TekaTekiStartActivity, TekaTekiHelpActivity::class.java)) }
        }
        findViewById<Button>(R.id.tekatekiStartKembali).apply {
            contentDescription = "Kembali ke menu utama"
            setOnClickListener { finish() }
        }
        pilihTema(temaId)
    }

    override fun onResume() {
        super.onResume()
        segarkan()
    }

    private fun pilihTema(id: String) {
        temaId = id
        TekaTekiProgress.simpanTemaTerakhir(this, id)
        progress = TekaTekiProgress.create(this, id)
        segarkan()
    }

    private fun segarkan() {
        val tema = TekaTekiTema.byId(temaId)
        for ((id, tombol) in tombolTema) {
            val t = TekaTekiTema.byId(id)
            val p = TekaTekiProgress.create(this, id)
            val terpilih = id == temaId
            tombol.text = (if (terpilih) "Tema dipilih: " else "Tema: ") + t.nama + " (level ${p.currentLevel})"
            tombol.contentDescription = "Tema ${t.nama}, level tersimpan ${p.currentLevel} dari ${LevelProgress.MAX_LEVEL}" +
                if (terpilih) ". Tema ini sedang dipilih." else ". Ketuk dua kali untuk memilih tema ini."
        }
        val teks = "Teka-Teki tema ${tema.nama}. Kamu berada di level ${progress.currentLevel} tema ini. " +
            "Level tertinggi yang sudah terbuka: ${progress.highestUnlocked} dari ${LevelProgress.MAX_LEVEL}. " +
            "Skor total tema ini ${progress.totalScore}. Permainan akan berlanjut di tema ${tema.nama}."
        txtInfo.text = teks
        txtInfo.contentDescription = teks
        btnLanjutkan.text = "Lanjutkan Level ${progress.currentLevel} — Tema ${tema.nama}"
        btnLanjutkan.contentDescription = "Lanjutkan Teka-Teki tema ${tema.nama} di level ${progress.currentLevel}"
    }

        private fun umumkan(teks: String) {
        txtInfo.text = teks
        txtInfo.contentDescription = teks
    }

    private fun bukaLevel(nomor: Int) {
        startActivity(
            Intent(this, TekaTekiActivity::class.java)
                .putExtra(LevelProgress.EXTRA_LEVEL, nomor)
                .putExtra(LevelProgress.EXTRA_THEME, temaId)
        )
    }
}
