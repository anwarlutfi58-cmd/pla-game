package com.pla.game.common.level

import android.app.Activity
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.TextView

/**
 * Pengikat layar pilihan level yang dipakai bersama oleh layar mulai
 * (StartActivity) tiap permainan: tombol Lanjutkan, Pilih Level lewat
 * nomor, Main dari Awal, Bantuan, dan Kembali.
 *
 * Setiap permainan tetap punya Activity dan layout sendiri; helper ini
 * hanya mengurus perilaku tombol-tombol standarnya agar tidak diduplikasi.
 */
object LevelStartHelper {

    /**
     * @param info TextView status/progres di layar pilihan.
     * @param onPlay dipanggil dengan nomor level yang dipilih pengguna.
     */
    fun setup(
        activity: Activity,
        gameName: String,
        progress: LevelProgress,
        info: TextView,
        btnLanjutkan: Button,
        inputLevel: EditText,
        btnBuka: Button,
        btnAwal: Button,
        btnBantuan: Button,
        btnKembali: Button,
        helpActivity: Class<*>,
        onPlay: (Int) -> Unit
    ) {
        fun segarkanInfo() {
            val teks = "Permainan $gameName. Kamu berada di level ${progress.currentLevel}. " +
                "Level tertinggi yang sudah terbuka: ${progress.highestUnlocked} dari ${LevelProgress.MAX_LEVEL}. " +
                "Skor total kamu ${progress.totalScore}."
            info.text = teks
            info.contentDescription = teks
            btnLanjutkan.text = "Lanjutkan Level ${progress.currentLevel}"
            btnLanjutkan.contentDescription = "Lanjutkan permainan $gameName di level ${progress.currentLevel}"
        }
        segarkanInfo()

        btnLanjutkan.setOnClickListener { onPlay(progress.currentLevel) }

        btnBuka.contentDescription = "Buka level yang diketik, bila sudah terbuka"
        btnBuka.setOnClickListener {
            val nomor = inputLevel.text.toString().toIntOrNull()
            when {
                nomor == null -> {
                    val teks = "Ketik dulu nomor level dari 1 sampai ${LevelProgress.MAX_LEVEL}, lalu tekan Buka Level."
                    info.text = teks; info.contentDescription = teks
                }
                nomor < 1 || nomor > LevelProgress.MAX_LEVEL -> {
                    val teks = "Nomor level harus antara 1 dan ${LevelProgress.MAX_LEVEL}."
                    info.text = teks; info.contentDescription = teks
                }
                nomor > progress.highestUnlocked -> {
                    val teks = "Level $nomor belum terbuka. Level tertinggi yang terbuka adalah ${progress.highestUnlocked}. Selesaikan level itu dulu."
                    info.text = teks; info.contentDescription = teks
                }
                else -> {
                    progress.setCurrent(nomor)
                    onPlay(nomor)
                }
            }
        }

        btnAwal.text = "Main dari Awal (Level 1)"
        btnAwal.contentDescription = "Main $gameName dari level 1"
        btnAwal.setOnClickListener {
            progress.setCurrent(1)
            onPlay(1)
        }

        btnBantuan.contentDescription = "Bantuan cara bermain $gameName"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, helpActivity))
        }

        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
    }
}
