package com.pla.game.susunkata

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

/**
 * Layar Susun Kata: huruf teracak ditampilkan, pemain mengetik susunan
 * yang benar. Logika di SusunKataEngine, soal di SusunKataLevel.
 */
class SusunKataActivity : AppCompatActivity() {
    private val engine = SusunKataEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var input: EditText
    private lateinit var btnBerikutnya: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.susunkata_activity)
        progress = SusunKataProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.susunkataStatus)
        input = findViewById(R.id.susunkataInput)
        btnBerikutnya = findViewById(R.id.susunkataBerikutnya)
        findViewById<Button>(R.id.susunkataPeriksa).setOnClickListener { periksa() }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.susunkataMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        SusunKataNavigation.setup(this, findViewById(R.id.susunkataKembali), findViewById(R.id.susunkataBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.susunkataSuara), "Susun Kata")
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
        startActivity(Intent(this, SusunKataActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun tampilkanSoal() {
        val soal = engine.soalKini()
        input.text.clear()
        setStatus("Level $level, kata ke-${engine.posisi + 1} dari ${engine.soal.size}. Huruf teracak: ${soal.acakan.uppercase()}. Petunjuk: ${soal.kata.petunjuk} Ketik susunan yang benar.")
    }

    private fun periksa() {
        if (levelSelesai) return
        val jawaban = input.text.toString()
        if (jawaban.isBlank()) {
            suara.salah()
            setStatus("Ketik dulu susunan katamu di kolom jawaban, lalu tekan Periksa.")
            return
        }
        val kataBenar = engine.soalKini().kata.kata
        if (engine.periksa(jawaban)) {
            suara.benar()
            if (engine.selesai()) {
                levelSelesai = true
                progress.completeLevel(level, 10)
                suara.selesaiLevel()
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("Semua kata berhasil disusun. Level $level selesai! Level ${level + 1} sudah terbuka.")
            } else {
                tampilkanSoal()
                setStatus("Benar, kata itu adalah $kataBenar. Lanjut ke kata berikutnya. Huruf teracak: ${engine.soalKini().acakan.uppercase()}. Petunjuk: ${engine.soalKini().kata.petunjuk}")
            }
        } else {
            suara.salah()
            setStatus("Susunan $jawaban belum benar. Hurufnya tetap: ${engine.soalKini().acakan.uppercase()}. Coba susun lagi.")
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
