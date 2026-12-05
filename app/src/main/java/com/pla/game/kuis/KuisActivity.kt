package com.pla.game.kuis

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R

/** Layar Kuis: hanya tampilan. Logika di KuisEngine, data di KuisData, navigasi di KuisNavigation. */
class KuisActivity : AppCompatActivity() {
    private val engine = KuisEngine()
    private lateinit var txtStatus: TextView
    private lateinit var txtSoal: TextView
    private lateinit var btnBerikutnya: Button
    private val btnPilihan = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.kuis_activity)
        txtStatus = findViewById(R.id.kuisStatus)
        txtSoal = findViewById(R.id.kuisSoal)
        btnBerikutnya = findViewById(R.id.kuisBerikutnya)
        btnPilihan.add(findViewById(R.id.kuisPilihan1))
        btnPilihan.add(findViewById(R.id.kuisPilihan2))
        btnPilihan.add(findViewById(R.id.kuisPilihan3))
        btnPilihan.add(findViewById(R.id.kuisPilihan4))
        btnPilihan.forEachIndexed { i, btn -> btn.setOnClickListener { jawab(i) } }
        btnBerikutnya.setOnClickListener {
            if (engine.isTerakhir) mulai() else { engine.berikutnya(); tampilkan() }
        }
        findViewById<Button>(R.id.kuisMainLagi).setOnClickListener { mulai() }
        KuisNavigation.setup(this, findViewById(R.id.kuisKembali), findViewById(R.id.kuisBantuan))
        mulai()
    }

    private fun mulai() { engine.mulai(); tampilkan() }

    private fun tampilkan() {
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
            setStatus("$pesan Kuis selesai. Skor akhir kamu ${engine.skor} dari ${engine.total * 10}.")
        } else {
            btnBerikutnya.text = "Soal Berikutnya"
            btnBerikutnya.contentDescription = "Lanjut ke soal berikutnya"
            setStatus(pesan)
        }
        btnBerikutnya.visibility = View.VISIBLE
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
