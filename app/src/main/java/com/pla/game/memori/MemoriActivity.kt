package com.pla.game.memori

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Memori Pasangan: hanya tampilan. Logika di MemoriEngine, data di MemoriData, navigasi di MemoriNavigation. */
class MemoriActivity : AppCompatActivity() {
    private val engine = MemoriEngine()
    private lateinit var txtStatus: TextView
    private val kartuBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.memori_activity)
        txtStatus = findViewById(R.id.memoriStatus)
        for (i in 0..11) {
            val b = findViewById<Button>(resources.getIdentifier("memoriKartu$i", "id", packageName))
            kartuBtn.add(b)
            b.setOnClickListener { ketuk(i) }
        }
        findViewById<Button>(R.id.memoriMainLagi).setOnClickListener { mulai() }
        MemoriNavigation.setup(this, findViewById(R.id.memoriKembali), findViewById(R.id.memoriBantuan))
        mulai()
    }

    private fun mulai() {
        engine.mulai()
        segarkan()
        setStatus("Permainan baru. Ada 6 pasang kartu. Ketuk kartu untuk membukanya.")
    }

    private fun ketuk(posisi: Int) {
        when (val hasil = engine.buka(posisi)) {
            is MemoriEngine.Hasil.BukaPertama -> {
                segarkan()
                setStatus("Kartu nomor ${posisi + 1} terbuka: ${hasil.nama}. Buka satu kartu lagi untuk mencari pasangannya.")
            }
            is MemoriEngine.Hasil.Pasangan -> {
                segarkan()
                if (hasil.selesai) setStatus("Selamat! Semua 6 pasang ditemukan. Kamu menang!")
                else setStatus("Pasangan ditemukan: ${hasil.nama}. Sudah ${engine.jumlahPasanganKetemu()} dari 6 pasang.")
            }
            is MemoriEngine.Hasil.Beda -> {
                segarkan()
                setStatus("Bukan pasangan. Kartu pertama ${hasil.nama1}, kartu kedua ${hasil.nama2}. Keduanya ditutup lagi.")
            }
            MemoriEngine.Hasil.Abaikan -> setStatus("Kartu itu sudah terbuka atau sudah berpasangan.")
        }
    }

    private fun segarkan() {
        for (i in 0..11) {
            val b = kartuBtn[i]
            when {
                i in engine.ketemu -> { b.text = engine.kartu[i]; b.contentDescription = "Kartu nomor ${i + 1}, ${engine.kartu[i]}, sudah berpasangan" }
                i in engine.terbuka -> { b.text = engine.kartu[i]; b.contentDescription = "Kartu nomor ${i + 1}, terbuka, ${engine.kartu[i]}" }
                else -> { b.text = "?"; b.contentDescription = "Kartu nomor ${i + 1}, masih tertutup" }
            }
        }
    }

    private fun setStatus(teks: String) {
        txtStatus.text = teks
        txtStatus.contentDescription = teks
    }
}
