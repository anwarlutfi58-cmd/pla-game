package com.pla.game.common.level

import android.content.Context

/**
 * Penyimpan progres level bersama untuk semua permainan di bawah Catur.
 *
 * Satu berkas SharedPreferences per permainan (nama berkas berbeda), dan
 * untuk permainan bertema (Teka-Teki) satu awalan kunci per tema, supaya
 * progres tiap permainan/tema tidak saling menimpa.
 *
 * Yang disimpan: level yang sedang dimainkan (untuk tombol Lanjutkan),
 * level tertinggi yang sudah terbuka, dan skor total.
 */
class LevelProgress(
    context: Context,
    prefsName: String,
    private val keyPrefix: String = ""
) {
    private val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    private fun key(nama: String): String = keyPrefix + nama

    /** Level yang terakhir dimainkan / harus dilanjutkan. Bawaan 1. */
    val currentLevel: Int
        get() = prefs.getInt(key("current_level"), 1).coerceIn(1, MAX_LEVEL)

    /** Level tertinggi yang boleh dipilih. Menyelesaikan level N membuka N+1. */
    val highestUnlocked: Int
        get() = prefs.getInt(key("highest_unlocked"), 1).coerceIn(1, MAX_LEVEL)

    /**
     * Apakah permainan ini SUDAH pernah dimainkan di perangkat ini.
     * Ditulis saat level pertama kali dimulai atau diselesaikan; juga
     * dianggap pernah bila ada jejak progres lama (level/skor).
     */
    val hasPlayed: Boolean
        get() = prefs.getBoolean(key("has_played"), false) ||
            currentLevel > 1 || highestUnlocked > 1 || totalScore > 0

    /** Skor total yang terkumpul dari level-level yang selesai. */
    val totalScore: Int
        get() = prefs.getInt(key("total_score"), 0)

    /** Catat level yang sedang dimainkan (dipanggil saat mulai & onPause). */
    fun setCurrent(level: Int) {
        val aman = level.coerceIn(1, MAX_LEVEL)
        prefs.edit()
            .putInt(key("current_level"), aman)
            .putInt(key("highest_unlocked"), maxOf(highestUnlocked, aman))
            .putBoolean(key("has_played"), true)
            .apply()
    }

    /**
     * Tandai [level] selesai: level berikutnya terbuka dan menjadi level
     * lanjutan, skor bertambah. Mengembalikan level berikutnya (maks 1000).
     */
    fun completeLevel(level: Int, scoreTambah: Int = 0): Int {
        val berikut = (level + 1).coerceAtMost(MAX_LEVEL)
        prefs.edit()
            .putInt(key("current_level"), berikut)
            .putInt(key("highest_unlocked"), maxOf(highestUnlocked, berikut))
            .putInt(key("total_score"), totalScore + scoreTambah)
            .putBoolean(key("has_played"), true)
            .apply()
        return berikut
    }

    companion object {
        const val MAX_LEVEL = 1000
        const val EXTRA_LEVEL = "com.pla.game.EXTRA_LEVEL"
        const val EXTRA_THEME = "com.pla.game.EXTRA_THEME"
    }
}
