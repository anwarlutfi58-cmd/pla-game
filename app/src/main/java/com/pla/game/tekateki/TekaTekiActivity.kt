package com.pla.game.tekateki

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Teka-Teki: hanya mengatur tampilan. Logika di TekaTekiEngine, data di TekaTekiData, navigasi di TekaTekiNavigation. */
class TekaTekiActivity : AppCompatActivity() {

    private val engine = TekaTekiEngine()
    private lateinit var txtStatus: TextView
    private lateinit var txtSoal: TextView
    private lateinit var btnBerikutnya: Button
    private val btnPilihan = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tekateki_activity)
        txtStatus = findViewById(R.id.tekatekiStatus)
        txtSoal = findViewById(R.id.tekatekiSoal)
        btnBerikutnya = findViewById(R.id.tekatekiBerikutnya)
        btnPilihan.add(findViewById(R.id.tekatekiPilihan1))
        btnPilihan.add(findViewById(R.id.tekatekiPilihan2))
        btnPilihan.add(findViewById(R.id.tekatekiPilihan3))
        btnPilihan.add(findViewById(R.id.tekatekiPilihan4))
        btnPilihan.forEachIndexed { i, btn -> btn.setOnClickListener { jawab(i) } }
        btnBerikutnya.setOnClickListener {
            if (engine.isTerakhir) engineMulai() else { engine.berikutnya(); tampilkanSoal() }
        }
        findViewById<Button>(R.id.tekatekiMainLagi).setOnClickListener { engineMulai() }
        TekaTekiNavigation.setup(this, findViewById(R.id.tekatekiKembali), findViewById(R.id.tekatekiBantuan))
        engineMulai()
    }

    private fun engineMulai() {
        engine.mulai()
        tampilkanSoal()
    }

    private fun tampilkanSoal() {
        val soal = engine.soalSekarang
        txtSoal.text = soal.pertanyaan
        txtSoal.contentDescription = "Soal nomor ${engine.indeks + 1}. ${soal.pertanyaan}"
        soal.pilihan.forEachIndexed { i, teks ->
            btnPilihan[i].text = teks
            btnPilihan[i].contentDescription = "Pilihan ${('A' + i)}: $teks"
            btnPilihan[i].isEnabled = true
        }
        btnBerikutnya.visibility = View.GONE
        setStatus("Soal ${engine.indeks + 1} dari ${engine.total}. Skor sementara ${engine.skor}.")
    }

    private fun jawab(pilihan: Int) {
        val pesan = engine.jawab(pilihan) ?: return
        btnPilihan.forEach { it.isEnabled = false }
        if (engine.isTerakhir) {
            btnBerikutnya.text = "Selesai, Main Lagi"
            btnBerikutnya.contentDescription = "Selesai, main lagi dari awal"
            setStatus("$pesan Permainan selesai. Skor akhir kamu ${engine.skor} dari ${engine.total * 10}.")
        } else {
            btnBerikutnya.text = "Soal Berikutnya"
            btnBerikutnya.contentDescription = "Lanjut ke soal berikutnya"
            setStatus(pesan)
        }
        btnBerikutnya.visibility = View.VISIBLE
    }

    private fun setStatus(teks: String) {
        txtStatus.text = teks
        txtStatus.contentDescription = teks
    }
}
