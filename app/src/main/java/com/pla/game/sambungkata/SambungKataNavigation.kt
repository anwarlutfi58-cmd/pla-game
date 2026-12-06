package com.pla.game.sambungkata

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Sambung Kata: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object SambungKataNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Sambung Kata"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, SambungKataHelpActivity::class.java))
        }
    }
}
