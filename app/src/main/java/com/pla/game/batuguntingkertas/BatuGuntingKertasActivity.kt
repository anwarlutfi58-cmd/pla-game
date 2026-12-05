package com.pla.game.batuguntingkertas

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Batu Gunting Kertas: hanya tampilan. Logika di BatuGuntingKertasEngine, navigasi di BatuGuntingKertasNavigation. */
class BatuGuntingKertasActivity : AppCompatActivity() {
    private val engine = BatuGuntingKertasEngine()
    private lateinit var txtStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.batuguntingkertas_activity)
        txtStatus = findViewById(R.id.batuguntingkertasStatus)
        findViewById<Button>(R.id.batuguntingkertasBatu).setOnClickListener { setStatus(engine.main("Batu")) }
        findViewById<Button>(R.id.batuguntingkertasGunting).setOnClickListener { setStatus(engine.main("Gunting")) }
        findViewById<Button>(R.id.batuguntingkertasKertas).setOnClickListener { setStatus(engine.main("Kertas")) }
        findViewById<Button>(R.id.batuguntingkertasMainLagi).setOnClickListener {
            engine.reset()
            setStatus("Skor direset. Pilih Batu, Gunting, atau Kertas untuk mulai.")
        }
        BatuGuntingKertasNavigation.setup(this, findViewById(R.id.batuguntingkertasKembali), findViewById(R.id.batuguntingkertasBantuan))
        setStatus("Pilih Batu, Gunting, atau Kertas untuk mulai bermain melawan komputer.")
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
