package com.pla.game.tebakangka

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Tebak Angka: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object TebakAngkaNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Tebak Angka"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, TebakAngkaHelpActivity::class.java))
        }
    }
}
