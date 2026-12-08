package com.pla.game.tebakdadu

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

/**
 * Layar Tebak Dadu: pilih kategori tebakan, dadu langsung dikocok dan
 * hasilnya diumumkan. Logika di TebakDaduEngine, dadu di TebakDaduLevel.
 */
class TebakDaduActivity : AppCompatActivity() {
    private val engine = TebakDaduEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tebakdadu_activity)
        progress = TebakDaduProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.tebakdaduStatus)
        btnBerikutnya = findViewById(R.id.tebakdaduBerikutnya)
        findViewById<Button>(R.id.tebakdaduKecil).setOnClickListener { pilih(TebakDaduEngine.Kategori.KECIL, "jumlah kecil") }
        findViewById<Button>(R.id.tebakdaduBesar).setOnClickListener { pilih(TebakDaduEngine.Kategori.BESAR, "jumlah besar") }
        findViewById<Button>(R.id.tebakdaduGenap).setOnClickListener { pilih(TebakDaduEngine.Kategori.GENAP, "jumlah genap") }
        findViewById<Button>(R.id.tebakdaduGanjil).setOnClickListener { pilih(TebakDaduEngine.Kategori.GANJIL, "jumlah ganjil") }
        findViewById<Button>(R.id.tebakdaduTepat).setOnClickListener { pilih(TebakDaduEngine.Kategori.TEPAT_TUJUH, "jumlah tepat 7") }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.tebakdaduMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        TebakDaduNavigation.setup(this, findViewById(R.id.tebakdaduKembali), findViewById(R.id.tebakdaduBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.tebakdaduSuara), "Tebak Dadu")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        setStatus("Level $level. Ada ${engine.jumlahRonde()} ronde. Target ${engine.target()} poin. Ronde 1: pilih kategori tebakanmu, dadu akan langsung dikocok.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, TebakDaduActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun pilih(kategori: TebakDaduEngine.Kategori, namaKategori: String) {
        if (levelSelesai || engine.rondeHabis()) return
        val hasil = engine.pilih(kategori)
        if (hasil.benar) suara.benar() else suara.salah()
        val dasar = "Dadu menunjukkan ${hasil.dadu1} dan ${hasil.dadu2}, jumlah ${hasil.jumlah}. Tebakan $namaKategori " +
            if (hasil.benar) "benar, dapat ${hasil.poinDapat} poin." else "salah, tidak dapat poin."
        when {
            engine.rondeHabis() && engine.targetTercapai() -> {
                levelSelesai = true
                progress.completeLevel(level, 10)
                suara.selesaiLevel()
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("$dasar Total poinmu ${engine.poin}, mencapai target ${engine.target()}. Level $level selesai! Level ${level + 1} sudah terbuka.")
            }
            engine.rondeHabis() -> {
                suara.kalah()
                setStatus("$dasar Ronde habis. Total poinmu ${engine.poin}, kurang dari target ${engine.target()}. Level $level gagal. Tekan Ulangi Level Ini.")
            }
            else -> setStatus("$dasar Poinmu ${engine.poin} dari target ${engine.target()}. Ronde ${engine.ronde + 1} dari ${engine.jumlahRonde()}: pilih kategori lagi.")
        }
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
