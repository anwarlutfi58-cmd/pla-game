package com.pla.game.puzzlegeser

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Puzzle Geser: hanya tampilan. Logika di PuzzleGeserEngine, navigasi di PuzzleGeserNavigation. */
class PuzzleGeserActivity : AppCompatActivity() {
    private val engine = PuzzleGeserEngine()
    private lateinit var txtStatus: TextView
    private val ubinBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.puzzlegeser_activity)
        txtStatus = findViewById(R.id.puzzlegeserStatus)
        for (i in 0..8) {
            val b = findViewById<Button>(resources.getIdentifier("puzzlegeserUbin$i", "id", packageName))
            ubinBtn.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        findViewById<Button>(R.id.puzzlegeserMainLagi).setOnClickListener { mulai() }
        PuzzleGeserNavigation.setup(this, findViewById(R.id.puzzlegeserKembali), findViewById(R.id.puzzlegeserBantuan))
        mulai()
    }

    private fun mulai() {
        engine.mulai()
        segarkan()
        setStatus("Puzzle baru sudah diacak. Susun angka urut 1 sampai 8. Ketuk ubin di samping tempat kosong untuk menggesernya.")
    }

    private fun ketuk(posisi: Int) {
        if (engine.ubin[posisi] == 0) { setStatus("Itu tempat kosong. Ketuk ubin angka di sampingnya."); return }
        val angka = engine.ubin[posisi]
        if (!engine.geser(posisi)) {
            setStatus("Ubin angka $angka tidak bersebelahan dengan tempat kosong, jadi tidak bisa digeser.")
            return
        }
        segarkan()
        if (engine.selesai()) {
            setStatus("Selamat! Puzzle selesai dalam ${engine.langkah} langkah. Angka sudah urut 1 sampai 8.")
        } else {
            setStatus("Ubin angka $angka digeser. Sudah ${engine.langkah} langkah.")
        }
    }

    private fun segarkan() {
        for (i in 0..8) {
            val isi = engine.ubin[i]
            ubinBtn[i].text = if (isi == 0) "" else isi.toString()
            ubinBtn[i].contentDescription = "Posisi baris ${i / 3 + 1} kolom ${i % 3 + 1}, " + if (isi == 0) "tempat kosong" else "ubin angka $isi"
        }
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
