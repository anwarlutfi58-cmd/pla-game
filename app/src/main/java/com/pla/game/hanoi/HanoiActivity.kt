package com.pla.game.hanoi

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
 * Layar Menara Hanoi: ketuk tiang asal lalu tiang tujuan untuk
 * memindahkan cakram teratas. Logika di HanoiEngine, level di
 * HanoiLevel, progres di HanoiProgress.
 */
class HanoiActivity : AppCompatActivity() {
    private val engine = HanoiEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private var tiangPilihan = -1
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private val tiangBtn = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.hanoi_activity)
        progress = HanoiProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.hanoiStatus)
        btnBerikutnya = findViewById(R.id.hanoiBerikutnya)
        for (i in 1..3) {
            val b = findViewById<Button>(resources.getIdentifier("hanoiTiang$i", "id", packageName))
            tiangBtn.add(b)
            b.setOnClickListener { ketukTiang(i - 1) }
        }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.hanoiMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        HanoiNavigation.setup(this, findViewById(R.id.hanoiKembali), findViewById(R.id.hanoiBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.hanoiSuara), "Menara Hanoi")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        tiangPilihan = -1
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        segarkan()
        val k = engine.konfigurasi
        setStatus("Level $level. Ada ${k.cakram} cakram. Pindahkan semua cakram ke Tiang ${k.tiangTujuan + 1} dalam paling banyak ${k.targetLangkah} langkah. Ketuk tiang asal, lalu tiang tujuan.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, HanoiActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun ketukTiang(t: Int) {
        if (levelSelesai) return
        if (tiangPilihan < 0) {
            if (engine.tiang[t].isEmpty()) {
                suara.salah()
                setStatus("Tiang ${t + 1} kosong, tidak ada cakram yang bisa diambil. Pilih tiang yang berisi cakram.")
                return
            }
            tiangPilihan = t
            suara.klik()
            segarkan()
            setStatus("Tiang ${t + 1} dipilih. Cakram teratasnya ${engine.namaCakram(engine.atasTiang(t)!!)}. Sekarang ketuk tiang tujuan.")
            return
        }
        val dari = tiangPilihan
        tiangPilihan = -1
        if (dari == t) {
            segarkan()
            setStatus("Pilihan tiang dibatalkan. Ketuk tiang asal untuk memilih lagi.")
            return
        }
        val cakram = engine.atasTiang(dari)!!
        if (!engine.pindah(dari, t)) {
            suara.salah()
            segarkan()
            setStatus("${engine.namaCakram(cakram)} tidak boleh ditaruh di atas cakram yang lebih kecil. ${engine.deskripsiTiang(t)}. Pilih tiang lain.")
            return
        }
        suara.geser()
        segarkan()
        when {
            engine.selesai() && !engine.melebihiTarget() -> {
                levelSelesai = true
                progress.completeLevel(level, 10)
                suara.selesaiLevel()
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("Menara selesai di Tiang ${engine.konfigurasi.tiangTujuan + 1} dalam ${engine.langkah} langkah! Level $level selesai! Level ${level + 1} sudah terbuka.")
            }
            engine.selesai() && engine.melebihiTarget() -> {
                suara.kalah()
                setStatus("Menara memang selesai, tetapi memakai ${engine.langkah} langkah, melebihi target ${engine.konfigurasi.targetLangkah}. Level $level belum selesai. Tekan Ulangi Level Ini dan coba jalan yang lebih pendek.")
            }
            engine.melebihiTarget() -> {
                suara.kalah()
                setStatus("Langkahmu sudah ${engine.langkah}, melebihi target ${engine.konfigurasi.targetLangkah}, dan menara belum selesai. Level $level gagal. Tekan Ulangi Level Ini.")
            }
            else -> setStatus("${engine.namaCakram(cakram)} dipindah ke Tiang ${t + 1}. Sudah ${engine.langkah} langkah dari target ${engine.konfigurasi.targetLangkah}.")
        }
    }

    private fun segarkan() {
        for (t in 0..2) {
            val b = tiangBtn[t]
            val terpilih = t == tiangPilihan
            b.text = engine.deskripsiTiang(t) + if (terpilih) " (dipilih)" else ""
            b.contentDescription = engine.deskripsiTiang(t) +
                if (terpilih) ". Tiang ini sedang dipilih, ketuk tiang tujuan." else ". Ketuk dua kali untuk memilih tiang ini."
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
