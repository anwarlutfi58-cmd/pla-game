package com.pla.game.perangkapal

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
 * Layar Perang Kapal: kisi tombol sel berlabel koordinat baris-kolom.
 * Logika di PerangKapalEngine, peta di PerangKapalLevel.
 */
class PerangKapalActivity : AppCompatActivity() {
    private val engine = PerangKapalEngine()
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
        setContentView(R.layout.perangkapal_activity)
        progress = PerangKapalProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.perangkapalStatus)
        btnBerikutnya = findViewById(R.id.perangkapalBerikutnya)
        grid = findViewById(R.id.perangkapalGrid)
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.perangkapalMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        PerangKapalNavigation.setup(this, findViewById(R.id.perangkapalKembali), findViewById(R.id.perangkapalBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.perangkapalSuara), "Perang Kapal")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        bangunKisi()
        setStatus("Level $level. Lautan ${engine.ukuran} kali ${engine.ukuran}. Ada ${engine.kapal.size} kapal lawan dengan total ${engine.totalSelKapal()} sel. Kamu punya ${engine.batas()} tembakan. Tembak sel untuk mencari kapal. Kamu menang bila semua kapal tenggelam sebelum tembakanmu habis.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, PerangKapalActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun bangunKisi() {
        grid.removeAllViews()
        selBtn.clear()
        grid.columnCount = engine.ukuran
        val ukuranPx = (resources.displayMetrics.widthPixels - 64) / engine.ukuran
        for (i in 0 until engine.ukuran * engine.ukuran) {
            val b = Button(this).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = ukuranPx
                    height = ukuranPx
                    setMargins(2, 2, 2, 2)
                }
                textSize = 14f
                setOnClickListener { tembak(i) }
            }
            selBtn.add(b)
            grid.addView(b)
        }
        segarkan()
    }

    private fun tembak(posisi: Int) {
        if (levelSelesai) return
        val r = posisi / engine.ukuran + 1
        val c = posisi % engine.ukuran + 1
        when (engine.tembak(posisi)) {
            0 -> {
                suara.klik()
                setStatus("Sel baris $r kolom $c sudah pernah ditembak. Pilih sel lain.")
                return
            }
            1 -> {
                suara.balik()
                segarkan()
                if (engine.batasHabis()) {
                    suara.kalah()
                    setStatus("Meleset, hanya air. Batas ${engine.batas()} tembakan habis dan masih ada kapal yang belum tenggelam. Level $level gagal. Tekan Ulangi Level Ini.")
                } else {
                    setStatus("Meleset, hanya air di baris $r kolom $c. Tembakan ke-${engine.tembakan} dari ${engine.batas()}.")
                }
            }
            2 -> {
                suara.benar()
                segarkan()
                setStatus("KENA! Kapal musuh terbakar di baris $r kolom $c! Sudah ${engine.kenaCount()} dari ${engine.totalSelKapal()} sel kapal kena. Tembakan ke-${engine.tembakan} dari ${engine.batas()}.")
            }
            3 -> {
                suara.benar()
                segarkan()
                if (engine.semuaTenggelam()) {
                    levelSelesai = true
                    progress.completeLevel(level, 10)
                    suara.selesaiLevel()
                    btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                    btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                    btnBerikutnya.visibility = View.VISIBLE
                    setStatus("Kapal musuh tenggelam dan terbakar di baris $r kolom $c! Semua ${engine.kapal.size} kapal lawan tenggelam dalam ${engine.tembakan} tembakan. Level $level selesai! Level ${level + 1} sudah terbuka.")
                } else {
                    setStatus("Satu kapal musuh tenggelam dan terbakar di baris $r kolom $c! Masih ada kapal lain. Sudah ${engine.kenaCount()} dari ${engine.totalSelKapal()} sel kapal kena.")
                }
            }
        }
    }

    private fun segarkan() {
        val kapalSel = engine.kapal.flatten().toSet()
        // Indeks kapal yang sudah tenggelam (semua selnya sudah ditembak),
        // supaya sel kapal yang tenggelam tampil beda dari kapal yang baru kena.
        val kapalTenggelam = engine.kapal.withIndex()
            .filter { it.value.all { s -> s in engine.sudahDitembak } }
            .map { it.index }.toSet()
        val selKeKapal = mutableMapOf<Int, Int>()
        engine.kapal.forEachIndexed { i, sel -> for (s in sel) selKeKapal[s] = i }
        val biruLaut = getColor(R.color.perangkapal_laut)
        val merahKena = getColor(R.color.perangkapal_kena)
        val biruMuda = getColor(R.color.perangkapal_meleset)
        val unguTenggelam = getColor(R.color.perangkapal_tenggelam)
        val putih = getColor(R.color.game_white)
        for (i in 0 until engine.ukuran * engine.ukuran) {
            val b = selBtn[i]
            val r = i / engine.ukuran + 1
            val c = i % engine.ukuran + 1
            when {
                i !in engine.sudahDitembak -> {
                    b.text = ""
                    b.textSize = 14f
                    b.setTextColor(putih)
                    b.setBackgroundColor(biruLaut)
                    b.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.perangkapal_ombak, 0, 0)
                    b.contentDescription = "Baris $r kolom $c, belum ditembak, air biru"
                    b.isEnabled = true
                }
                i in kapalSel && selKeKapal[i] in kapalTenggelam -> {
                    b.text = "X"
                    b.textSize = 16f
                    b.setTypeface(null, android.graphics.Typeface.BOLD)
                    b.setTextColor(putih)
                    b.setBackgroundColor(unguTenggelam)
                    b.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.perangkapal_kapal_tenggelam, 0, 0)
                    b.contentDescription = "Baris $r kolom $c, kapal sudah tenggelam dan terbakar, ungu"
                    b.isEnabled = false
                }
                i in kapalSel -> {
                    b.text = "X"
                    b.textSize = 16f
                    b.setTypeface(null, android.graphics.Typeface.BOLD)
                    b.setTextColor(putih)
                    b.setBackgroundColor(merahKena)
                    b.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.perangkapal_kapal_kena, 0, 0)
                    b.contentDescription = "Baris $r kolom $c, kena kapal, kapal terbakar, merah"
                    b.isEnabled = false
                }
                else -> {
                    b.text = "~"
                    b.textSize = 16f
                    b.setTypeface(null, android.graphics.Typeface.BOLD)
                    b.setTextColor(putih)
                    b.setBackgroundColor(biruMuda)
                    b.setCompoundDrawablesWithIntrinsicBounds(0, R.drawable.perangkapal_ombak, 0, 0)
                    b.contentDescription = "Baris $r kolom $c, meleset, hanya air, biru muda"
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
