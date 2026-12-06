package com.pla.game.hanoi

import android.app.Activity
import android.content.Intent
import android.widget.Button

/** Navigasi Menara Hanoi: file ini hanya mengurus tombol Kembali dan tombol Bantuan. */
object HanoiNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Menara Hanoi"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, HanoiHelpActivity::class.java))
        }
    }
}
