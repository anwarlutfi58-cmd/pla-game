package com.pla.game.tebakangka

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Tebak Angka: hanya tampilan. Logika di TebakAngkaEngine, navigasi di TebakAngkaNavigation. */
class TebakAngkaActivity : AppCompatActivity() {
    private val engine = TebakAngkaEngine()
    private lateinit var txtStatus: TextView
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakangka_activity)
        txtStatus = findViewById(R.id.tebakangkaStatus)
        input = findViewById(R.id.tebakangkaInput)
        findViewById<Button>(R.id.tebakangkaTombol).setOnClickListener { kirim() }
        findViewById<Button>(R.id.tebakangkaMainLagi).setOnClickListener { mulai() }
        TebakAngkaNavigation.setup(this, findViewById(R.id.tebakangkaKembali), findViewById(R.id.tebakangkaBantuan))
        mulai()
    }

    private fun mulai() {
        engine.mulai()
        input.text.clear()
        setStatus("Aku sudah memilih angka rahasia dari 1 sampai 100. Silakan tebak.")
    }

    private fun kirim() {
        if (engine.selesai) { setStatus("Permainan sudah selesai. Tekan Main Lagi untuk angka baru."); return }
        val angka = input.text.toString().toIntOrNull()
        if (angka == null || angka !in 1..100) {
            setStatus("Ketik dulu angka dari 1 sampai 100, lalu tekan Tebak.")
            return
        }
        setStatus(engine.tebak(angka))
        input.text.clear()
    }

    private fun setStatus(teks: String) {
        txtStatus.text = teks
        txtStatus.contentDescription = teks
    }
}
