package com.pla.game.candy

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Candy: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object CandyNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Candy"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, CandyHelpActivity::class.java))
        }
    }
}
