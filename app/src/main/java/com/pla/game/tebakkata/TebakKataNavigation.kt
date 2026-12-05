package com.pla.game.tebakkata

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Tebak Kata: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object TebakKataNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Tebak Kata"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, TebakKataHelpActivity::class.java))
        }
    }
}
