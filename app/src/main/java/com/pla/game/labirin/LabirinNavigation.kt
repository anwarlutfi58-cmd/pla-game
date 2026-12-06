package com.pla.game.labirin

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Labirin: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object LabirinNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Labirin"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, LabirinHelpActivity::class.java))
        }
    }
}
