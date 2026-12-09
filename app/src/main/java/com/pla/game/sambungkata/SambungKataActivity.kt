package com.pla.game.sambungkata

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

/**
 * Layar Sambung Kata: pilih kata sambungan yang benar dari 4 pilihan.
 * Logika di SambungKataEngine, rantai di SambungKataLevel.
 */
class SambungKataActivity : AppCompatActivity() {
    private val engine = SambungKataEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private val btnPilihan = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sambungkata_activity)
        progress = SambungKataProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.sambungkataStatus)
        btnBerikutnya = findViewById(R.id.sambungkataBerikutnya)
        for (i in 1..4) {
            val b = findViewById<Button>(resources.getIdentifier("sambungkataPilihan$i", "id", packageName))
            btnPilihan.add(b)
            b.setOnClickListener { pilih(b.text.toString()) }
        }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.sambungkataMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        SambungKataNavigation.setup(this, findViewById(R.id.sambungkataKembali), findViewById(R.id.sambungkataBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.sambungkataSuara), "Sambung Kata")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        tampilkanLangkah()
        setStatus("Level $level. Kata awal: ${engine.kataKini()}. Sambung dengan kata yang berawal huruf ${engine.hurufDibutuhkan()}. Target rantai ${engine.rantai.size} kata. Kamu menang bila rantai selesai sampai kata terakhir tanpa salah pilih.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, SambungKataActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun tampilkanLangkah() {
        val pilihan = engine.pilihan()
        for (i in 0..3) {
            btnPilihan[i].text = pilihan[i]
            btnPilihan[i].contentDescription = "Pilihan ${i + 1}: kata ${pilihan[i]}, berawal huruf ${pilihan[i].first()}"
            btnPilihan[i].isEnabled = true
        }
    }

    private fun pilih(kata: String) {
        if (levelSelesai || engine.gagal()) return
        if (engine.pilih(kata)) {
            suara.benar()
            if (engine.selesai()) {
                levelSelesai = true
                progress.completeLevel(level, 10)
                suara.selesaiLevel()
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("Rantai lengkap: ${engine.rantai.joinToString(" lalu ")}. Level $level selesai! Level ${level + 1} sudah terbuka.")
            } else {
                tampilkanLangkah()
                setStatus("Benar! Kata sekarang: ${engine.kataKini()}. Sambung dengan kata berawal huruf ${engine.hurufDibutuhkan()}. Rantai sudah ${engine.langkah + 1} dari ${engine.rantai.size} kata.")
            }
        } else {
            suara.salah()
            if (engine.gagal()) {
                suara.kalah()
                setStatus("Salah tiga kali. Level $level gagal. Tekan Ulangi Level Ini untuk mencoba lagi.")
            } else {
                setStatus("Kata $kata tidak berawal huruf ${engine.hurufDibutuhkan()}. Itu kesalahan ke-${engine.kesalahan} dari 3. Kata yang harus disambung tetap: ${engine.kataKini()}.")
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
