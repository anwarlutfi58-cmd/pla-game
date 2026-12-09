package com.pla.game.geser2048

import android.content.Intent
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper
import kotlin.math.abs

/**
 * Layar Geser 2048: papan SATU area yang dimainkan dengan USAPAN
 * (fling satu jari, usap dua jari untuk pembaca layar, dan aksi
 * aksesibilitas TalkBack), sama seperti Puzzle Geser. Logika di
 * Geser2048Engine, level di Geser2048Level, progres di Geser2048Progress.
 */
class Geser2048Activity : AppCompatActivity() {
    private val engine = Geser2048Engine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private lateinit var papan: View
    private val teksUbin = mutableListOf<TextView>()

    private var duaJariAktif = false
    private var duaJariSudahGeser = false
    private var duaJariAwalX = 0f
    private var duaJariAwalY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.geser2048_activity)
        progress = Geser2048Progress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.geser2048Status)
        btnBerikutnya = findViewById(R.id.geser2048Berikutnya)
        papan = findViewById(R.id.geser2048Papan)
        for (i in 0..15) {
            teksUbin.add(findViewById(resources.getIdentifier("geser2048Teks$i", "id", packageName)))
        }
        pasangUsapan()
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.geser2048MainLagi).apply {
            setOnClickListener { suara.klik(); mulaiLevel(level) }
        }
        Geser2048Navigation.setup(this, findViewById(R.id.geser2048Kembali), findViewById(R.id.geser2048Bantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.geser2048Suara), "Geser 2048")
        mulaiLevel(level)
    }

    private fun pasangUsapan() {
        ViewCompat.addAccessibilityAction(papan, "Usap ke atas") { _, _ -> usap(Geser2048Engine.Arah.ATAS); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke bawah") { _, _ -> usap(Geser2048Engine.Arah.BAWAH); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke kiri") { _, _ -> usap(Geser2048Engine.Arah.KIRI); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke kanan") { _, _ -> usap(Geser2048Engine.Arah.KANAN); true }
        val detektor = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                if (maxOf(abs(dx), abs(dy)) < JARAK_USAP_MIN_PX) return false
                val arah = if (abs(dx) > abs(dy)) {
                    if (dx > 0) Geser2048Engine.Arah.KANAN else Geser2048Engine.Arah.KIRI
                } else {
                    if (dy > 0) Geser2048Engine.Arah.BAWAH else Geser2048Engine.Arah.ATAS
                }
                usap(arah)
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
                    if (maxOf(abs(dx), abs(dy)) >= JARAK_USAP_MIN_PX) {
                        val arah = if (abs(dx) > abs(dy)) {
                            if (dx > 0) Geser2048Engine.Arah.KANAN else Geser2048Engine.Arah.KIRI
                        } else {
                            if (dy > 0) Geser2048Engine.Arah.BAWAH else Geser2048Engine.Arah.ATAS
                        }
                        duaJariSudahGeser = true
                        usap(arah)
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
        setStatus("Level $level. Target skor ${Geser2048Level.targetSkor(level)}. Usap papan untuk menggeser dan menggabungkan ubin yang sama. Kamu menang bila skor mencapai target sebelum papan penuh dan tidak ada gabungan yang bisa dibuat lagi.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, Geser2048Activity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun usap(arah: Geser2048Engine.Arah) {
        if (levelSelesai) return
        val namaArah = when (arah) {
            Geser2048Engine.Arah.ATAS -> "atas"
            Geser2048Engine.Arah.BAWAH -> "bawah"
            Geser2048Engine.Arah.KIRI -> "kiri"
            Geser2048Engine.Arah.KANAN -> "kanan"
        }
        if (!engine.geser(arah)) {
            suara.salah()
            setStatus("Tidak ada ubin yang bisa bergerak ke $namaArah. Coba arah lain. Skor kamu ${engine.skor} dari target ${Geser2048Level.targetSkor(level)}.")
            return
        }
        suara.geser()
        segarkan()
        when {
            engine.targetTercapai() -> {
                levelSelesai = true
                progress.completeLevel(level, 10)
                suara.selesaiLevel()
                btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
                btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
                btnBerikutnya.visibility = View.VISIBLE
                setStatus("Target tercapai! Skor kamu ${engine.skor}. Level $level selesai! Level ${level + 1} sudah terbuka.")
            }
            !engine.masihBisaGeser() -> {
                suara.kalah()
                setStatus("Papan penuh dan tidak ada geseran yang mungkin. Level $level gagal. Tekan Ulangi Level Ini untuk mencoba lagi. Skor akhir ${engine.skor}.")
            }
            else -> setStatus("Ubin digeser ke $namaArah. Skor ${engine.skor} dari target ${Geser2048Level.targetSkor(level)}. Ubin terbesar ${engine.ubinTerbesar()}.")
        }
    }

    private fun segarkan() {
        val warna = mapOf(
            2 to "#4A9BD1", 4 to "#66BB6A", 8 to "#FFB74D", 16 to "#FB8C00",
            32 to "#EC407A", 64 to "#E53935", 128 to "#8E24AA", 256 to "#5E35B1",
            512 to "#00897B", 1024 to "#6D4C41", 2048 to "#FFD700"
        )
        for (i in 0..15) {
            val v = engine.papan[i]
            val tv = teksUbin[i]
            tv.text = if (v == 0) "" else v.toString()
            tv.setBackgroundColor(
                ContextCompat.getColor(this, if (v == 0) R.color.game_panel else R.color.game_bg)
            )
            if (v != 0) {
                tv.setBackgroundColor(android.graphics.Color.parseColor(warna[v] ?: "#3D8EC9"))
                tv.setTextColor(android.graphics.Color.WHITE)
            }
        }
        papan.contentDescription = "Papan Geser 2048. ${engine.deskripsiBaris()}. Skor ${engine.skor} dari target ${Geser2048Level.targetSkor(level)}. Usap papan untuk menggeser ubin."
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

    companion object {
        private const val JARAK_USAP_MIN_PX = 48f
    }
}
