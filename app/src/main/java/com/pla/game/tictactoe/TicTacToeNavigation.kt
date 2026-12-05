package com.pla.game.tictactoe

import android.app.Activity
import android.content.Intent
import android.widget.Button

/**
 * Navigasi Tic-Tac-Toe: file ini hanya mengurus tombol Kembali dan tombol Bantuan.
 * Tombol Berikutnya/Sebelumnya khusus permainan ditangani engine dan activity masing-masing.
 */
object TicTacToeNavigation {
    fun setup(activity: Activity, btnKembali: Button, btnBantuan: Button) {
        btnKembali.contentDescription = "Kembali ke menu utama"
        btnKembali.setOnClickListener { activity.finish() }
        btnBantuan.contentDescription = "Bantuan cara bermain Tic-Tac-Toe"
        btnBantuan.setOnClickListener {
            activity.startActivity(Intent(activity, TicTacToeHelpActivity::class.java))
        }
    }
}
