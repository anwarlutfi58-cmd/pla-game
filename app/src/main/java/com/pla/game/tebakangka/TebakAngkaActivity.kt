package com.pla.game.tebakangka

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/** Layar Tebak Angka: hanya tampilan. Logika di TebakAngkaEngine, progres di TebakAngkaProgress. */
class TebakAngkaActivity : AppCompatActivity() {
    private val engine = TebakAngkaEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var input: EditText
    private lateinit var btnBerikutnya: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakangka_activity)
        progress = TebakAngkaProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.tebakangkaStatus)
        input = findViewById(R.id.tebakangkaInput)
        btnBerikutnya = findViewById(R.id.tebakangkaBerikutnya)
        findViewById<Button>(R.id.tebakangkaTombol).setOnClickListener { kirim() }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.tebakangkaMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        TebakAngkaNavigation.setup(this, findViewById(R.id.tebakangkaKembali), findViewById(R.id.tebakangkaBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.tebakangkaSuara), "Tebak Angka")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        input.text.clear()
        input.hint = "Ketik angka 1 sampai ${engine.rentang}"
        input.contentDescription = "Kolom ketik tebakan angka dari 1 sampai ${engine.rentang}"
        btnBerikutnya.visibility = View.GONE
        setStatus("Level $level. Aku sudah memilih angka rahasia dari 1 sampai ${engine.rentang}. Silakan tebak.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, TebakAngkaActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun kirim() {
        if (engine.selesai) { setStatus("Level ini sudah selesai. Tekan Level Berikutnya atau Ulangi Level Ini."); return }
        val angka = input.text.toString().toIntOrNull()
        if (angka == null || angka !in 1..engine.rentang) {
            suara.salah()
            setStatus("Ketik dulu angka dari 1 sampai ${engine.rentang}, lalu tekan Tebak.")
            return
        }
        val pesan = engine.tebak(angka)
        input.text.clear()
        if (engine.selesai) {
            suara.benar()
            suara.selesaiLevel()
            levelSelesai = true
            progress.completeLevel(level, 10)
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("$pesan Level $level selesai! Level ${level + 1} sudah terbuka.")
        } else {
            suara.klik()
            setStatus(pesan)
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
