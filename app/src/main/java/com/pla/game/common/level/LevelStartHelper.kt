package com.pla.game.common.level

import android.app.Activity
import android.content.Intent
import android.widget.Button
import android.widget.TextView

/**
 * Pengikat layar awal (StartActivity) tiap permainan level.
 *
 * Aturan ingat-sendiri (arahan Lutfi 7 Des 2026): TIDAK ada kolom ketik
 * nomor level. Aplikasi mengingat sendiri terakhir berhenti di level
 * berapa:
 * - Bila SUDAH pernah main: info berbunyi "Terakhir main: Level N"
 *   (dan skor total bila ada), tombol utama "Lanjutkan Level N".
 * - Bila BELUM pernah main: info hanya perkenalan singkat permainan,
 *   tanpa tanda level terakhir sama sekali, dan tombol utama hanya
 *   "Mulai Bermain" (membuka level 1).
 *
 * Setiap permainan tetap punya Activity dan layout sendiri; helper ini
 * hanya mengurus perilaku tombol standarnya agar tidak diduplikasi.
 */
object LevelStartHelper {

    /**
     * @param intro teks perkenalan singkat permainan untuk pengguna baru.
     * @param onPlay dipanggil dengan nomor level yang akan dimainkan.
     */
    fun setup(
        activity: Activity,
        gameName: String,
        intro: String,
        progress: LevelProgress,
        info: TextView,
        btnUtama: Button,
        btnBantuan: Button,
        btnKembali: Button,
        helpActivity: Class<*>,
        onPlay: (Int) -> Unit
    ) {
        if (progress.hasPlayed) {
            val skor = if (progress.totalScore > 0) " Skor total kamu ${progress.totalScore}." else ""
            val teks = "Permainan $gameName. Terakhir main: Level ${progress.currentLevel}.$skor"
            info.text = teks
            info.contentDescription = teks
            btnUtama.text = "Lanjutkan Level ${progress.currentLevel}"
            btnUtama.contentDescription = "Lanjutkan permainan $gameName di level ${progress.currentLevel}"
            btnUtama.setOnClickListener { onPlay(progress.currentLevel) }
        } else {
            info.text = intro
            info.contentDescription = intro
            btnUtama.text = "Mulai Bermain"
            btnUtama.contentDescription = "Mulai bermain $gameName dari level 1"
            btnUtama.setOnClickListener { onPlay(1) }
        }

        btnBantuan.contentDescription = "Bantuan cara bermain $gameName"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, helpActivity))
        }

        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
    }
}
