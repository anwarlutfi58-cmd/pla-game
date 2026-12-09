package com.pla.game.polasuara

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/**
 * Layar Ikuti Pola Suara: aplikasi memainkan urutan nada (bunyi +
 * pengumuman teks), pemain mengulanginya dengan tombol nada.
 * Logika di PolaSuaraEngine, urutan di PolaSuaraLevel.
 */
class PolaSuaraActivity : AppCompatActivity() {
    private val engine = PolaSuaraEngine()
    private val suara = GameSound()
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private var sedangMain = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.polasuara_activity)
        progress = PolaSuaraProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.polasuaraStatus)
        btnBerikutnya = findViewById(R.id.polasuaraBerikutnya)
        findViewById<Button>(R.id.polasuaraPutar).setOnClickListener { putarUrutan() }
        for (i in 1..4) {
            findViewById<Button>(resources.getIdentifier("polasuaraNada$i", "id", packageName))
                .setOnClickListener { tekanNada(i) }
        }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.polasuaraMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        PolaSuaraNavigation.setup(this, findViewById(R.id.polasuaraKembali), findViewById(R.id.polasuaraBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.polasuaraSuara), "Ikuti Pola Suara")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        sedangMain = false
        handler.removeCallbacksAndMessages(null)
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        setStatus("Level $level. Urutan nada kali ini ${engine.urutan.size} nada. Tekan Putar Urutan, dengarkan baik-baik, lalu ulangi. Kamu menang bila mengulangi seluruh urutan nada tanpa satu pun kesalahan.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, PolaSuaraActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun putarUrutan() {
        if (levelSelesai || sedangMain) return
        sedangMain = true
        val urutan = engine.urutan
        val jedaMs = 700L
        urutan.forEachIndexed { idx, nada ->
            handler.postDelayed({
                suara.nada(nada)
                setStatus("Dengar: nada ke-${idx + 1} dari ${urutan.size} adalah Nada $nada.")
            }, idx * jedaMs)
        }
        handler.postDelayed({
            sedangMain = false
            setStatus("Giliranmu. Ulangi ${urutan.size} nada tadi dengan tombol Nada 1 sampai Nada 4.")
        }, urutan.size * jedaMs)
    }

    private fun tekanNada(nada: Int) {
        if (levelSelesai || sedangMain || engine.gagal) return
        suara.nada(nada)
        when (engine.tekan(nada)) {
            1 -> {
                levelSelesai = true
                progress.completeLevel(level, 10)
                suara.selesaiLevel()
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("Tepat sekali! Kamu mengulangi ${engine.urutan.size} nada tanpa salah. Level $level selesai! Level ${level + 1} sudah terbuka.")
            }
            0 -> setStatus("Benar. Nada ke-${engine.posisiInput} cocok. Lanjutkan, kurang ${engine.urutan.size - engine.posisiInput} nada lagi.")
            else -> {
                suara.kalah()
                setStatus("Nada itu salah. Urutan level $level gagal. Tekan Putar Urutan untuk mendengar lagi dari awal, atau Ulangi Level Ini.")
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        suara.release()
        super.onDestroy()
    }

    override fun onPause() {
        super.onPause()
        if (!levelSelesai) progress.setCurrent(level)
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }
}
