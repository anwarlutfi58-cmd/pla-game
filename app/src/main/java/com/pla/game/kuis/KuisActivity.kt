package com.pla.game.kuis

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/** Layar Kuis: hanya tampilan. Logika di KuisEngine, soal per level di KuisLevelGenerator, progres di KuisProgress. */
class KuisActivity : AppCompatActivity() {
    private val engine = KuisEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var txtSoal: TextView
    private lateinit var btnBerikutnya: Button
    private val btnPilihan = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        KuisDataLoader.muat(this)
        setContentView(R.layout.kuis_activity)
        progress = KuisProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.kuisStatus)
        txtSoal = findViewById(R.id.kuisSoal)
        btnBerikutnya = findViewById(R.id.kuisBerikutnya)
        btnPilihan.add(findViewById(R.id.kuisPilihan1))
        btnPilihan.add(findViewById(R.id.kuisPilihan2))
        btnPilihan.add(findViewById(R.id.kuisPilihan3))
        btnPilihan.add(findViewById(R.id.kuisPilihan4))
        btnPilihan.forEachIndexed { i, btn -> btn.setOnClickListener { jawab(i) } }
        btnBerikutnya.setOnClickListener {
            when {
                levelSelesai -> bukaLevel(level + 1)
                else -> { engine.berikutnya(); tampilkan() }
            }
        }
        findViewById<Button>(R.id.kuisMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        KuisNavigation.setup(this, findViewById(R.id.kuisKembali), findViewById(R.id.kuisBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.kuisSuara), "Kuis Pengetahuan")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        tampilkan()
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, KuisActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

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
        setStatus("Level $level. Soal ${engine.indeks + 1} dari ${engine.total}. Skor sementara ${engine.skor}.")
    }

    private fun jawab(pilihan: Int) {
        val pesan = engine.jawab(pilihan) ?: return
        if (pesan.startsWith("Benar")) suara.benar() else suara.salah()
        btnPilihan.forEach { it.isEnabled = false }
        if (engine.isTerakhir) {
            levelSelesai = true
            suara.selesaiLevel()
            progress.completeLevel(level, engine.skor)
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            setStatus("$pesan Level $level selesai! Skor level ini ${engine.skor} dari ${engine.total * 10}. Level ${level + 1} sudah terbuka.")
        } else {
            btnBerikutnya.text = "Soal Berikutnya"
            btnBerikutnya.contentDescription = "Lanjut ke soal berikutnya"
            setStatus(pesan)
        }
        btnBerikutnya.visibility = View.VISIBLE
    }

    override fun onDestroy() {
        suara.release()
        super.onDestroy()
    }

    override fun onPause() {
        super.onPause()
        if (!levelSelesai) progress.setCurrent(level)
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
