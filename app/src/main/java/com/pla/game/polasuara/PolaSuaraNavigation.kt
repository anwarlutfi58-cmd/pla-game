package com.pla.game.polasuara

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Ikuti Pola Suara: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object PolaSuaraNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Ikuti Pola Suara"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, PolaSuaraHelpActivity::class.java))
        }
    }
}
