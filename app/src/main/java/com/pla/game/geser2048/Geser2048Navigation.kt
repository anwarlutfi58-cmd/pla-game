package com.pla.game.geser2048

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Geser 2048: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object Geser2048Navigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Geser 2048"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, Geser2048HelpActivity::class.java))
        }
    }
}
