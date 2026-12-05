package com.pla.game.batuguntingkertas

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Batu Gunting Kertas: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object BatuGuntingKertasNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Batu Gunting Kertas"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, BatuGuntingKertasHelpActivity::class.java))
        }
    }
}
