package com.pla.game.perangkapal

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Perang Kapal: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object PerangKapalNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Perang Kapal"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, PerangKapalHelpActivity::class.java))
        }
    }
}
