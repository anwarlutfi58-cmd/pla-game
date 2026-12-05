package com.pla.game.tebakkata

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Tebak Kata: hanya tampilan. Logika di TebakKataEngine, data di TebakKataData, navigasi di TebakKataNavigation. */
class TebakKataActivity : AppCompatActivity() {
    private val engine = TebakKataEngine()
    private lateinit var txtStatus: TextView
    private lateinit var txtTampilan: TextView
    private lateinit var txtPetunjuk: TextView
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakkata_activity)
        txtStatus = findViewById(R.id.tebakkataStatus)
        txtTampilan = findViewById(R.id.tebakkataTampilan)
        txtPetunjuk = findViewById(R.id.tebakkataPetunjuk)
        input = findViewById(R.id.tebakkataInput)
        findViewById<Button>(R.id.tebakkataTombol).setOnClickListener { kirim() }
        findViewById<Button>(R.id.tebakkataMainLagi).setOnClickListener { mulai() }
        TebakKataNavigation.setup(this, findViewById(R.id.tebakkataKembali), findViewById(R.id.tebakkataBantuan))
        mulai()
    }

    private fun mulai() {
        engine.mulai()
        input.text.clear()
        segarkan()
        setStatus("Kata baru sudah dipilih. Petunjuk: ${engine.target.petunjuk}. Nyawa kamu 6.")
    }

    private fun kirim() {
        val teks = input.text.toString().trim().uppercase()
        if (teks.length != 1 || !teks[0].isLetter()) {
            setStatus("Ketik tepat satu huruf dulu, lalu tekan Tebak Huruf.")
            return
        }
        val pesan = engine.tebak(teks[0])
        input.text.clear()
        segarkan()
        setStatus(pesan)
    }

    private fun segarkan() {
        txtTampilan.text = engine.tampilan()
        txtTampilan.contentDescription = "Kata saat ini: ${engine.tampilan()}"
        txtPetunjuk.text = "Petunjuk: ${engine.target.petunjuk}"
        txtPetunjuk.contentDescription = "Petunjuk: ${engine.target.petunjuk}"
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
