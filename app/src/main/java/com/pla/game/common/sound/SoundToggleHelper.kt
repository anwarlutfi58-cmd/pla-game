package com.pla.game.common.sound

import android.app.Activity
import android.content.Context
import android.widget.Button

/**
 * Saklar suara bersama untuk semua permainan: satu tombol "Suara: Hidup/Mati"
 * di baris atas layar permainan, di samping tombol Kembali dan Bantuan.
 * Pilihan tersimpan di SharedPreferences dan berlaku untuk semua game,
 * jadi mematikan suara di satu game mematikan suara di game lain juga.
 * Setiap Activity permainan memanggil [setup] sekali di onCreate,
 * tepat sesudah Navigation.setup.
 */
object SoundToggleHelper {
    private const val PREFS = "pla_game_suara"
    private const val KEY = "suara_hidup"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, true)

    fun setup(activity: Activity, suara: GameSound, btnSuara: Button, gameName: String) {
        suara.enabled = isEnabled(activity)
        fun tampilkan() {
            btnSuara.text = if (suara.enabled) "Suara: Hidup" else "Suara: Mati"
            btnSuara.contentDescription = if (suara.enabled) {
                "Suara $gameName hidup, ketuk untuk mematikan suara"
            } else {
                "Suara $gameName mati, ketuk untuk menghidupkan suara"
            }
        }
        tampilkan()
        btnSuara.setOnClickListener {
            suara.enabled = !suara.enabled
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY, suara.enabled).apply()
            tampilkan()
            if (suara.enabled) suara.klik()
        }
    }
}
