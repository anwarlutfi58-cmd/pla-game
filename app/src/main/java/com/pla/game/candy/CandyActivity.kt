package com.pla.game.candy

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pla.game.R
import com.pla.game.common.level.LevelProgress
import com.pla.game.common.sound.GameSound
import com.pla.game.common.sound.SoundToggleHelper

/**
 * Layar Candy (match-3): kisi permen 8x8, ketuk satu permen lalu ketuk
 * permen bersebelahan untuk menukarnya. Logika di CandyEngine, susunan
 * level di CandyLevel, progres di CandyProgress, suara di GameSound.
 */
class CandyActivity : AppCompatActivity() {
    private val engine = CandyEngine()
    private val suara = GameSound()
    private lateinit var progress: LevelProgress
    private var level = 1
    private var levelSelesai = false
    private lateinit var txtStatus: TextView
    private lateinit var btnBerikutnya: Button
    private lateinit var grid: GridLayout
    private val selBtn = mutableListOf<ImageButton>()
    private var dipilih = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.candy_activity)
        progress = CandyProgress.create(this)
        level = intent.getIntExtra(LevelProgress.EXTRA_LEVEL, -1)
            .takeIf { it in 1..LevelProgress.MAX_LEVEL } ?: progress.currentLevel
        txtStatus = findViewById(R.id.candyStatus)
        btnBerikutnya = findViewById(R.id.candyBerikutnya)
        grid = findViewById(R.id.candyGrid)
        btnBerikutnya.setOnClickListener { bukaLevel(level + 1) }
        findViewById<Button>(R.id.candyMainLagi).apply {
            text = "Ulangi Level Ini"
            contentDescription = "Ulangi level ini dari awal"
            setOnClickListener { mulaiLevel(level) }
        }
        findViewById<Button>(R.id.candyKeadaan).setOnClickListener {
            setStatus(CandyNavigation.sebutkanKeadaan(engine))
        }
        CandyNavigation.setup(this, findViewById(R.id.candyKembali), findViewById(R.id.candyBantuan))
        SoundToggleHelper.setup(this, suara, findViewById(R.id.candySuara), "Candy")
        mulaiLevel(level)
    }

    private fun mulaiLevel(nomor: Int) {
        level = nomor.coerceAtMost(LevelProgress.MAX_LEVEL)
        levelSelesai = false
        dipilih = -1
        engine.mulai(level)
        progress.setCurrent(level)
        btnBerikutnya.visibility = View.GONE
        bangunKisi()
        setStatus("Level $level. Raih skor ${engine.target} dengan ${engine.langkahTersisa} langkah. Ketuk satu permen, lalu ketuk permen bersebelahan untuk menukarnya.")
    }

    private fun bukaLevel(nomor: Int) {
        if (nomor > LevelProgress.MAX_LEVEL) { finish(); return }
        startActivity(Intent(this, CandyActivity::class.java).putExtra(LevelProgress.EXTRA_LEVEL, nomor))
        finish()
    }

    private fun bangunKisi() {
        grid.removeAllViews()
        selBtn.clear()
        grid.columnCount = CandyEngine.UKURAN
        val ukuranPx = (resources.displayMetrics.widthPixels - 64) / CandyEngine.UKURAN
        for (i in 0 until CandyEngine.UKURAN * CandyEngine.UKURAN) {
            val b = ImageButton(this).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = ukuranPx
                    height = ukuranPx
                    setMargins(2, 2, 2, 2)
                }
                scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                setPadding(4, 4, 4, 4)
                setBackgroundResource(R.drawable.candy_bg_tile)
                setOnClickListener { ketuk(i) }
            }
            selBtn.add(b)
            grid.addView(b)
        }
        segarkan()
    }

    private fun ketuk(posisi: Int) {
        if (levelSelesai) return
        if (dipilih == -1) {
            dipilih = posisi
            suara.klik()
            segarkan()
            val nama = engine.namaPermen(engine.barisDari(posisi), engine.kolomDari(posisi))
            setStatus("Permen $nama baris ${engine.barisDari(posisi) + 1} kolom ${engine.kolomDari(posisi) + 1} dipilih. Ketuk permen bersebelahan untuk menukarnya.")
            return
        }
        if (posisi == dipilih) {
            dipilih = -1
            segarkan()
            setStatus("Pilihan dibatalkan. Skor ${engine.skor} dari target ${engine.target}. Langkah tersisa ${engine.langkahTersisa}.")
            return
        }
        if (!engine.bersebelahan(dipilih, posisi)) {
            dipilih = posisi
            suara.klik()
            segarkan()
            val nama = engine.namaPermen(engine.barisDari(posisi), engine.kolomDari(posisi))
            setStatus("Permen $nama baris ${engine.barisDari(posisi) + 1} kolom ${engine.kolomDari(posisi) + 1} dipilih. Ketuk permen bersebelahan untuk menukarnya.")
            return
        }
        val asal = dipilih
        dipilih = -1
        val hilang = engine.tukar(asal, posisi)
        if (hilang < 0) {
            suara.salah()
            segarkan()
            setStatus("Tukar itu tidak membentuk baris tiga permen sejenis, jadi dibatalkan. Skor ${engine.skor} dari target ${engine.target}. Langkah tersisa ${engine.langkahTersisa}.")
            return
        }
        suara.benar()
        segarkan()
        if (engine.selesai && engine.menang) {
            levelSelesai = true
            val bintang = engine.bintang()
            progress.completeLevel(level, bintang * 10)
            suara.menang()
            suara.selesaiLevel()
            btnBerikutnya.text = if (level >= LevelProgress.MAX_LEVEL) "Level Selesai, Kembali" else "Level Berikutnya"
            btnBerikutnya.contentDescription = if (level >= LevelProgress.MAX_LEVEL) "Semua level selesai, kembali" else "Lanjut ke level ${level + 1}"
            btnBerikutnya.visibility = View.VISIBLE
            setStatus("Level $level selesai! ${teksHasilTukar(hilang)} Dapat $bintang bintang dari 3. Level ${level + 1} sudah terbuka.")
        } else if (engine.selesai) {
            suara.kalah()
            setStatus("${teksHasilTukar(hilang)} Langkah habis. Level $level belum selesai. Tekan Ulangi Level Ini untuk mencoba lagi.")
        } else {
            setStatus(teksHasilTukar(hilang))
        }
    }

    /**
     * Pengumuman kaya hasil satu tukar sah: jumlah hilang, gelombang
     * rantai, permen khusus yang tercipta (nama + posisi), ledakan bonus
     * Sugar Crush bila ada, lalu skor dan sisa langkah.
     */
    private fun teksHasilTukar(hilang: Int): String {
        val info = engine.infoTerakhir
        val sb = StringBuilder()
        sb.append("$hilang permen hilang")
        if (info != null && info.gelombang > 1) {
            sb.append(" dalam ${info.gelombang} gelombang berantai")
        }
        sb.append(". ")
        if (info != null && info.khususTercipta.isNotEmpty()) {
            val daftar = info.khususTercipta.joinToString("; ") { k ->
                val nama = if (k.khusus == CandyEngine.BOM_WARNA) {
                    "bom warna"
                } else {
                    "${engine.namaJenis(k.jenis)} ${engine.namaKhusus(k.khusus)}"
                }
                "permen $nama di baris ${k.baris + 1} kolom ${k.kolom + 1}"
            }
            sb.append("Permen khusus tercipta: $daftar. ")
        }
        if (info != null && info.bonusLangkah > 0) {
            sb.append("Target tercapai! Sisa ${info.bonusLangkah} langkah menjadi ledakan bonus Sugar Crush. ")
        }
        sb.append("Skor ${engine.skor} dari target ${engine.target}. Langkah tersisa ${engine.langkahTersisa}.")
        return sb.toString()
    }

    private fun segarkan() {
        for (i in 0 until CandyEngine.UKURAN * CandyEngine.UKURAN) {
            val baris = engine.barisDari(i)
            val kolom = engine.kolomDari(i)
            val jenis = engine.papan[baris][kolom]
            val khusus = engine.papanKhusus[baris][kolom]
            val b = selBtn[i]
            b.setImageResource(
                if (khusus == CandyEngine.BOM_WARNA) R.drawable.candy_bom else drawableJenis(jenis)
            )
            // Penanda visual permen khusus digambar sebagai lapisan depan.
            b.foreground = when (khusus) {
                CandyEngine.BERGARIS_H -> getDrawable(R.drawable.candy_tanda_garis_h)
                CandyEngine.BERGARIS_V -> getDrawable(R.drawable.candy_tanda_garis_v)
                CandyEngine.TERBUNGKUS -> getDrawable(R.drawable.candy_tanda_bungkus)
                else -> null
            }
            b.setBackgroundResource(
                if (i == dipilih) R.drawable.candy_bg_tile_selected else R.drawable.candy_bg_tile
            )
            val nama = engine.namaPermen(baris, kolom)
            b.contentDescription = "Permen $nama baris ${baris + 1} kolom ${kolom + 1}" +
                if (i == dipilih) ", dipilih" else ""
        }
    }

    private fun drawableJenis(jenis: Int): Int = when (jenis) {
        0 -> R.drawable.candy_merah
        1 -> R.drawable.candy_kuning
        2 -> R.drawable.candy_hijau
        3 -> R.drawable.candy_biru
        4 -> R.drawable.candy_ungu
        else -> R.drawable.candy_oranye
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
