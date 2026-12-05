package com.pla.game.puzzlegeser

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress

/** Layar Puzzle Geser: hanya tampilan. Logika di PuzzleGeserEngine, progres di PuzzleGeserProgress. */
class PuzzleGeserActivity : AppCompatActivity() {
    private val engine = PuzzleGeserEngine()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private val ubinBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.puzzlegeser_activity)
        progress = PuzzleGeserProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.puzzlegeserStatus)
        btnBerikutnya = findViewById(R.id.puzzlegeserBerikutnya)
        for (i in 0..8) {
            val b = findViewById<Button>(resources.getIdentifier("puzzlegeserUbin$i", "id", packageName))
            ubinBtn.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.puzzlegeserMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        PuzzleGeserNavigation.setup(this, findViewById(R.id.puzzlegeserKembali), findViewById(R.id.puzzlegeserBantuan))
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        segarkan()
        setStatus("Level $level. Puzzle sudah diacak. Susun angka urut 1 sampai 8. Ketuk ubin di samping tempat kosong untuk menggesernya.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, PuzzleGeserActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun ketuk(posisi: Int) {
        if (levelSelesai) return
        if (engine.ubin[posisi] == 0) { setStatus("Itu tempat kosong. Ketuk ubin angka di sampingnya."); return }
        val angka = engine.ubin[posisi]
        if (!engine.geser(posisi)) {
            setStatus("Ubin angka $angka tidak bersebelahan dengan tempat kosong, jadi tidak bisa digeser.")
            return
        }
        segarkan()
        if (engine.selesai()) {
            levelSelesai = true
            progress.completeLevel(level, 10)
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("Selamat! Puzzle selesai dalam ${engine.langkah} langkah. Level $level selesai! Level ${level + 1} sudah terbuka.")
        } else {
            setStatus("Ubin angka $angka digeser. Sudah ${engine.langkah} langkah.")
        }
    }

    private fun segarkan() {
        for (i in 0..8) {
            val isi = engine.ubin[i]
            ubinBtn[i].text = if (isi == 0) "" else isi.toString()
            ubinBtn[i].contentDescription = "Posisi baris ${i / 3 + 1} kolom ${i % 3 + 1}, " + if (isi == 0) "tempat kosong" else "ubin angka $isi"
        }
    }

    override fun onPause() {
        super.onPause()
        if (!levelSelesai) progress.setCurrent(level)
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
