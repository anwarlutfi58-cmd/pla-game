package com.pla.game.labirin

import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper
import kotlin.math.abs

/**
 * Layar Labirin: bergerak dengan tombol arah ATAU usapan pada area peta
 * (fling, usap dua jari, aksi TalkBack). Logika di LabirinEngine,
 * peta di LabirinLevel, progres di LabirinProgress.
 */
class LabirinActivity : AppCompatActivity() {
    private val engine = LabirinEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private lateinit var papan: View
    private lateinit var txtPeta: TextView

    private var duaJariAktif = false
    private var duaJariSudahGeser = false
    private var duaJariAwalX = 0f
    private var duaJariAwalY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.labirin_activity)
        progress = LabirinProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.labirinStatus)
        btnBerikutnya = findViewById(R.id.labirinBerikutnya)
        papan = findViewById(R.id.labirinPapan)
        txtPeta = findViewById(R.id.labirinPeta)
        pasangUsapan()
        findViewById<Button>(R.id.labirinAtas).setOnClickListener { gerak(LabirinEngine.Arah.ATAS) }
        findViewById<Button>(R.id.labirinBawah).setOnClickListener { gerak(LabirinEngine.Arah.BAWAH) }
        findViewById<Button>(R.id.labirinKiri).setOnClickListener { gerak(LabirinEngine.Arah.KIRI) }
        findViewById<Button>(R.id.labirinKanan).setOnClickListener { gerak(LabirinEngine.Arah.KANAN) }
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.labirinMainLagi).setOnClickListener { suara.klik(); mulaiLevel(level) }
        LabirinNavigation.setup(this, findViewById(R.id.labirinKembali), findViewById(R.id.labirinBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.labirinSuara), "Labirin")
        mulaiLevel(level)
    }

    private fun pasangUsapan() {
        ViewCompat.addAccessibilityAction(papan, "Usap ke atas") { _, _ -> gerak(LabirinEngine.Arah.ATAS); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke bawah") { _, _ -> gerak(LabirinEngine.Arah.BAWAH); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke kiri") { _, _ -> gerak(LabirinEngine.Arah.KIRI); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke kanan") { _, _ -> gerak(LabirinEngine.Arah.KANAN); true }
        val detektor = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                if (maxOf(abs(dx), abs(dy)) < 48f) return false
                val arah = if (abs(dx) > abs(dy)) {
                    if (dx > 0) LabirinEngine.Arah.KANAN else LabirinEngine.Arah.KIRI
                } else {
                    if (dy > 0) LabirinEngine.Arah.BAWAH else LabirinEngine.Arah.ATAS
                }
                gerak(arah)
                return true
            }
        })
        papan.setOnTouchListener { _, event ->
            detektor.onTouchEvent(event)
            lacakUsapDuaJari(event)
            true
        }
    }

    private fun lacakUsapDuaJari(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount == 2) {
                    duaJariAktif = true
                    duaJariSudahGeser = false
                    duaJariAwalX = (event.getX(0) + event.getX(1)) / 2f
                    duaJariAwalY = (event.getY(0) + event.getY(1)) / 2f
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (duaJariAktif && !duaJariSudahGeser && event.pointerCount == 2) {
                    val dx = (event.getX(0) + event.getX(1)) / 2f - duaJariAwalX
                    val dy = (event.getY(0) + event.getY(1)) / 2f - duaJariAwalY
                    if (maxOf(abs(dx), abs(dy)) >= 48f) {
                        val arah = if (abs(dx) > abs(dy)) {
                            if (dx > 0) LabirinEngine.Arah.KANAN else LabirinEngine.Arah.KIRI
                        } else {
                            if (dy > 0) LabirinEngine.Arah.BAWAH else LabirinEngine.Arah.ATAS
                        }
                        duaJariSudahGeser = true
                        gerak(arah)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> {
                if (event.pointerCount <= 2) duaJariAktif = false
            }
        }
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        segarkan()
        setStatus("Level $level. Labirin ${engine.ukuran()} kali ${engine.ukuran()}. Kamu di baris ${engine.baris + 1} kolom ${engine.kolom + 1}. Pintu keluar di baris ${engine.tujuanBaris() + 1} kolom ${engine.tujuanKolom() + 1}. Sekitarmu: ${engine.deskripsiSekitar()}.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, LabirinActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun gerak(arah: LabirinEngine.Arah) {
        if (levelSelesai) return
        val nama = when (arah) {
            LabirinEngine.Arah.ATAS -> "utara"
            LabirinEngine.Arah.BAWAH -> "selatan"
            LabirinEngine.Arah.KIRI -> "barat"
            LabirinEngine.Arah.KANAN -> "timur"
        }
        if (!engine.gerak(arah)) {
            suara.salah()
            setStatus("Ada dinding di sebelah $nama, tidak bisa lewat. Kamu tetap di baris ${engine.baris + 1} kolom ${engine.kolom + 1}. Sekitarmu: ${engine.deskripsiSekitar()}.")
            return
        }
        suara.geser()
        segarkan()
        if (engine.sampaiKeluar()) {
            levelSelesai = true
            progress.completeLevel(level, 10)
            suara.selesaiLevel()
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("Kamu sampai di pintu keluar dalam ${engine.langkah} langkah! Level $level selesai! Level ${level + 1} sudah terbuka.")
        } else {
            setStatus("Bergerak ke $nama. Sekarang di baris ${engine.baris + 1} kolom ${engine.kolom + 1}. Sekitarmu: ${engine.deskripsiSekitar()}. Sudah ${engine.langkah} langkah.")
        }
    }

    private fun segarkan() {
        txtPeta.text = engine.petaTeks()
        papan.contentDescription = "Peta labirin. Kamu di baris ${engine.baris + 1} kolom ${engine.kolom + 1} dari ${engine.ukuran()}. Pintu keluar di baris ${engine.tujuanBaris() + 1} kolom ${engine.tujuanKolom() + 1}. Sekitarmu: ${engine.deskripsiSekitar()}. Usap peta untuk bergerak."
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
