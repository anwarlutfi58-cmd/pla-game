package com.pla.game.tekateki

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Teka-Teki: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object TekaTekiNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Teka-Teki"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, TekaTekiHelpActivity::class.java))
        }
    }
}
