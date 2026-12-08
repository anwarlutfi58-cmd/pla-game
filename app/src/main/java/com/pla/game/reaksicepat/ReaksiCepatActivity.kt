package com.pla.game.reaksicepat

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/** Layar Reaksi Cepat: hanya tampilan dan penjadwalan sinyal. Logika waktu di ReaksiCepatEngine, konfigurasi per level di ReaksiCepatLevel, progres di ReaksiCepatProgress. */
class ReaksiCepatActivity : AppCompatActivity() {
    private val engine = ReaksiCepatEngine()
    private val suara = GameSound()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var tombol: Button
    private lateinit var btnBerikutnya: Button
    private val munculkan = Runnable {
        if (engine.fase == ReaksiCepatEngine.Fase.MENUNGGU) {
            engine.sinyalMuncul(SystemClock.uptimeMillis())
            tombol.text = "Ketuk Sekarang!"
            tombol.contentDescription = "Sinyal muncul, ketuk sekarang secepatnya"
            setStatus("Ketuk sekarang!")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.reaksicepat_activity)
        progress = ReaksiCepatProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.reaksicepatStatus)
        tombol = findViewById(R.id.reaksicepatTombol)
        btnBerikutnya = findViewById(R.id.reaksicepatBerikutnya)
        tombol.setOnClickListener { ketuk() }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.reaksicepatMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        ReaksiCepatNavigation.setup(this, findViewById(R.id.reaksicepatKembali), findViewById(R.id.reaksicepatBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.reaksicepatSuara), "Reaksi Cepat")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        handler.removeCallbacks(munculkan)
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        tombol.text = "Mulai"
        tombol.contentDescription = "Tombol mulai dan ketuk reaksi"
        setStatus("Level $level. Selesaikan ${engine.konfig.jumlahRonde} ronde. Setiap ronde, waktu reaksimu harus ${engine.konfig.targetMs} milidetik atau lebih cepat. Tekan tombol Mulai untuk ronde 1.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, ReaksiCepatActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun ketuk() {
        when (engine.fase) {
            ReaksiCepatEngine.Fase.SIAP, ReaksiCepatEngine.Fase.SELESAI -> {
                if (levelSelesai) return
                suara.klik()
                engine.mulaiMenunggu()
                tombol.text = "Tunggu sinyal..."
                tombol.contentDescription = "Sedang menunggu sinyal, jangan ketuk dulu"
                setStatus("Ronde ${engine.rondeKe} dari ${engine.konfig.jumlahRonde}. Bersiap. Tunggu sampai tombol berkata Ketuk Sekarang.")
                handler.postDelayed(munculkan, engine.jedaRondeIni())
            }
            ReaksiCepatEngine.Fase.MENUNGGU -> {
                suara.salah()
                handler.removeCallbacks(munculkan)
                engine.reset()
                tombol.text = "Mulai"
                tombol.contentDescription = "Tombol mulai dan ketuk reaksi"
                setStatus("Terlalu cepat! Kamu mengetuk sebelum sinyal muncul. Ronde ${engine.rondeKe} diulang. Tekan Mulai untuk mencoba lagi.")
            }
            ReaksiCepatEngine.Fase.SEKARANG -> {
                val hasil = engine.ketuk(SystemClock.uptimeMillis())
                tombol.text = "Mulai"
                tombol.contentDescription = "Tombol mulai dan ketuk reaksi"
                when {
                    engine.semuaRondeSelesai -> {
                        suara.selesaiLevel()
                        levelSelesai = true
                        progress.completeLevel(level, 10)
                        btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                        btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                        btnBerikutnya.visibility = View.VISIBLE
                        setStatus("Waktu reaksimu $hasil milidetik.${engine.teksTerbaik()} Semua ronde selesai. Level $level selesai! Level ${level + 1} sudah terbuka.")
                    }
                    engine.memenuhiTarget(hasil) -> { suara.benar(); setStatus("Waktu reaksimu $hasil milidetik, memenuhi target ${engine.konfig.targetMs} milidetik.${engine.teksTerbaik()} Tekan tombol untuk ronde ${engine.rondeKe} dari ${engine.konfig.jumlahRonde}.") }
                    else -> { suara.salah(); setStatus("Waktu reaksimu $hasil milidetik, belum memenuhi target ${engine.konfig.targetMs} milidetik. Ronde ${engine.rondeKe} diulang. Tekan tombol untuk mencoba lagi.") }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(munculkan)
        if (!levelSelesai) progress.setCurrent(level)
    }

    override fun onDestroy() {
        handler.removeCallbacks(munculkan)
        suara.release()
        super.onDestroy()
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
