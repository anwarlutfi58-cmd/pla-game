package com.pla.game.sudokumini

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Sudoku Mini: hanya tampilan. Logika di SudokuMiniEngine, data di SudokuMiniData, navigasi di SudokuMiniNavigation. */
class SudokuMiniActivity : AppCompatActivity() {
    private val engine = SudokuMiniEngine()
    private lateinit var txtStatus: TextView
    private val selBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sudokumini_activity)
        txtStatus = findViewById(R.id.sudokuminiStatus)
        for (i in 0..15) {
            val b = findViewById<Button>(resources.getIdentifier("sudokuminiSel$i", "id", packageName))
            selBtn.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        findViewById<Button>(R.id.sudokuminiPeriksa).setOnClickListener { setStatus(engine.periksa()) }
        findViewById<Button>(R.id.sudokuminiMainLagi).setOnClickListener { mulai() }
        SudokuMiniNavigation.setup(this, findViewById(R.id.sudokuminiKembali), findViewById(R.id.sudokuminiBantuan))
        mulai()
    }

    private fun mulai() {
        engine.mulai()
        segarkan()
        setStatus("Sudoku baru. Ketuk sel kosong untuk mengganti angka dari kosong, 1, 2, 3, 4. Sel bawaan soal tidak bisa diubah.")
    }

    private fun ketuk(posisi: Int) {
        if (!engine.ketuk(posisi)) {
            setStatus("Sel baris ${posisi / 4 + 1} kolom ${posisi % 4 + 1} adalah angka bawaan soal, tidak bisa diubah.")
            return
        }
        segarkan()
        val isi = engine.sel[posisi]
        setStatus("Sel baris ${posisi / 4 + 1} kolom ${posisi % 4 + 1} sekarang " + if (isi == 0) "kosong." else "angka $isi.")
    }

    private fun segarkan() {
        for (i in 0..15) {
            val isi = engine.sel[i]
            selBtn[i].text = if (isi == 0) "" else isi.toString()
            selBtn[i].contentDescription = "Sel baris ${i / 4 + 1} kolom ${i % 4 + 1}, " +
                (if (SudokuMiniData.bawaan[i]) "angka bawaan $isi" else if (isi == 0) "kosong" else "angka $isi")
        }
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
