package com.pla.game.memori

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/** Layar Memori Pasangan: hanya tampilan. Logika di MemoriEngine, susunan per level di MemoriLevel, progres di MemoriProgress. */
class MemoriActivity : AppCompatActivity() {
    private val engine = MemoriEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private val kartuBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.memori_activity)
        progress = MemoriProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.memoriStatus)
        btnBerikutnya = findViewById(R.id.memoriBerikutnya)
        for (i in 0..11) {
            val b = findViewById<Button>(resources.getIdentifier("memoriKartu$i", "id", packageName))
            kartuBtn.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.memoriMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        MemoriNavigation.setup(this, findViewById(R.id.memoriKembali), findViewById(R.id.memoriBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.memoriSuara), "Memori Pasangan")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        segarkan()
        setStatus("Level $level. Ada ${engine.jumlahPasangan()} pasang kartu. Ketuk kartu untuk membukanya. Kamu menang bila semua pasangan kartu ditemukan.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, MemoriActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun ketuk(posisi: Int) {
        if (levelSelesai) return
        when (val hasil = engine.buka(posisi)) {
            is MemoriEngine.Hasil.BukaPertama -> {
                suara.balik()
                segarkan()
                setStatus("Kartu nomor ${posisi + 1} terbuka: ${hasil.nama}. Buka satu kartu lagi untuk mencari pasangannya.")
            }
            is MemoriEngine.Hasil.Pasangan -> {
                suara.benar()
                segarkan()
                if (hasil.selesai) {
                    suara.selesaiLevel()
                    levelSelesai = true
                    progress.completeLevel(level, 10)
                    btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                    btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                    btnBerikutnya.visibility = View.VISIBLE
                    setStatus("Selamat! Semua ${engine.jumlahPasangan()} pasang ditemukan. Level $level selesai! Level ${level + 1} sudah terbuka.")
                } else {
                    setStatus("Pasangan ditemukan: ${hasil.nama}. Sudah ${engine.jumlahPasanganKetemu()} dari ${engine.jumlahPasangan()} pasang.")
                }
            }
            is MemoriEngine.Hasil.Beda -> {
                suara.salah()
                segarkan()
                setStatus("Bukan pasangan. Kartu pertama ${hasil.nama1}, kartu kedua ${hasil.nama2}. Keduanya ditutup lagi.")
            }
            MemoriEngine.Hasil.Abaikan -> { suara.klik(); setStatus("Kartu itu sudah terbuka atau sudah berpasangan.") }
        }
    }

    private fun segarkan() {
        for (i in 0..11) {
            val b = kartuBtn[i]
            if (i >= engine.kartu.size) { b.visibility = View.GONE; continue }
            b.visibility = View.VISIBLE
            when {
                i in engine.ketemu -> { b.text = engine.kartu[i]; b.contentDescription = "Kartu nomor ${i + 1}, ${engine.kartu[i]}, sudah berpasangan" }
                i in engine.terbuka -> { b.text = engine.kartu[i]; b.contentDescription = "Kartu nomor ${i + 1}, terbuka, ${engine.kartu[i]}" }
                else -> { b.text = "?"; b.contentDescription = "Kartu nomor ${i + 1}, masih tertutup" }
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
