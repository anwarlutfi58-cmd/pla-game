package com.pla.game.ranjau

import android.content.Intent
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
 * Layar Ranjau: kisi tombol sel berlabel koordinat. Logika di
 * RanjauEngine, susunan di RanjauLevel, progres di RanjauProgress.
 */
class RanjauActivity : AppCompatActivity() {
    private val engine = RanjauEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private lateinit var grid: GridLayout
    private val selBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.ranjau_activity)
        progress = RanjauProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.ranjauStatus)
        btnBerikutnya = findViewById(R.id.ranjauBerikutnya)
        grid = findViewById(R.id.ranjauGrid)
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.ranjauMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        RanjauNavigation.setup(this, findViewById(R.id.ranjauKembali), findViewById(R.id.ranjauBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.ranjauSuara), "Ranjau")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        bangunKisi()
        setStatus("Level $level. Papan ${engine.ukuran} kali ${engine.ukuran} dengan ${engine.jumlahRanjau()} ranjau tersembunyi. Buka sel aman satu per satu. Kamu menang bila semua sel aman terbuka tanpa satu pun sel ranjau yang terbuka.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, RanjauActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun bangunKisi() {
        grid.removeAllViews()
        selBtn.clear()
        grid.columnCount = engine.ukuran
        val ukuranPx = (resources.displayMetrics.widthPixels - 64) / engine.ukuran
        for (i in 0 until engine.totalSel()) {
            val b = Button(this).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = ukuranPx
                    height = ukuranPx
                    setMargins(2, 2, 2, 2)
                }
                textSize = 16f
                setOnClickListener { ketuk(i) }
            }
            selBtn.add(b)
            grid.addView(b)
        }
        segarkan()
    }

    private fun ketuk(posisi: Int) {
        if (levelSelesai || engine.kenaRanjau || engine.terbuka[posisi]) return
        val aman = engine.buka(posisi)
        if (!aman) {
            suara.kalah()
            segarkan()
            setStatus("Kena ranjau di baris ${posisi / engine.ukuran + 1} kolom ${posisi % engine.ukuran + 1}! Level $level gagal. Tekan Ulangi Level Ini untuk mencoba lagi.")
            return
        }
        suara.balik()
        segarkan()
        if (engine.selesai()) {
            levelSelesai = true
            progress.completeLevel(level, 10)
            suara.selesaiLevel()
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("Semua sel aman terbuka dan ${engine.jumlahRanjau()} ranjau terhindar. Level $level selesai! Level ${level + 1} sudah terbuka.")
        } else {
            val angka = engine.angkaDi(posisi)
            val ket = if (angka == 0) "kosong, daerah aman terbuka" else "angka $angka, ada $angka ranjau di sekitarnya"
            setStatus("Sel baris ${posisi / engine.ukuran + 1} kolom ${posisi % engine.ukuran + 1} terbuka: $ket. Sudah ${engine.selAmanTerbuka()} sel aman terbuka.")
        }
    }

    private fun segarkan() {
        for (i in 0 until engine.totalSel()) {
            val b = selBtn[i]
            val r = i / engine.ukuran + 1
            val c = i % engine.ukuran + 1
            when {
                !engine.terbuka[i] -> {
                    b.text = ""
                    b.contentDescription = "Baris $r kolom $c, belum dibuka"
                    b.isEnabled = true
                }
                engine.isRanjau(i) -> {
                    b.text = "X"
                    b.contentDescription = "Baris $r kolom $c, ranjau"
                    b.isEnabled = false
                }
                else -> {
                    val angka = engine.angkaDi(i)
                    b.text = if (angka == 0) "" else angka.toString()
                    b.contentDescription = "Baris $r kolom $c, terbuka, " +
                        if (angka == 0) "tidak ada ranjau di sekitar" else "angka $angka"
                    b.isEnabled = false
                }
            }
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
