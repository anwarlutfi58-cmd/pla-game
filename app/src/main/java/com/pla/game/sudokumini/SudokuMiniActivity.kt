package com.pla.game.sudokumini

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

/** Layar Sudoku Mini: hanya tampilan. Logika di SudokuMiniEngine, soal per level di SudokuMiniLevel, progres di SudokuMiniProgress. */
class SudokuMiniActivity : AppCompatActivity() {
    private val engine = SudokuMiniEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private val selBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sudokumini_activity)
        progress = SudokuMiniProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.sudokuminiStatus)
        btnBerikutnya = findViewById(R.id.sudokuminiBerikutnya)
        for (i in 0..15) {
            val b = findViewById<Button>(resources.getIdentifier("sudokuminiSel$i", "id", packageName))
            selBtn.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        findViewById<Button>(R.id.sudokuminiPeriksa).setOnClickListener { periksa() }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.sudokuminiMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        SudokuMiniNavigation.setup(this, findViewById(R.id.sudokuminiKembali), findViewById(R.id.sudokuminiBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.sudokuminiSuara), "Sudoku Mini")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        segarkan()
        setStatus("Level $level. Sudoku baru. Ketuk sel kosong untuk mengganti angka dari kosong, 1, 2, 3, 4. Sel bawaan soal tidak bisa diubah.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, SudokuMiniActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun ketuk(posisi: Int) {
        if (levelSelesai) return
        if (!engine.ketuk(posisi)) {
            suara.salah()
            setStatus("Sel baris ${posisi / 4 + 1} kolom ${posisi % 4 + 1} adalah angka bawaan soal, tidak bisa diubah.")
            return
        }
        suara.klik()
        segarkan()
        val isi = engine.sel[posisi]
        setStatus("Sel baris ${posisi / 4 + 1} kolom ${posisi % 4 + 1} sekarang " + if (isi == 0) "kosong." else "angka $isi.")
    }

    private fun periksa() {
        val pesan = engine.periksa()
        if (engine.semuaBenar()) suara.benar() else suara.salah()
        if (engine.semuaBenar() && !levelSelesai) {
            suara.selesaiLevel()
            levelSelesai = true
            progress.completeLevel(level, 10)
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("$pesan Level $level selesai! Level ${level + 1} sudah terbuka.")
        } else {
            setStatus(pesan)
        }
    }

    private fun segarkan() {
        for (i in 0..15) {
            val isi = engine.sel[i]
            selBtn[i].text = if (isi == 0) "" else isi.toString()
            selBtn[i].contentDescription = "Sel baris ${i / 4 + 1} kolom ${i % 4 + 1}, " +
                (if (engine.bawaan[i]) "angka bawaan $isi" else if (isi == 0) "kosong" else "angka $isi")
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
