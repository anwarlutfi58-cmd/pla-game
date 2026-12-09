package com.pla.game.tekateki

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/**
 * Layar Teka-Teki: hanya mengatur tampilan.
 * Logika di TekaTekiEngine, soal per level di TekaTekiLevelGenerator,
 * bank per tema di file TekaTekiData<Tema>, progres di TekaTekiProgress.
 */
class TekaTekiActivity : AppCompatActivity() {

    private val engine = TekaTekiEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var temaId: String = TekaTekiTema.daftar.first().id
    private var level: Int = 1
    private var levelSelesai = false

    private lateinit var txtStatus: TextView
    private lateinit var txtSoal: TextView
    private lateinit var imgSoal: ImageView
    private lateinit var btnBerikutnya: Button
    private val btnPilihan = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TekaTekiDataLoader.muat(this)
        setContentView(R.layout.tekateki_activity)
        temaId = intent.getStringExtra(LevelProgress.EXTRA_THEME) ?: TekaTekiProgress.temaTerakhir(this)
        progress = TekaTekiProgress.create(this, temaId)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.tekatekiStatus)
        txtSoal = findViewById(R.id.tekatekiSoal)
        imgSoal = findViewById(R.id.tekatekiGambar)
        btnBerikutnya = findViewById(R.id.tekatekiBerikutnya)
        btnPilihan.add(findViewById(R.id.tekatekiPilihan1))
        btnPilihan.add(findViewById(R.id.tekatekiPilihan2))
        btnPilihan.add(findViewById(R.id.tekatekiPilihan3))
        btnPilihan.add(findViewById(R.id.tekatekiPilihan4))
        btnPilihan.forEachIndexed { i, btn -> btn.setOnClickListener { jawab(i) } }
        btnBerikutnya.setOnClickListener {
            when {
                levelSelesai -> bukaLevel(level + 1)
                engine.isTerakhir -> tampilkanSoal()
                else -> { engine.berikutnya(); tampilkanSoal() }
            }
        }
        findViewById<Button>(R.id.tekatekiMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        TekaTekiNavigation.setup(this, findViewById(R.id.tekatekiKembali), findViewById(R.id.tekatekiBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.tekatekiSuara), "Teka-Teki")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(temaId, level)
        progress.setCurrent(level)
        tampilkanSoal()
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(
            Intent(this, TekaTekiActivity::class.java)
                .putExtra(LevelProgress.EXTRA_LEVEL, nomor)
                .putExtra(LevelProgress.EXTRA_THEME, temaId)
        )
        finish()
    }

    private fun tampilkanSoal() {
        val soal = engine.soalSekarang
        val tema = TekaTekiTema.byId(temaId)
        txtSoal.text = soal.pertanyaan
        if (soal.gambar != null) {
            // Soal bergambar: gambar tampil untuk pemain awas; pemain
            // TalkBack menjawab dari petunjuk teks. Deskripsi gambar TIDAK
            // memuat jawabannya, hanya petunjuknya.
            val kodeGen = soal.gambar
            val penyajian = if (kodeGen != null && kodeGen.startsWith("gen:")) {
                TekaTekiGambarGen.urai(temaId, kodeGen)
            } else null
            if (penyajian != null) {
                imgSoal.setImageDrawable(
                    TekaTekiGambarGenDrawable(penyajian.objek, penyajian.palet, penyajian.latar, penyajian.balik)
                )
                imgSoal.visibility = View.VISIBLE
            } else {
                val resId = resources.getIdentifier(soal.gambar, "drawable", packageName)
                if (resId != 0) {
                    imgSoal.setImageResource(resId)
                    imgSoal.visibility = View.VISIBLE
                } else {
                    imgSoal.visibility = View.GONE
                }
            }
            imgSoal.contentDescription = "Gambar soal. Petunjuk: ${soal.petunjukGambar}"
            txtSoal.contentDescription = "Soal nomor ${engine.indeks + 1}. ${soal.pertanyaan} Petunjuk: ${soal.petunjukGambar}"
        } else {
            imgSoal.visibility = View.GONE
            txtSoal.contentDescription = "Soal nomor ${engine.indeks + 1}. ${soal.pertanyaan}"
        }
        soal.pilihan.forEachIndexed { i, teks ->
            btnPilihan[i].text = teks
            btnPilihan[i].contentDescription = "Pilihan ${('A' + i)}: $teks"
            btnPilihan[i].isEnabled = true
        }
        btnBerikutnya.visibility = View.GONE
        setStatus("Level $level, tema ${tema.nama}. Soal ${engine.indeks + 1} dari ${engine.total}. Skor sementara ${engine.skor}.")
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

    private fun setStatus(teks: String) {
        txtStatus.text = teks
        txtStatus.contentDescription = teks
    }
}
