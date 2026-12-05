package com.pla.game.puzzlegeser

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Puzzle Geser: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object PuzzleGeserNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Puzzle Geser"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, PuzzleGeserHelpActivity::class.java))
        }
    }
}
