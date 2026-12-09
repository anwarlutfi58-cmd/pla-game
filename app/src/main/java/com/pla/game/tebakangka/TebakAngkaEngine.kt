package com.pla.game.tebakangka

import com.pla.game.common.seed.InstallSeed
import kotlin.random.Random

/**
 * Logika Tebak Angka saja: angka rahasia per level, petunjuk, percobaan.
 * Rentang tebakan membesar mengikuti level (level 1: 1..100, level 1000:
 * 1..1099) dan angka rahasia dihasilkan deterministik dari nomor level,
 * jadi konten tiap level berbeda (dibuktikan LevelUniquenessTest).
 */
class TebakAngkaEngine {
    var level = 1; private set
    var rentang = 100; private set
    private var rahasia = 0
    var percobaan = 0; private set
    var selesai = false; private set

    fun mulai(levelBaru: Int) {
        level = levelBaru
        rentang = rentangUntuk(level)
        rahasia = rahasiaUntuk(level)
        percobaan = 0
        selesai = false
    }

    /** Mengembalikan pesan petunjuk untuk satu tebakan. */
    fun tebak(angka: Int): String {
        percobaan++
        return when {
            angka == rahasia -> {
                selesai = true
                "Tepat sekali! Angka rahasianya adalah $rahasia. Kamu berhasil dalam $percobaan percobaan."
            }
            angka < rahasia -> "Terlalu kecil. Angka rahasia lebih besar dari $angka. Percobaan ke-$percobaan."
            else -> "Terlalu besar. Angka rahasia lebih kecil dari $angka. Percobaan ke-$percobaan."
        }
    }

    companion object {
        fun rentangUntuk(level: Int): Int = 99 + level
        fun rahasiaUntuk(level: Int): Int =
            Random(InstallSeed.mix(6L, level)).nextInt(1, rentangUntuk(level) + 1)
        /** Deskriptor unik konten satu level. */
        fun deskriptor(level: Int): String = "rentang=${rentangUntuk(level)};rahasia=${rahasiaUntuk(level)}"
    }
}
