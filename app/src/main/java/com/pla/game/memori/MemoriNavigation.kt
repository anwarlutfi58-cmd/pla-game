package com.pla.game.memori

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Memori Pasangan: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object MemoriNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Memori Pasangan"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, MemoriHelpActivity::class.java))
        }
    }
}
