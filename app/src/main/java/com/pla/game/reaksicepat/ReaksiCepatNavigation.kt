package com.pla.game.reaksicepat

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Reaksi Cepat: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object ReaksiCepatNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Reaksi Cepat"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, ReaksiCepatHelpActivity::class.java))
        }
    }
}
