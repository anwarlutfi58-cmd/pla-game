package com.pla.game.reaksicepat

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Reaksi Cepat: hanya tampilan dan penjadwalan sinyal. Logika waktu di ReaksiCepatEngine, navigasi di ReaksiCepatNavigation. */
class ReaksiCepatActivity : AppCompatActivity() {
    private val engine = ReaksiCepatEngine()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var txtStatus: TextView
    private lateinit var tombol: Button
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
        txtStatus = findViewById(R.id.reaksicepatStatus)
        tombol = findViewById(R.id.reaksicepatTombol)
        tombol.setOnClickListener { ketuk() }
        findViewById<Button>(R.id.reaksicepatMainLagi).setOnClickListener { reset() }
        ReaksiCepatNavigation.setup(this, findViewById(R.id.reaksicepatKembali), findViewById(R.id.reaksicepatBantuan))
        setStatus("Tekan tombol Mulai, tunggu sinyal, lalu ketuk secepatnya.")
    }

    private fun ketuk() {
        when (engine.fase) {
            ReaksiCepatEngine.Fase.SIAP, ReaksiCepatEngine.Fase.SELESAI -> {
                engine.mulaiMenunggu()
                tombol.text = "Tunggu sinyal..."
                tombol.contentDescription = "Sedang menunggu sinyal, jangan ketuk dulu"
                setStatus("Bersiap. Tunggu sampai tombol berkata Ketuk Sekarang.")
                handler.postDelayed(munculkan, (2000..5000).random().toLong())
            }
            ReaksiCepatEngine.Fase.MENUNGGU -> {
                handler.removeCallbacks(munculkan)
                engine.reset()
                tombol.text = "Mulai"
                tombol.contentDescription = "Tombol mulai dan ketuk reaksi"
                setStatus("Terlalu cepat! Kamu mengetuk sebelum sinyal muncul. Tekan Mulai untuk mencoba lagi.")
            }
            ReaksiCepatEngine.Fase.SEKARANG -> {
                val hasil = engine.ketuk(SystemClock.uptimeMillis())
                tombol.text = "Mulai"
                tombol.contentDescription = "Tombol mulai dan ketuk reaksi"
                setStatus("Waktu reaksimu $hasil milidetik.${engine.teksTerbaik()} Tekan tombol untuk mencoba lagi.")
            }
        }
    }

    private fun reset() {
        handler.removeCallbacks(munculkan)
        engine.reset()
        tombol.text = "Mulai"
        tombol.contentDescription = "Tombol mulai dan ketuk reaksi"
        setStatus("Tekan tombol Mulai, tunggu sinyal, lalu ketuk secepatnya.")
    }

    override fun onDestroy() {
        handler.removeCallbacks(munculkan)
        super.onDestroy()
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
