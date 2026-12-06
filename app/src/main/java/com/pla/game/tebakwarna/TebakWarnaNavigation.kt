package com.pla.game.tebakwarna

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Tebak Warna: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object TebakWarnaNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Tebak Warna"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, TebakWarnaHelpActivity::class.java))
        }
    }
}
