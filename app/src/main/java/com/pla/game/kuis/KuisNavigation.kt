package com.pla.game.kuis

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Kuis Pengetahuan: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object KuisNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Kuis Pengetahuan"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, KuisHelpActivity::class.java))
        }
    }
}
