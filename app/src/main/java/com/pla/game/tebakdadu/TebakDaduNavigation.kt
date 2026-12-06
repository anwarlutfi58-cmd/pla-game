package com.pla.game.tebakdadu

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Tebak Dadu: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object TebakDaduNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Tebak Dadu"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, TebakDaduHelpActivity::class.java))
        }
    }
}
