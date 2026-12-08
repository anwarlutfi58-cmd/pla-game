package com.pla.game.tebakkata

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

/** Layar Tebak Kata: hanya tampilan. Logika di TebakKataEngine, bank kata di file TebakKataData per kategori, progres di TebakKataProgress. */
class TebakKataActivity : AppCompatActivity() {
    private val engine = TebakKataEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var txtTampilan: TextView
    private lateinit var txtPetunjuk: TextView
    private lateinit var input: EditText
    private lateinit var btnBerikutnya: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakkata_activity)
        progress = TebakKataProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.tebakkataStatus)
        txtTampilan = findViewById(R.id.tebakkataTampilan)
        txtPetunjuk = findViewById(R.id.tebakkataPetunjuk)
        input = findViewById(R.id.tebakkataInput)
        btnBerikutnya = findViewById(R.id.tebakkataBerikutnya)
        findViewById<Button>(R.id.tebakkataTombol).setOnClickListener { kirim() }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.tebakkataMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        TebakKataNavigation.setup(this, findViewById(R.id.tebakkataKembali), findViewById(R.id.tebakkataBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.tebakkataSuara), "Tebak Kata")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        input.text.clear()
        btnBerikutnya.visibility = View.GONE
        segarkan()
        setStatus("Level $level. Kata baru sudah dipilih. ${engine.target.petunjuk} Nyawa kamu ${engine.nyawa}.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, TebakKataActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun kirim() {
        if (engine.selesai) { setStatus("Level ini sudah selesai. Tekan Level Berikutnya atau Ulangi Level Ini."); return }
        val teks = input.text.toString().trim().uppercase()
        if (teks.length != 1 || !teks[0].isLetter()) {
            suara.salah()
            setStatus("Ketik tepat satu huruf dulu, lalu tekan Tebak Huruf.")
            return
        }
        val pesan = engine.tebak(teks[0])
        input.text.clear()
        segarkan()
        when {
            pesan.startsWith("Benar, huruf") -> suara.benar()
            pesan.startsWith("Huruf") && pesan.contains("tidak ada") -> suara.salah()
            pesan.startsWith("Nyawa habis") -> { suara.salah(); suara.kalah() }
            pesan.contains("sudah pernah ditebak") -> suara.klik()
        }
        if (engine.selesai && engine.menang) {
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
        txtTampilan.text = engine.tampilan()
        txtTampilan.contentDescription = "Kata saat ini: ${engine.tampilan()}"
        txtPetunjuk.text = "Petunjuk: ${engine.target.petunjuk}"
        txtPetunjuk.contentDescription = "Petunjuk: ${engine.target.petunjuk}"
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
