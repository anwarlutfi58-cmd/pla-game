package com.pla.game.tictactoe

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Tic-Tac-Toe: hanya tampilan. Logika di TicTacToeEngine, navigasi di TicTacToeNavigation. */
class TicTacToeActivity : AppCompatActivity() {
    private val engine = TicTacToeEngine()
    private lateinit var txtStatus: TextView
    private val sel = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tictactoe_activity)
        txtStatus = findViewById(R.id.tictactoeStatus)
        for (i in 0..8) {
            val b = findViewById<Button>(resources.getIdentifier("tictactoeSel$i", "id", packageName))
            sel.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        findViewById<Button>(R.id.tictactoeMainLagi).setOnClickListener { mulai() }
        TicTacToeNavigation.setup(this, findViewById(R.id.tictactoeKembali), findViewById(R.id.tictactoeBantuan))
        mulai()
    }

    private fun mulai() {
        engine.reset()
        segarkan("Permainan baru. Giliran kamu, pilih kotak kosong untuk menaruh X.")
    }

    private fun ketuk(posisi: Int) {
        if (!engine.taruhPemain(posisi)) {
            if (!engine.selesai) setStatus("Kotak ${engine.namaPosisi(posisi)} sudah terisi. Pilih kotak lain.")
            return
        }
        if (engine.selesai) { akhir(); return }
        val posKomputer = engine.langkahKomputer()
        if (engine.selesai) { akhir(); return }
        segarkan("Komputer menaruh O di ${engine.namaPosisi(posKomputer)}. Giliran kamu.")
    }

    private fun akhir() {
        segarkan("")
        setStatus(
            when (engine.pemenang()) {
                'X' -> "Selamat, kamu menang! Kamu membuat tiga X sebaris."
                'O' -> "Komputer menang dengan tiga O sebaris. Tekan Main Lagi untuk mencoba lagi."
                else -> "Permainan seri. Papan penuh tanpa pemenang."
            }
        )
    }

    private fun segarkan(pesan: String) {
        for (i in 0..8) {
            val isi = engine.papan[i]
            sel[i].text = if (isi == ' ') "" else isi.toString()
            sel[i].contentDescription = "Kotak ${engine.namaPosisi(i)}, " + if (isi == ' ') "kosong" else "terisi $isi"
        }
        if (pesan.isNotEmpty()) setStatus(pesan)
    }

    private fun setStatus(teks: String) {
        txtStatus.text = teks
        txtStatus.contentDescription = teks
    }
}
