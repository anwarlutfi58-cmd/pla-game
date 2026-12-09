package com.pla.game.tebakwarna

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/**
 * Layar Tebak Warna: contoh warna ditampilkan, pemain memilih ubin
 * berwarna yang cocok. Ubin adalah tombol berwarna; untuk TalkBack
 * tiap ubin diumumkan nama warnanya. Logika di TebakWarnaEngine,
 * soal di TebakWarnaLevel, data warna di TebakWarnaData.
 */
class TebakWarnaActivity : AppCompatActivity() {
    private val engine = TebakWarnaEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private lateinit var contoh: View
    private lateinit var grid: GridLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakwarna_activity)
        progress = TebakWarnaProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.tebakwarnaStatus)
        btnBerikutnya = findViewById(R.id.tebakwarnaBerikutnya)
        contoh = findViewById(R.id.tebakwarnaContoh)
        grid = findViewById(R.id.tebakwarnaGrid)
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.tebakwarnaMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        TebakWarnaNavigation.setup(this, findViewById(R.id.tebakwarnaKembali), findViewById(R.id.tebakwarnaBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.tebakwarnaSuara), "Tebak Warna")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        tampilkanSoal()
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, TebakWarnaActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun tampilkanSoal() {
        val soal = engine.soalKini()
        contoh.background = GradientDrawable().apply {
            setColor(soal.target.argb)
            cornerRadius = 24f
            setStroke(3, Color.DKGRAY)
        }
        grid.removeAllViews()
        // Pilihan warna disusun sebagai DAFTAR VERTIKAL: satu ubin per
        // baris selebar layar (perintah Lutfi 9 Des 2026), bukan grid
        // bersebelahan, supaya tiap pilihan satu pengumuman TalkBack utuh.
        grid.columnCount = 1
        val lebar = resources.displayMetrics.widthPixels - 96
        for (warna in soal.pilihan) {
            val b = Button(this).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = lebar
                    height = 120
                    setMargins(4, 4, 4, 4)
                }
                background = GradientDrawable().apply {
                    setColor(warna.argb)
                    cornerRadius = 20f
                    setStroke(3, Color.DKGRAY)
                }
                text = warna.nama
                setTextColor(TebakWarnaData.teksDiAtas(warna.argb))
                textSize = 18f
                contentDescription = "Ubin warna ${warna.nama}"
                setOnClickListener { pilih(warna) }
            }
            grid.addView(b)
        }
        setStatus("Level $level, soal ke-${engine.posisi + 1} dari ${engine.soal.size}. Cari warna ${soal.target.nama}. Pilih ubin yang warnanya ${soal.target.nama}.")
    }

    private fun pilih(warna: TebakWarnaData.Warna) {
        if (levelSelesai) return
        val target = engine.soalKini().target
        if (engine.pilih(warna)) {
            suara.benar()
            if (engine.selesai()) {
                levelSelesai = true
                progress.completeLevel(level, 10)
                suara.selesaiLevel()
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("Semua warna berhasil dicocokkan. Level $level selesai! Level ${level + 1} sudah terbuka.")
            } else {
                tampilkanSoal()
                setStatus("Benar, itu warna ${target.nama}. Soal berikutnya: cari warna ${engine.soalKini().target.nama}.")
            }
        } else {
            suara.salah()
            setStatus("Ubin itu warna ${warna.nama}, bukan ${target.nama}. Cari ubin warna ${target.nama}.")
        }
    }

    override fun onDestroy() {
        suara.release()
        super.onDestroy()
    }

    override fun onPause() {
        super.onPause()
        if (!levelSelesai) progress.setCurrent(level)
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
