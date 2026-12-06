package com.pla.game.susunkata

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Susun Kata: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object SusunKataNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Susun Kata"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, SusunKataHelpActivity::class.java))
        }
    }
}
