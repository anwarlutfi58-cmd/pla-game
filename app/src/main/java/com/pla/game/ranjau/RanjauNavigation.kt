package com.pla.game.ranjau

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Ranjau: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object RanjauNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Ranjau"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, RanjauHelpActivity::class.java))
        }
    }
}
