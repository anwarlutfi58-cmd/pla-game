package com.pla.game.batuguntingkertas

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

/** Layar Batu Gunting Kertas: hanya tampilan. Logika di BatuGuntingKertasEngine, pertandingan per level di BatuGuntingKertasLevel, progres di BatuGuntingKertasProgress. */
class BatuGuntingKertasActivity : AppCompatActivity() {
    private val engine = BatuGuntingKertasEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.batuguntingkertas_activity)
        progress = BatuGuntingKertasProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.batuguntingkertasStatus)
        btnBerikutnya = findViewById(R.id.batuguntingkertasBerikutnya)
        findViewById<Button>(R.id.batuguntingkertasBatu).setOnClickListener { main("Batu") }
        findViewById<Button>(R.id.batuguntingkertasGunting).setOnClickListener { main("Gunting") }
        findViewById<Button>(R.id.batuguntingkertasKertas).setOnClickListener { main("Kertas") }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.batuguntingkertasMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        BatuGuntingKertasNavigation.setup(this, findViewById(R.id.batuguntingkertasKembali), findViewById(R.id.batuguntingkertasBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.batuguntingkertasSuara), "Batu Gunting Kertas")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        setStatus("Level $level. Pertandingan sampai ${engine.targetMenang} kemenangan. Pilih Batu, Gunting, atau Kertas.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, BatuGuntingKertasActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun main(pilihan: String) {
        if (levelSelesai) return
        val pesan = engine.main(pilihan)
        when {
            pesan.startsWith("Kamu menang ronde") -> suara.benar()
            pesan.startsWith("Komputer menang ronde") -> suara.salah()
            pesan.startsWith("Seri") -> suara.balik()
        }
        if (engine.matchSelesai && engine.pemainMenang) {
            suara.menang()
            suara.selesaiLevel()
            levelSelesai = true
            progress.completeLevel(level, 10)
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("$pesan Level $level selesai! Level ${level + 1} sudah terbuka.")
        } else if (engine.matchSelesai) {
            suara.kalah()
            setStatus("$pesan Level $level belum selesai. Tekan Ulangi Level Ini untuk bertanding lagi.")
        } else {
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
