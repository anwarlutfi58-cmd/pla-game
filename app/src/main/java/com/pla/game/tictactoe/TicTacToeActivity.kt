package com.pla.game.tictactoe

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

/** Layar Tic-Tac-Toe: hanya tampilan. Logika di TicTacToeEngine, tantangan per level di TicTacToeLevel, progres di TicTacToeProgress. */
class TicTacToeActivity : AppCompatActivity() {
    private val engine = TicTacToeEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private val sel = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tictactoe_activity)
        progress = TicTacToeProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.tictactoeStatus)
        btnBerikutnya = findViewById(R.id.tictactoeBerikutnya)
        for (i in 0..8) {
            val b = findViewById<Button>(resources.getIdentifier("tictactoeSel$i", "id", packageName))
            sel.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.tictactoeMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        TicTacToeNavigation.setup(this, findViewById(R.id.tictactoeKembali), findViewById(R.id.tictactoeBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.tictactoeSuara), "Tic-Tac-Toe")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.reset(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        segarkan("Level $level. Papan awal sudah terisi sebagian. Giliran kamu, pilih kotak kosong untuk menaruh X. Menang untuk menyelesaikan level.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, TicTacToeActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun ketuk(posisi: Int) {
        if (levelSelesai) return
        if (!engine.taruhPemain(posisi)) {
            suara.salah()
            if (!engine.selesai) setStatus("Kotak ${engine.namaPosisi(posisi)} sudah terisi. Pilih kotak lain.")
            return
        }
        suara.klik()
        if (engine.selesai) { akhir(); return }
        val posKomputer = engine.langkahKomputer()
        if (engine.selesai) { akhir(); return }
        segarkan("Komputer menaruh O di ${engine.namaPosisi(posKomputer)}. Giliran kamu.")
    }

    private fun akhir() {
        segarkan("")
        when (engine.pemenang()) {
            'X' -> {
                suara.menang()
                levelSelesai = true
                progress.completeLevel(level, 10)
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("Selamat, kamu menang! Level $level selesai! Level ${level + 1} sudah terbuka.")
            }
            'O' -> { suara.kalah(); setStatus("Komputer menang dengan tiga O sebaris. Level $level belum selesai. Tekan Ulangi Level Ini untuk mencoba lagi.") }
            else -> { suara.salah(); setStatus("Permainan seri. Level $level belum selesai. Tekan Ulangi Level Ini untuk mencoba lagi.") }
        }
    }

    private fun segarkan(pesan: String) {
        for (i in 0..8) {
            val isi = engine.papan[i]
            sel[i].text = if (isi == ' ') "" else isi.toString()
            sel[i].contentDescription = "Kotak ${engine.namaPosisi(i)}, " + if (isi == ' ') "kosong" else "terisi $isi"
        }
        if (pesan.isNotEmpty()) setStatus(pesan)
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
