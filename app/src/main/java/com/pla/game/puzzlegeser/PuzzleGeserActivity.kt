package com.pla.game.puzzlegeser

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
 * Layar Puzzle Geser: hanya tampilan dan masukan usapan.
 * Logika di PuzzleGeserEngine (termasuk geserArah), progres di
 * PuzzleGeserProgress, suara di GameSound.
 *
 * Permainan ini dimainkan dengan USAPAN pada satu area papan, bukan
 * ketukan pada tombol ubin. Tiga jalur usapan, semuanya memanggil
 * fungsi yang sama [usap]:
 * 1. Usap satu jari (fling) pada area papan, lewat GestureDetector.
 * 2. Usap DUA JARI pada area papan (untuk pengguna pembaca layar),
 *    dideteksi dari gerakan gabungan dua pointer di onTouchEvent papan.
 * 3. Aksi aksesibilitas kustom pada area papan ("Usap ke atas" dan
 *    kawan-kawannya) yang bisa dipilih dari menu Tindakan TalkBack.
 */
class PuzzleGeserActivity : AppCompatActivity() {
    private val engine = PuzzleGeserEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private lateinit var papan: View
    private val teksUbin = mutableListOf<TextView>()

    // Keadaan pelacakan usapan dua jari.
    private var duaJariAktif = false
    private var duaJariSudahGeser = false
    private var duaJariAwalX = 0f
    private var duaJariAwalY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.puzzlegeser_activity)
        progress = PuzzleGeserProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.puzzlegeserStatus)
        btnBerikutnya = findViewById(R.id.puzzlegeserBerikutnya)
        papan = findViewById(R.id.puzzlegeserPapan)
        for (i in 0..8) {
            teksUbin.add(findViewById(resources.getIdentifier("puzzlegeserTeks$i", "id", packageName)))
        }
        pasangUsapan()
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.puzzlegeserMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { suara.klik(); mulaiLevel(level) }
        }
        PuzzleGeserNavigation.setup(this, findViewById(R.id.puzzlegeserKembali), findViewById(R.id.puzzlegeserBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.puzzlegeserSuara), "Puzzle Geser")
        mulaiLevel(level)
    }

    /** Memasang tiga jalur usapan pada area papan. */
    private fun pasangUsapan() {
        // Jalur 3: aksi aksesibilitas kustom untuk menu Tindakan TalkBack.
        ViewCompat.addAccessibilityAction(papan, "Usap ke atas") { _, _ -> usap(PuzzleGeserEngine.Arah.ATAS); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke bawah") { _, _ -> usap(PuzzleGeserEngine.Arah.BAWAH); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke kiri") { _, _ -> usap(PuzzleGeserEngine.Arah.KIRI); true }
        ViewCompat.addAccessibilityAction(papan, "Usap ke kanan") { _, _ -> usap(PuzzleGeserEngine.Arah.KANAN); true }

        // Jalur 1: fling satu jari.
        val detektor = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                if (maxOf(abs(dx), abs(dy)) < JARAK_USAP_MIN_PX) return false
                val arah = if (abs(dx) > abs(dy)) {
                    if (dx > 0) PuzzleGeserEngine.Arah.KANAN else PuzzleGeserEngine.Arah.KIRI
                } else {
                    if (dy > 0) PuzzleGeserEngine.Arah.BAWAH else PuzzleGeserEngine.Arah.ATAS
                }
                usap(arah)
                return true
            }
        })

        // Jalur 1 + 2 berbagi satu pendengar sentuh pada papan.
        papan.setOnTouchListener { _, event ->
            detektor.onTouchEvent(event)
            lacakUsapDuaJari(event)
            true
        }
    }

    /**
     * Jalur 2: usapan dua jari. Melacak titik tengah gabungan dua pointer;
     * begitu bergerak melewati ambang ke satu arah dominan, satu geseran
     * dilakukan (satu usapan = satu geseran).
     */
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
                    val cx = (event.getX(0) + event.getX(1)) / 2f
                    val cy = (event.getY(0) + event.getY(1)) / 2f
                    val dx = cx - duaJariAwalX
                    val dy = cy - duaJariAwalY
                    if (maxOf(abs(dx), abs(dy)) >= JARAK_USAP_MIN_PX) {
                        val arah = if (abs(dx) > abs(dy)) {
                            if (dx > 0) PuzzleGeserEngine.Arah.KANAN else PuzzleGeserEngine.Arah.KIRI
                        } else {
                            if (dy > 0) PuzzleGeserEngine.Arah.BAWAH else PuzzleGeserEngine.Arah.ATAS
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
        setStatus("Level $level. Puzzle sudah diacak. Susun angka urut 1 sampai 8 dengan mengusap papan. Usap ke satu arah menggeser ubin di sisi berlawanan tempat kosong ke arah itu. Kamu menang bila semua angka sudah urut 1 sampai 8 dan tempat kosong di pojok kanan bawah.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, PuzzleGeserActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    /** Satu-satunya pintu masuk geseran, dipakai ketiga jalur usapan. */
    private fun usap(arah: PuzzleGeserEngine.Arah) {
        if (levelSelesai) return
        val namaArah = when (arah) {
            PuzzleGeserEngine.Arah.ATAS -> "atas"
            PuzzleGeserEngine.Arah.BAWAH -> "bawah"
            PuzzleGeserEngine.Arah.KIRI -> "kiri"
            PuzzleGeserEngine.Arah.KANAN -> "kanan"
        }
        val sumber = engine.posisiSumberGeser(arah)
        if (sumber < 0) {
            suara.salah()
            val kosong = engine.posisiKosong()
            setStatus("Tidak bisa geser ke $namaArah. Tempat kosong sudah di tepi ${tepiKosong(kosong, arah)}, tidak ada ubin yang bisa bergerak ke $namaArah.")
            return
        }
        val angka = engine.ubin[sumber]
        engine.geserArah(arah)
        suara.geser()
        segarkan()
        if (engine.selesai()) {
            levelSelesai = true
            progress.completeLevel(level, 10)
            suara.selesaiLevel()
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("Selamat! Puzzle selesai dalam ${engine.langkah} langkah. Level $level selesai! Level ${level + 1} sudah terbuka.")
        } else {
            setStatus("Ubin angka $angka digeser ke $namaArah. Sudah ${engine.langkah} langkah.")
        }
    }

    /** Nama tepi tempat kosong yang menghalangi geseran ke satu arah. */
    private fun tepiKosong(kosong: Int, arah: PuzzleGeserEngine.Arah): String {
        val r = kosong / 3
        val c = kosong % 3
        return when (arah) {
            PuzzleGeserEngine.Arah.KANAN -> "kiri (baris ${r + 1} kolom ${c + 1})"
            PuzzleGeserEngine.Arah.KIRI -> "kanan (baris ${r + 1} kolom ${c + 1})"
            PuzzleGeserEngine.Arah.BAWAH -> "atas (baris ${r + 1} kolom ${c + 1})"
            PuzzleGeserEngine.Arah.ATAS -> "bawah (baris ${r + 1} kolom ${c + 1})"
        }
    }

    private fun segarkan() {
        for (i in 0..8) {
            val isi = engine.ubin[i]
            teksUbin[i].text = if (isi == 0) "" else isi.toString()
        }
        val kosong = engine.posisiKosong()
        val baris = (0..2).map { r ->
            "Baris ${r + 1}: " + (0..2).joinToString(", ") { c ->
                val isi = engine.ubin[r * 3 + c]
                if (isi == 0) "kosong" else isi.toString()
            }
        }
        papan.contentDescription = "Papan puzzle. " + baris.joinToString(". ") +
            ". Tempat kosong di baris ${kosong / 3 + 1} kolom ${kosong % 3 + 1}. " +
            "Usap papan untuk menggeser ubin, atau buka menu Tindakan lalu pilih Usap ke atas, ke bawah, ke kiri, atau ke kanan."
    }

    override fun onPause() {
        super.onPause()
        if (!levelSelesai) progress.setCurrent(level)
    }

    override fun onDestroy() {
        suara.release()
        super.onDestroy()
    }

    private fun setStatus(teks: String) { txtStatus.text = teks; txtStatus.contentDescription = teks }

    companion object {
        private const val JARAK_USAP_MIN_PX = 48f
    }
}
