package com.pla.game.sudokumini

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Sudoku Mini: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object SudokuMiniNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Sudoku Mini"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, SudokuMiniHelpActivity::class.java))
        }
    }
}
